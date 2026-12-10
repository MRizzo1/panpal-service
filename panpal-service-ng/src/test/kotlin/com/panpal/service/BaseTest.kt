package com.panpal.service

import com.panpal.service.client.AuthClient
import com.panpal.service.client.MediaClient
import com.panpal.service.config.KafkaConfig
import com.panpal.service.config.TestSecurityConfig
import com.panpal.service.config.TestStorageConfig
import com.panpal.service.context.TestAuthContext
import com.panpal.service.domain.MediaEntity
import com.panpal.service.domain.UserEntity
import com.panpal.service.repository.MediaRepository
import com.panpal.service.repository.UserRepository
import dto.MediaType
import dto.ProcessingStatusType
import dto.event.AnalysisRequestedEvent
import org.apache.kafka.clients.consumer.Consumer
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.common.serialization.StringDeserializer
import org.junit.jupiter.api.AfterEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.kafka.core.DefaultKafkaConsumerFactory
import org.springframework.kafka.test.EmbeddedKafkaBroker
import org.springframework.kafka.test.context.EmbeddedKafka
import org.springframework.kafka.test.utils.KafkaTestUtils
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.context.ActiveProfiles
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@EmbeddedKafka(
    partitions = 1,
    topics = [KafkaConfig.ANALYSIS_REQUESTED_TOPIC, KafkaConfig.ANALYSIS_REQUESTED_DLT]
)
@Import(TestSecurityConfig::class, TestStorageConfig::class)
abstract class BaseTest {

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Autowired
    lateinit var authClient: AuthClient

    @Autowired
    lateinit var userRepository: UserRepository

    @Autowired
    lateinit var mediaRepository: MediaRepository

    @Autowired
    lateinit var mediaClient: MediaClient

    @Autowired
    lateinit var embeddedKafka: EmbeddedKafkaBroker

    @AfterEach
    fun baseTearDown() {
        TestAuthContext.clearMockUser()
    }

    fun loginAs(
        sub: String = "auth0|${UUID.randomUUID()}",
        email: String = "test-${UUID.randomUUID()}@panpal.com",
        name: String = "Test User",
        permissions: List<String> = emptyList()
    ): TestAuthContext.MockUser {
        return TestAuthContext.setMockUser(sub, email, name, permissions)
    }

    fun logout() {
        TestAuthContext.clearMockUser()
    }

    fun saveTestUser(
        auth0Id: String = "auth0|${UUID.randomUUID()}",
        email: String = "user@example.com",
        displayName: String = "John Doe"
    ): UserEntity {
        val user = UserEntity(
            auth0Id = auth0Id,
            email = email,
            displayName = displayName,
            createdAt = Instant.now(),
            updatedAt = Instant.now()
        )
        return userRepository.save(user)
    }

    fun createTestFile(
        name: String = "test-image.jpg",
        contentType: String = "image/jpeg",
        // Real JPEG signature, so the upload validator accepts it.
        content: ByteArray = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte()) +
            "test image content".toByteArray()
    ): MockMultipartFile {
        return MockMultipartFile("file", name, contentType, content)
    }

    fun saveTestMedia(
        uploadedBy: String,
        fileUrl: String = "https://test-storage.example.com/test-bucket/test-file.jpg",
        mediaType: MediaType = MediaType.IMAGE,
        status: ProcessingStatusType = ProcessingStatusType.PENDING,
        isDangerous: Boolean = false,
        feedback: String? = null,
        feedbackTechnique: String? = null,
        feedbackSafety: String? = null,
        feedbackQuality: String? = null,
        feedbackNextSteps: String? = null,
        deletedAt: Instant? = null
    ): MediaEntity {
        return mediaRepository.save(
            MediaEntity(
                uploadedBy = uploadedBy,
                fileUrl = fileUrl,
                mediaType = mediaType,
                status = status,
                isDangerous = isDangerous,
                feedbackText = feedback,
                feedbackTechnique = feedbackTechnique,
                feedbackSafety = feedbackSafety,
                feedbackQuality = feedbackQuality,
                feedbackNextSteps = feedbackNextSteps,
                deletedAt = deletedAt
            )
        )
    }

    /**
     * Consumer subscribed to [topic] on the embedded broker that only sees records
     * produced after this call. Use with `KafkaTestUtils.getSingleRecord` and close it with `use {}`.
     */
    fun createTopicConsumer(topic: String): Consumer<String, String> {
        val props = KafkaTestUtils.consumerProps(embeddedKafka, "test-${UUID.randomUUID()}", false)
        val consumer = DefaultKafkaConsumerFactory(props, StringDeserializer(), StringDeserializer()).createConsumer()
        // The broker is shared by every test in the Spring context, so skip records from earlier tests.
        embeddedKafka.consumeFromAnEmbeddedTopic(consumer, true, topic)
        // seekToEnd is lazy; resolve positions now so records produced next aren't skipped.
        consumer.assignment().forEach { consumer.position(it) }
        return consumer
    }

    /** Wraps an analysis event as the record the Kafka listener would receive. */
    fun analysisRecord(event: AnalysisRequestedEvent): ConsumerRecord<String, String> =
        ConsumerRecord(
            KafkaConfig.ANALYSIS_REQUESTED_TOPIC,
            0,
            0L,
            event.mediaId.toString(),
            objectMapper.writeValueAsString(event)
        )

    fun readFile(path: String): String {
        return this::class.java.classLoader.getResource(path)?.readText()
            ?: throw IllegalArgumentException("File not found: $path")
    }
}
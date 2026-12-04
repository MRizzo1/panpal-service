package com.panpal.service.service.kafka

import com.panpal.service.BaseTest
import com.panpal.service.config.TestAiConfig
import com.panpal.service.service.ai.CookingAnalysisService
import dto.ProcessingStatusType
import dto.event.AnalysisReason
import dto.event.AnalysisRequestedEvent
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.clearInvocations
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.kotlin.any
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.web.reactive.function.client.WebClientResponseException
import reactor.core.publisher.Mono
import java.time.Instant
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Calls the listener method directly. Listener containers are off in the test profile,
 * so there's no waiting on a poll loop; the Kafka wiring is covered by AnalysisPipelineTest.
 */
@DisplayName("AnalysisRequestConsumer")
@Import(TestAiConfig::class)
class AnalysisRequestConsumerTest : BaseTest() {

    companion object {
        private const val UPLOADER = "auth0|consumer-test-user"
        private const val FAILING_URL = "https://test-storage.example.com/test-bucket/gemini-fails.jpg"
    }

    @Autowired
    private lateinit var consumer: AnalysisRequestConsumer

    @Autowired
    private lateinit var cookingAnalysisService: CookingAnalysisService

    @AfterAll
    @BeforeEach
    fun cleanUp() {
        mediaRepository.deleteAll()
        clearInvocations(cookingAnalysisService)
    }

    private fun eventFor(mediaId: UUID) = AnalysisRequestedEvent(
        mediaId = mediaId,
        requestedBy = UPLOADER,
        reason = AnalysisReason.UPLOAD
    )

    @DisplayName("consume")
    @Nested
    inner class Consume {

        @Test
        fun `Pending media is analyzed and marked COMPLETED`() {
            val media = saveTestMedia(uploadedBy = UPLOADER)

            consumer.consume(analysisRecord(eventFor(media.id!!)))

            val saved = mediaRepository.findById(media.id!!).get()
            assertEquals(ProcessingStatusType.COMPLETED, saved.status)
            assertEquals("Test Dish", saved.dishTitle)
            assertEquals(8, saved.score)
            assertEquals("Test feedback from AI", saved.feedbackText)
            assertEquals("Even heat and timing.", saved.feedbackTechnique)
        }

        @Test
        fun `Already completed media is skipped without calling AI`() {
            val media = saveTestMedia(uploadedBy = UPLOADER, status = ProcessingStatusType.COMPLETED, feedback = "Existing")

            consumer.consume(analysisRecord(eventFor(media.id!!)))

            verify(cookingAnalysisService, never()).analyzeImage(any())
            assertEquals("Existing", mediaRepository.findById(media.id!!).get().feedbackText)
        }

        @Test
        fun `Deleted media is skipped without calling AI`() {
            val media = saveTestMedia(uploadedBy = UPLOADER, deletedAt = Instant.now())

            consumer.consume(analysisRecord(eventFor(media.id!!)))

            verify(cookingAnalysisService, never()).analyzeImage(any())
            assertEquals(ProcessingStatusType.PENDING, mediaRepository.findById(media.id!!).get().status)
        }

        @Test
        fun `Missing media is skipped without error`() {
            consumer.consume(analysisRecord(eventFor(UUID.randomUUID())))

            verify(cookingAnalysisService, never()).analyzeImage(any())
        }

        @Test
        fun `AI failure propagates to the error handler and leaves media PENDING`() {
            doReturn(Mono.error<Any>(WebClientResponseException.create(429, "Too Many Requests", HttpHeaders.EMPTY, ByteArray(0), null)))
                .`when`(cookingAnalysisService).analyzeImage(FAILING_URL)
            val media = saveTestMedia(uploadedBy = UPLOADER, fileUrl = FAILING_URL)

            assertThrows<WebClientResponseException.TooManyRequests> {
                consumer.consume(analysisRecord(eventFor(media.id!!)))
            }

            // FAILED is only set once retries are exhausted (FailingDeadLetterRecoverer).
            val saved = mediaRepository.findById(media.id!!).get()
            assertEquals(ProcessingStatusType.PENDING, saved.status)
            assertNull(saved.feedbackText)
        }
    }
}

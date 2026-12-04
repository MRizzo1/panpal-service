package com.panpal.service.service.kafka

import com.panpal.service.BaseTest
import com.panpal.service.config.KafkaConfig
import dto.ProcessingStatusType
import dto.event.AnalysisReason
import dto.event.AnalysisRequestedEvent
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.kafka.test.utils.KafkaTestUtils
import java.time.Duration
import kotlin.test.assertEquals

@DisplayName("FailingDeadLetterRecoverer")
class FailingDeadLetterRecovererTest : BaseTest() {

    companion object {
        private const val UPLOADER = "auth0|dlt-test-user"
        private val TIMEOUT: Duration = Duration.ofSeconds(10)
    }

    @Autowired
    private lateinit var recoverer: FailingDeadLetterRecoverer

    @AfterAll
    @BeforeEach
    fun cleanUp() {
        mediaRepository.deleteAll()
    }

    private fun eventFor(media: com.panpal.service.domain.MediaEntity) =
        AnalysisRequestedEvent(mediaId = media.id!!, requestedBy = UPLOADER, reason = AnalysisReason.UPLOAD)

    @DisplayName("accept")
    @Nested
    inner class Accept {

        @Test
        fun `Pending media is marked FAILED with a safe message and the record goes to the DLT`() {
            val media = saveTestMedia(uploadedBy = UPLOADER)

            createTopicConsumer(KafkaConfig.ANALYSIS_REQUESTED_DLT).use { dlt ->
                recoverer.accept(analysisRecord(eventFor(media)), RuntimeException("Gemini exploded: secret details"))

                val dead = KafkaTestUtils.getSingleRecord(dlt, KafkaConfig.ANALYSIS_REQUESTED_DLT, TIMEOUT)
                assertEquals(media.id.toString(), dead.key())
            }

            val saved = mediaRepository.findById(media.id!!).get()
            assertEquals(ProcessingStatusType.FAILED, saved.status)
            assertEquals(FailingDeadLetterRecoverer.FAILED_MESSAGE, saved.feedbackText)
        }

        @Test
        fun `Completed media is not overwritten`() {
            val media = saveTestMedia(uploadedBy = UPLOADER, status = ProcessingStatusType.COMPLETED, feedback = "Great dish")

            recoverer.accept(analysisRecord(eventFor(media)), RuntimeException("late duplicate"))

            val saved = mediaRepository.findById(media.id!!).get()
            assertEquals(ProcessingStatusType.COMPLETED, saved.status)
            assertEquals("Great dish", saved.feedbackText)
        }

        @Test
        fun `Unreadable payload still goes to the DLT`() {
            val garbage = ConsumerRecord(KafkaConfig.ANALYSIS_REQUESTED_TOPIC, 0, 0L, "bad-key", "{not json")

            createTopicConsumer(KafkaConfig.ANALYSIS_REQUESTED_DLT).use { dlt ->
                recoverer.accept(garbage, IllegalArgumentException("bad payload"))

                val dead = KafkaTestUtils.getSingleRecord(dlt, KafkaConfig.ANALYSIS_REQUESTED_DLT, TIMEOUT)
                assertEquals("{not json", dead.value())
            }
        }
    }
}

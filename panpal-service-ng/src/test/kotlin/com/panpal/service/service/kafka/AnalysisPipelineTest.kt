package com.panpal.service.service.kafka

import com.panpal.service.BaseTest
import com.panpal.service.BaseTestClient.Companion.testRestRequestAndObtainBodyByStatus
import com.panpal.service.config.KafkaConfig
import dto.ProcessingStatusType
import dto.event.AnalysisReason
import dto.event.AnalysisRequestedEvent
import dto.response.media.MediaResponse
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationEventPublisher
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.kafka.test.utils.KafkaTestUtils
import java.sql.Timestamp
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Producer side of the pipeline against the embedded broker: REST call, then DB commit,
 * then an event on `media.analysis.requested`.
 */
@DisplayName("Analysis pipeline (producer)")
class AnalysisPipelineTest : BaseTest() {

    companion object {
        private const val TOPIC = KafkaConfig.ANALYSIS_REQUESTED_TOPIC
        private val TIMEOUT: Duration = Duration.ofSeconds(10)
    }

    @Autowired
    private lateinit var eventPublisher: ApplicationEventPublisher

    @Autowired
    private lateinit var sweeper: StuckAnalysisSweeper

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @AfterAll
    @BeforeEach
    fun cleanUp() {
        mediaRepository.deleteAll()
        userRepository.deleteAll()
    }

    private fun readEvent(json: String) = objectMapper.readValue(json, AnalysisRequestedEvent::class.java)

    @DisplayName("publish after commit")
    @Nested
    inner class PublishAfterCommit {

        @Test
        fun `Upload publishes an UPLOAD event keyed by media id`() {
            val user = loginAs(sub = "auth0|pipeline-upload")

            createTopicConsumer(TOPIC).use { consumer ->
                val response = testRestRequestAndObtainBodyByStatus<MediaResponse>(
                    mediaClient.uploadMedia(createTestFile())
                )!!

                val record = KafkaTestUtils.getSingleRecord(consumer, TOPIC, TIMEOUT)
                val event = readEvent(record.value())
                assertEquals(response.id.toString(), record.key())
                assertEquals(response.id, event.mediaId)
                assertEquals(user.sub, event.requestedBy)
                assertEquals(AnalysisReason.UPLOAD, event.reason)
                assertEquals(AnalysisRequestedEvent.CURRENT_SCHEMA_VERSION, event.schemaVersion)
            }
        }

        @Test
        fun `Re-analyze publishes a REANALYZE event`() {
            val user = loginAs(sub = "auth0|pipeline-reanalyze")
            val media = saveTestMedia(uploadedBy = user.sub, status = ProcessingStatusType.COMPLETED)

            createTopicConsumer(TOPIC).use { consumer ->
                testRestRequestAndObtainBodyByStatus<MediaResponse>(mediaClient.reAnalyzeMedia(media.id!!))

                val event = readEvent(KafkaTestUtils.getSingleRecord(consumer, TOPIC, TIMEOUT).value())
                assertEquals(media.id, event.mediaId)
                assertEquals(AnalysisReason.REANALYZE, event.reason)
            }
        }

        @Test
        fun `Event raised outside a transaction is not published`() {
            // Guards the AFTER_COMMIT contract: without a transaction nothing reaches Kafka.
            // MediaService must always raise the event inside one.
            createTopicConsumer(TOPIC).use { consumer ->
                eventPublisher.publishEvent(
                    AnalysisRequestedSpringEvent(UUID.randomUUID(), "auth0|no-tx", AnalysisReason.UPLOAD)
                )

                val records = KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(2))
                assertTrue(records.isEmpty, "Expected no record when no transaction is active")
            }
        }
    }

    @DisplayName("StuckAnalysisSweeper")
    @Nested
    inner class Sweeper {

        private fun ageRow(id: UUID, minutes: Long) {
            // @UpdateTimestamp would overwrite updated_at on save, so age the row in SQL.
            jdbcTemplate.update(
                "UPDATE media SET updated_at = ? WHERE id = ?",
                Timestamp.from(Instant.now().minus(minutes, ChronoUnit.MINUTES)),
                id
            )
        }

        @Test
        fun `Stuck PENDING media is re-published with RECOVERY and not swept twice`() {
            val stuck = saveTestMedia(uploadedBy = "auth0|pipeline-sweeper")
            ageRow(stuck.id!!, minutes = 30)

            createTopicConsumer(TOPIC).use { consumer ->
                sweeper.sweep()

                val event = readEvent(KafkaTestUtils.getSingleRecord(consumer, TOPIC, TIMEOUT).value())
                assertEquals(stuck.id, event.mediaId)
                assertEquals(AnalysisReason.RECOVERY, event.reason)

                // updated_at was bumped, so a second sweep finds nothing.
                sweeper.sweep()
                assertTrue(KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(2)).isEmpty)
            }
        }

        @Test
        fun `Recent PENDING, deleted, and completed media are not swept`() {
            saveTestMedia(uploadedBy = "auth0|pipeline-sweeper")
            val deleted = saveTestMedia(uploadedBy = "auth0|pipeline-sweeper", deletedAt = Instant.now())
            val completed = saveTestMedia(uploadedBy = "auth0|pipeline-sweeper", status = ProcessingStatusType.COMPLETED)
            ageRow(deleted.id!!, minutes = 30)
            ageRow(completed.id!!, minutes = 30)

            createTopicConsumer(TOPIC).use { consumer ->
                sweeper.sweep()
                assertTrue(KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(2)).isEmpty)
            }
        }
    }
}

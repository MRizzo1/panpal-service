package com.panpal.service.service.kafka

import com.panpal.service.config.KafkaConfig.Companion.ANALYSIS_REQUESTED_DLT
import com.panpal.service.repository.MediaRepository
import dto.ProcessingStatusType
import dto.event.AnalysisRequestedEvent
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.common.TopicPartition
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.listener.ConsumerRecordRecoverer
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer
import org.springframework.stereotype.Component

/**
 * Final step once retries are exhausted (or the error is non-retryable):
 * 1. mark the media FAILED with a user-safe message, so the client stops seeing PENDING
 * 2. publish the original record to `media.analysis.requested.DLT` for inspection or replay
 */
@Component
class FailingDeadLetterRecoverer(
    kafkaTemplate: KafkaTemplate<String, String>,
    private val mediaRepository: MediaRepository,
    private val eventSerializer: EventSerializer
) : ConsumerRecordRecoverer {

    companion object {
        private val logger = LoggerFactory.getLogger(FailingDeadLetterRecoverer::class.java)
        const val FAILED_MESSAGE = "Analysis could not be completed. Please try again."
    }

    // Partition -1 lets Kafka pick: the DLT has fewer partitions than the source topic.
    private val dltPublisher = DeadLetterPublishingRecoverer(kafkaTemplate) { _, _ ->
        TopicPartition(ANALYSIS_REQUESTED_DLT, -1)
    }

    override fun accept(record: ConsumerRecord<*, *>, exception: Exception) {
        logger.error("Analysis request dead-lettered (key=${record.key()}): ${exception.message}")
        markFailed(record)
        dltPublisher.accept(record, exception)
    }

    private fun markFailed(record: ConsumerRecord<*, *>) {
        try {
            val event = eventSerializer.deserialize(record.value() as String, AnalysisRequestedEvent::class.java)
            mediaRepository.findById(event.mediaId).ifPresent { entity ->
                if (entity.status == ProcessingStatusType.PENDING) {
                    entity.status = ProcessingStatusType.FAILED
                    entity.feedbackText = FAILED_MESSAGE
                    mediaRepository.save(entity)
                }
            }
        } catch (e: Exception) {
            // Best effort: an unreadable payload still goes to the DLT below.
            logger.warn("Could not mark media FAILED for dead-lettered record (key=${record.key()}): ${e.message}")
        }
    }
}

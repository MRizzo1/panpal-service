package com.panpal.service.service.kafka

import com.panpal.service.config.KafkaConfig.Companion.ANALYSIS_REQUESTED_TOPIC
import dto.event.AnalysisRequestedEvent
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

/**
 * Sends analysis requests to Kafka. Keyed by mediaId so events for the same
 * media stay ordered on one partition. A failed send is only logged: the
 * StuckAnalysisSweeper re-publishes media left in PENDING.
 */
@Component
class AnalysisEventPublisher(
    private val kafkaTemplate: KafkaTemplate<String, String>,
    private val eventSerializer: EventSerializer
) {
    private val logger = LoggerFactory.getLogger(AnalysisEventPublisher::class.java)

    fun publish(event: AnalysisRequestedEvent) {
        kafkaTemplate.send(ANALYSIS_REQUESTED_TOPIC, event.mediaId.toString(), eventSerializer.serialize(event))
            .whenComplete { result, ex ->
                if (ex != null) {
                    logger.error("Failed to publish analysis request for media ${event.mediaId}: ${ex.message}")
                } else {
                    logger.info(
                        "Published analysis request for media ${event.mediaId} " +
                            "(reason=${event.reason}, partition=${result.recordMetadata.partition()}, " +
                            "offset=${result.recordMetadata.offset()})"
                    )
                }
            }
    }
}

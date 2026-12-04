package com.panpal.service.service.kafka

import com.panpal.service.config.KafkaConfig.Companion.ANALYSIS_REQUESTED_TOPIC
import com.panpal.service.repository.MediaRepository
import com.panpal.service.service.ai.CookingAnalysisService
import dto.ProcessingStatusType
import dto.event.AnalysisRequestedEvent
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component
import java.time.Duration

/**
 * Runs AI analysis for `media.analysis.requested` events (replaces the old @Async ChefService).
 *
 * Delivery is at-least-once, so the consumer is idempotent: media that is missing,
 * deleted, or no longer PENDING is skipped. Exceptions propagate to the container's
 * error handler (KafkaConfig), which retries with backoff and then dead-letters.
 * No DB transaction is held across the Gemini call.
 */
@Component
class AnalysisRequestConsumer(
    private val mediaRepository: MediaRepository,
    private val eventSerializer: EventSerializer,
    @Autowired(required = false) private val cookingAnalysisService: CookingAnalysisService?,
    @Value("\${analysis.gemini-timeout-seconds:30}") private val geminiTimeoutSeconds: Long
) {
    private val logger = LoggerFactory.getLogger(AnalysisRequestConsumer::class.java)

    @KafkaListener(
        topics = [ANALYSIS_REQUESTED_TOPIC],
        concurrency = "\${analysis.consumer.concurrency:2}"
    )
    fun consume(record: ConsumerRecord<String, String>) {
        val event = eventSerializer.deserialize(record.value(), AnalysisRequestedEvent::class.java)
        val mediaId = event.mediaId

        val entity = mediaRepository.findById(mediaId).orElse(null)
        if (entity == null || entity.deletedAt != null || entity.status != ProcessingStatusType.PENDING) {
            logger.info("Skipping analysis for media $mediaId: missing, deleted, or not PENDING (reason=${event.reason})")
            return
        }

        val analysisService = cookingAnalysisService ?: run {
            logger.warn("CookingAnalysisService disabled. Skipping media $mediaId")
            return
        }

        logger.info("Analyzing media $mediaId (reason=${event.reason}, partition=${record.partition()}, offset=${record.offset()})")

        val result = analysisService.analyzeImage(entity.fileUrl)
            .block(Duration.ofSeconds(geminiTimeoutSeconds))
            ?: throw IllegalStateException("AI returned no result for media $mediaId")

        entity.apply {
            dishTitle = result.dishTitle
            score = result.score
            isDangerous = result.isDangerous
            feedbackText = result.overview
            feedbackTechnique = result.technique
            feedbackSafety = result.safety
            feedbackQuality = result.quality
            feedbackNextSteps = result.nextSteps
            status = ProcessingStatusType.COMPLETED
        }
        mediaRepository.save(entity)

        logger.info("Analysis completed for media $mediaId")
    }
}

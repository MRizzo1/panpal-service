package com.panpal.service.service.kafka

import com.panpal.service.repository.MediaRepository
import dto.ProcessingStatusType
import dto.event.AnalysisReason
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.ApplicationEventPublisher
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Safety net for the commit → Kafka publish gap: if a publish failed (broker down,
 * app crashed right after commit), the media would sit in PENDING forever. Media
 * that has been PENDING longer than the threshold is re-published with reason=RECOVERY.
 *
 * The threshold must exceed the worst-case in-flight time (see the `analysis` block
 * in application.yaml), or work that is still running gets re-sent. That would be
 * harmless (the consumer is idempotent) but wasteful.
 */
@Component
class StuckAnalysisSweeper(
    private val mediaRepository: MediaRepository,
    private val eventPublisher: ApplicationEventPublisher,
    @Value("\${analysis.sweeper.threshold-minutes:10}") private val thresholdMinutes: Long
) {
    private val logger = LoggerFactory.getLogger(StuckAnalysisSweeper::class.java)

    @Scheduled(
        fixedDelayString = "\${analysis.sweeper.interval-ms:120000}",
        initialDelayString = "\${analysis.sweeper.interval-ms:120000}"
    )
    @Transactional
    fun sweep() {
        val cutoff = Instant.now().minus(thresholdMinutes, ChronoUnit.MINUTES)
        val stuck = mediaRepository.findTop100ByStatusAndDeletedAtIsNullAndUpdatedAtBeforeOrderByUpdatedAtAsc(
            ProcessingStatusType.PENDING,
            cutoff
        )
        if (stuck.isEmpty()) return

        logger.info("Sweeper re-publishing ${stuck.size} media stuck in PENDING since before $cutoff")

        stuck.forEach { entity ->
            // Bump updated_at so the next tick doesn't pick it up again.
            entity.updatedAt = Instant.now()
            mediaRepository.save(entity)
            // Published to Kafka after this transaction commits (AnalysisEventListener),
            // so this row update can't overwrite a result the consumer saves meanwhile.
            eventPublisher.publishEvent(
                AnalysisRequestedSpringEvent(entity.id!!, entity.uploadedBy, AnalysisReason.RECOVERY)
            )
        }
    }
}

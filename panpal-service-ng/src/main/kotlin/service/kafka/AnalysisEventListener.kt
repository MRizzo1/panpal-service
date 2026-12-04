package com.panpal.service.service.kafka

import dto.event.AnalysisRequestedEvent
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

/**
 * Bridges committed DB changes to Kafka. With AFTER_COMMIT the consumer never
 * sees a mediaId whose PENDING row is not yet visible.
 *
 * Note: this listener does nothing if the event is published outside a
 * transaction. Publish from a @Transactional method or a TransactionTemplate.
 */
@Component
class AnalysisEventListener(
    private val publisher: AnalysisEventPublisher
) {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onAnalysisRequested(event: AnalysisRequestedSpringEvent) {
        publisher.publish(
            AnalysisRequestedEvent(
                mediaId = event.mediaId,
                requestedBy = event.requestedBy,
                reason = event.reason
            )
        )
    }
}

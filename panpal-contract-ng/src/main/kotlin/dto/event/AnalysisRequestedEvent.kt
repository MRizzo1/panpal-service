package dto.event

import java.time.Instant
import java.util.UUID

/**
 * Payload on the `media.analysis.requested` Kafka topic (hub decision 0001).
 * The message key is [mediaId], so all events for one media share a partition.
 */
data class AnalysisRequestedEvent(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val eventId: UUID = UUID.randomUUID(),
    val mediaId: UUID,
    val requestedBy: String,
    val reason: AnalysisReason,
    val occurredAt: Instant = Instant.now()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

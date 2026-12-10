package com.panpal.service.service.kafka

import dto.event.AnalysisReason
import java.util.UUID

/**
 * In-process Spring event raised inside the DB transaction that sets media to
 * PENDING. AnalysisEventListener forwards it to Kafka only after that commit.
 */
data class AnalysisRequestedSpringEvent(
    val mediaId: UUID,
    val requestedBy: String,
    val reason: AnalysisReason
)

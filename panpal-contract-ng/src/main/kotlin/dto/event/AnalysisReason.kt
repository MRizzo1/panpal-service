package dto.event

/** Why an AI analysis was requested. Visible on each event in Kafka UI. */
enum class AnalysisReason {
    UPLOAD,
    REANALYZE,
    RECOVERY
}

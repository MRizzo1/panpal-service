

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Case status arrest details list response")
data class HealthResponse(
    val arrests: List<CaseStatusArrestDetailsResponse>
)
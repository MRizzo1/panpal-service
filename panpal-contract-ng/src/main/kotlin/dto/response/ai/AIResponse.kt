package dto.response.ai

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Response from Gemini AI analysis, containing a list of candidate dishes identified in the cooking media")
data class AIResponse(
    @Schema(description = "List of candidate dishes identified by AI, where each candidate contains the content details of the identified dish")
    val candidates: List<AICandidateResponse>?
)
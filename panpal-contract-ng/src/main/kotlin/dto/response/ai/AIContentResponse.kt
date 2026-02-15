package dto.response.ai

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Response from Gemini AI analysis for the content details of an identified dish, containing a list of parts that describe the dish in more detail")
data class AIContentResponse(
    @Schema(description = "List of parts that describe the dish in more detail, such as ingredients, cooking steps, or techniques identified by AI")
    val parts: List<AIPartResponse>?
)
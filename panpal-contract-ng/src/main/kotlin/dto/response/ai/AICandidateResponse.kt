package dto.response.ai

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Response from Gemini AI analysis for a single candidate dish, containing the content details of the identified dish")
data class AICandidateResponse(
    @Schema(description = "Content details of the identified dish, containing a list of parts that describe the dish in more detail, such as ingredients, cooking steps, or techniques identified by AI")
    val content: AIContentResponse?
)
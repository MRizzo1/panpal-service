package dto.response.ai

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Response from Gemini AI analysis for a single part of the content details of an identified dish, containing the text description of that part")
data class AIPartResponse (
    @Schema(description = "Text description of the part identified by AI, such as an ingredient, cooking step, or technique", example = "Boil the pasta until al dente")
    val text: String?
)


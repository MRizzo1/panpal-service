package dto.response.ai

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "AI analysis result for a cooking video or image")
data class CookingAnalysisResponse(
    @Schema(description = "Dish title identified by AI", example = "Spaghetti Carbonara")
    val dishTitle: String,
    @Schema(description = "Technique score from 0 to 100, where higher is better", example = "85")
    val score: Int,
    @Schema(description = "Whether the cooking technique is considered dangerous", example = "false")
    val isDangerous: Boolean,
    @Schema(description = "Detailed feedback from AI analysis", example = "Your pasta was slightly undercooked. Try boiling it for an additional 1-2 minutes.")
    val feedback: String
)

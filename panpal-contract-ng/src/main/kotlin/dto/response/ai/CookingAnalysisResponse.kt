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
    @Schema(description = "Short 2-3 sentence overview of the analysis")
    val overview: String,
    @Schema(description = "Technique feedback")
    val technique: String,
    @Schema(description = "Safety feedback")
    val safety: String,
    @Schema(description = "Quality feedback")
    val quality: String,
    @Schema(description = "Concrete changes for next time")
    val nextSteps: String
)

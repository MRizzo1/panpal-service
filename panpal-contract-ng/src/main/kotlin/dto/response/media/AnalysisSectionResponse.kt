package dto.response.media

import dto.AnalysisSectionType
import io.swagger.v3.oas.annotations.media.Schema

data class AnalysisSectionResponse(
    @Schema(description = "Feedback category", example = "TECHNIQUE")
    val category: AnalysisSectionType,

    @Schema(description = "Feedback text for this category")
    val text: String
)

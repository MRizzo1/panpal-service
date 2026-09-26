package dto.response.media

import dto.MediaType
import dto.ProcessingStatusType
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

data class MediaResponse (
    @Schema(description = "Media ID")
    val id: UUID,

    @Schema(description = "Media Url")
    val fileUrl: String,

    @Schema(description = "Media type, IMAGE or VIDEO")
    val type: MediaType,

    @Schema(description = "Processing status of the media")
    val status: ProcessingStatusType,

    @Schema(description = "Evaluation title", example = "Slightly Burnt Onions")
    val title: String?,

    @Schema(description = "Evaluation score", example = "1")
    val score: Int?,

    @Schema(description = "If the technique is dangerous", example = "false")
    val isDangerous: Boolean?,

    @Schema(description = "Advice by IA", example = "Watch those fingers!")
    val advice: String?,

    @Schema(description = "Structured feedback sections for frontend mapping")
    val sections: List<AnalysisSectionResponse>,

    @Schema(description = "User ID of the uploader")
    val uploadedBy: String,

    @Schema(description = "Created date")
    val createdAt: Instant,

    @Schema(description = "Updated date")
    val updatedAt: Instant
)
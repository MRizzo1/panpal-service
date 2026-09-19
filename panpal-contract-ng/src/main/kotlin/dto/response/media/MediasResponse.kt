package dto.response.media

import io.swagger.v3.oas.annotations.media.Schema

data class MediasResponse (
    @Schema(description = "list of media")
    val medias: List<MediaResponse>,

    @Schema(description = "media total")
    val totalDocuments: Long,

    @Schema(description = "total number of pages")
    val totalPages: Int
)
package com.panpal.service.rest

import com.panpal.service.service.MediaService
import com.panpal.service.service.MediaUploadValidator
import dto.ProcessingStatusType
import dto.response.media.MediaResponse
import dto.response.media.MediasResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

@RestController
@RequestMapping("/media")
@SecurityRequirement(name = "bearerAuth")
class MediaController(
    private val mediaService: MediaService,
    private val mediaUploadValidator: MediaUploadValidator
) {

    @Operation(
        summary = "Upload cooking video or image",
        description = "Uploads a file to Backblaze storage and queues it for AI analysis."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Upload successful, analysis pending",
            ),
            ApiResponse(responseCode = "400", description = "Empty file, unsupported type, or content that does not match the type"),
            ApiResponse(responseCode = "401", description = "Unauthorized - You must be logged in"),
            ApiResponse(responseCode = "413", description = "File exceeds the 10 MB limit"),
            ApiResponse(responseCode = "500", description = "Storage or Database error")
        ]
    )
    @PostMapping(
        value = ["/upload"],
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    @ResponseStatus(HttpStatus.OK)
    fun uploadMedia(
        @Parameter(description = "The video or image file to analyze", required = true)
        @RequestParam("file")
        file: MultipartFile,
    ): MediaResponse {
        mediaUploadValidator.validate(file)
        return mediaService.uploadMedia(file)
    }

    @Operation(
        summary = "List my uploads",
        description = "Returns all uploads for the authenticated user, with optional filters by status, score range, and danger flag."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "List of uploads"),
            ApiResponse(responseCode = "401", description = "Unauthorized")
        ]
    )
    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @ResponseStatus(HttpStatus.OK)
    fun listMedia(
        @PageableDefault(
            size = 10,
            page = 0,
            sort = ["createdAt", "updatedAt"],
            direction = Sort.Direction.DESC
        )
        pageRequest: Pageable,
        @Parameter(description = "Filter by processing status (PENDING, COMPLETED, FAILED)")
        @RequestParam(required = false) status: ProcessingStatusType?,
        @Parameter(description = "Minimum score filter (inclusive)")
        @RequestParam(required = false) minScore: Int?,
        @Parameter(description = "Maximum score filter (inclusive)")
        @RequestParam(required = false) maxScore: Int?,
        @Parameter(description = "Filter by dangerous flag")
        @RequestParam(required = false) isDangerous: Boolean?
    ): MediasResponse = mediaService.listMedia(pageRequest, status, minScore, maxScore, isDangerous)

    @Operation(
        summary = "Get a specific dish",
        description = "Returns the details and AI feedback for a specific upload ID."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Found"),
            ApiResponse(responseCode = "404", description = "Dish not found (or belongs to another chef)")
        ]
    )
    @GetMapping(value = ["/{id}"], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun getMedia(
        @Parameter(description = "The UUID of the dish", required = true)
        @PathVariable id: UUID,
    ): MediaResponse = mediaService.getMedia(id)

    @Operation(
        summary = "Re-analyze cooking media",
        description = "Triggers a new AI analysis for an existing upload. Useful if the initial analysis failed or you want updated feedback."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Re-analysis triggered"),
            ApiResponse(responseCode = "404", description = "Media not found")
        ]
    )
    @PostMapping(value = ["/{id}/analyze"], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun reanalyzeMedia(
        @Parameter(description = "The UUID of the media to re-analyze", required = true)
        @PathVariable id: UUID,
    ): MediaResponse = mediaService.reanalyzeMedia(id)

    @Operation(
        summary = "Delete cooking media",
        description = "Delete media if it belongs to the authenticated user. This will mark the media as deleted and remove the file from storage, but keep the record for audit purposes."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Deletion triggered"),
            ApiResponse(responseCode = "404", description = "Media not found")
        ]
    )
    @DeleteMapping(value = ["/{id}"], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun deleteMedia(
        @Parameter(description = "The UUID of the media to delete", required = true)
        @PathVariable id: UUID,
    ) = mediaService.deleteMedia(id)
}
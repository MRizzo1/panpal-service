package com.panpal.service.mapping

import com.panpal.service.domain.MediaEntity
import dto.response.media.MediaResponse
import dto.response.media.MediasResponse
import org.springframework.data.domain.Page

fun Page<MediaEntity>.toDto(): MediasResponse = MediasResponse(
    toList().map { it.toDto() },
    totalElements,
    totalPages
)


fun MediaEntity.toDto(): MediaResponse = MediaResponse(
    id = id!!,
    fileUrl = fileUrl,
    type = mediaType,
    status = status,
    score = score,
    isDangerous = isDangerous,
    advice = feedbackText,
    title = dishTitle,
    uploadedBy = uploadedBy,
    createdAt = createdAt,
    updatedAt = updatedAt
)
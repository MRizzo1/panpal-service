package com.panpal.service.mapping

import com.panpal.service.domain.MediaEntity
import dto.AnalysisSectionType
import dto.response.media.AnalysisSectionResponse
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
    sections = toAnalysisSections(),
    title = dishTitle,
    uploadedBy = uploadedBy,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun MediaEntity.toAnalysisSections(): List<AnalysisSectionResponse> = listOfNotNull(
    feedbackTechnique.toSection(AnalysisSectionType.TECHNIQUE),
    feedbackSafety.toSection(AnalysisSectionType.SAFETY),
    feedbackQuality.toSection(AnalysisSectionType.QUALITY),
    feedbackNextSteps.toSection(AnalysisSectionType.NEXT_STEPS)
)

private fun String?.toSection(category: AnalysisSectionType): AnalysisSectionResponse? =
    takeIf { !it.isNullOrBlank() }?.let { AnalysisSectionResponse(category, it) }
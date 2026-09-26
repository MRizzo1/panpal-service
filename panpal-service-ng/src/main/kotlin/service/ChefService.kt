package com.panpal.service.service

import com.panpal.service.repository.MediaRepository
import com.panpal.service.service.ai.CookingAnalysisService
import dto.ProcessingStatusType
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ChefService(
    private val mediaRepository: MediaRepository,
    @Autowired(required = false) private val cookingAnalysisService: CookingAnalysisService?
) {
    private val logger = LoggerFactory.getLogger(ChefService::class.java)

    @Async
    fun cookFeedback(mediaId: UUID) {
        val entity = mediaRepository.findById(mediaId).orElse(null) ?: run {
            logger.warn("Chef skipped media $mediaId: not found")
            return
        }

        val analysisService = cookingAnalysisService ?: run {
            logger.warn("CookingAnalysisService disabled. Skipping media $mediaId")
            return
        }

        try {
            logger.info("Chef is analyzing media: $mediaId")

            val result = analysisService.analyzeImage(entity.fileUrl).block()
                ?: throw IllegalStateException("AI returned null")

            entity.apply {
                dishTitle = result.dishTitle
                score = result.score
                isDangerous = result.isDangerous
                feedbackText = result.overview
                feedbackTechnique = result.technique
                feedbackSafety = result.safety
                feedbackQuality = result.quality
                feedbackNextSteps = result.nextSteps
                status = ProcessingStatusType.COMPLETED
            }
            logger.info("Chef finished analyzing media: $mediaId")

        } catch (e: Exception) {
            logger.error("Chef failed to analyze media $mediaId: ${e.message}")
            entity.status = ProcessingStatusType.FAILED
            entity.feedbackText = "AI Error: ${e.message}"
        }

        mediaRepository.save(entity)
    }
}
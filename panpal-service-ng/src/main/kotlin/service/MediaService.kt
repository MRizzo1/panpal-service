package com.panpal.service.service

import com.panpal.service.domain.MediaEntity
import com.panpal.service.mapping.toDto
import com.panpal.service.repository.MediaRepository
import com.panpal.service.service.storage.StorageService
import dto.MediaType
import dto.response.media.MediaResponse
import jakarta.persistence.EntityNotFoundException
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import com.panpal.service.service.ai.CookingAnalysisService
import dto.ProcessingStatusType
import org.springframework.beans.factory.annotation.Autowired

@Service
class MediaService(
    private val storageService: StorageService,
    private val userService: UserService,
    private val mediaRepository: MediaRepository
) {
    @Autowired(required = false)
    private var cookingAnalysisService: CookingAnalysisService? = null

    companion object {
        private val logger = LoggerFactory.getLogger(MediaService::class.java)
    }

    @Transactional
    fun uploadMedia(file: MultipartFile): MediaResponse {
        val url = storageService.upload(file)

        val entity = mediaRepository.save(
            MediaEntity(
                uploadedBy = userService.getCurrentAuth0Id(),
                fileUrl = url,
                mediaType = MediaType.IMAGE
            )
        )

        triggerAnalysis(entity)

        return entity.toDto()
    }

    fun triggerAnalysis(entity: MediaEntity) {
        val analysisService = cookingAnalysisService ?: run {
            logger.warn("CookingAnalysisService not available, skipping analysis for media ${entity.id}")
            return
        }
        
        analysisService.analyzeImage(entity.fileUrl)
            .subscribe(
                { result ->
                    entity.dishTitle = result.dishTitle
                    entity.score = result.score
                    entity.isDangerous = result.isDangerous
                    entity.feedbackText = result.feedback
                    entity.status = ProcessingStatusType.COMPLETED
                    mediaRepository.save(entity)
                    logger.info("Analysis completed for media ${entity.id}")
                },
                { error ->
                    logger.error("Analysis failed for media ${entity.id}: ${error.message}")
                    entity.status = ProcessingStatusType.FAILED
                    entity.feedbackText = "Analysis failed: ${error.message}"
                    mediaRepository.save(entity)
                }
            )
    }

    @Transactional
    fun reanalyzeMedia(id: UUID): MediaResponse {
        val currentUserId = userService.getCurrentAuth0Id()
        val entity = mediaRepository.findByIdAndUploadedBy(id, currentUserId)
            ?: throw EntityNotFoundException("Media with id $id not found")

        entity.status = ProcessingStatusType.PENDING
        mediaRepository.save(entity)

        triggerAnalysis(entity)

        return entity.toDto()
    }

    fun getMedia(id: UUID): MediaResponse {
        val entity = mediaRepository.findById(id)
            .orElseThrow { EntityNotFoundException("Media with id $id not found") }
        return entity.toDto()
    }

    @Transactional
    fun deleteMedia(id: UUID) {
        val currentUserId = userService.getCurrentAuth0Id()
        val entity = mediaRepository.findByIdAndUploadedBy(id, currentUserId) ?: throw EntityNotFoundException("Media with id $id not found")

        entity.deletedAt = Instant.now()

        storageService.delete(entity.fileUrl)
        mediaRepository.save(entity)
    }

    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    fun purgeDeletedMedia() {
        val thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS)
        val mediaToPurge = mediaRepository.findAllByDeletedAtBefore(thirtyDaysAgo)

        if (mediaToPurge.isEmpty()) return

        logger.info("Starting purge of ${mediaToPurge.size} expired media files...")

        mediaToPurge.forEach { media ->
            try {
                storageService.delete(media.fileUrl)
                mediaRepository.delete(media)
            } catch (e: Exception) {
                logger.error("Failed to purge media ${media.id}: ${e.message}")
            }
        }
    }
}
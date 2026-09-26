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
import dto.ProcessingStatusType
import dto.response.media.MediasResponse
import org.springframework.data.domain.Pageable

@Service
class MediaService(
    private val storageService: StorageService,
    private val userService: UserService,
    private val chefService: ChefService,
    private val mediaRepository: MediaRepository
) {
    companion object {
        private val logger = LoggerFactory.getLogger(MediaService::class.java)
    }

    fun uploadMedia(file: MultipartFile): MediaResponse {
        val url = storageService.upload(file)

        val entity = mediaRepository.save(
            MediaEntity(
                uploadedBy = userService.getCurrentAuth0Id(),
                fileUrl = url,
                mediaType = MediaType.IMAGE
            )
        )

        chefService.cookFeedback(entity.id!!)

        return entity.toDto()
    }

    fun reanalyzeMedia(id: UUID): MediaResponse {
        val currentUserId = userService.getCurrentAuth0Id()
        val entity = mediaRepository.findByIdAndUploadedBy(id, currentUserId)
            ?: throw EntityNotFoundException("Media with id $id not found")

        entity.status = ProcessingStatusType.PENDING
        entity.feedbackText = null
        entity.feedbackTechnique = null
        entity.feedbackSafety = null
        entity.feedbackQuality = null
        entity.feedbackNextSteps = null
        mediaRepository.save(entity)

        chefService.cookFeedback(entity.id!!)

        return entity.toDto()
    }

    fun listMedia(
        pageRequest: Pageable,
        status: ProcessingStatusType?,
        minScore: Int?,
        maxScore: Int?,
        isDangerous: Boolean?
    ): MediasResponse {
        val currentUserId = userService.getCurrentAuth0Id()
        return mediaRepository.findAllByFilters(pageRequest, currentUserId, status, minScore, maxScore, isDangerous).toDto()
    }

    fun getMedia(id: UUID): MediaResponse {
        val currentUserId = userService.getCurrentAuth0Id()
        val entity = mediaRepository.findByIdAndUploadedByAndDeletedAtIsNull(id, currentUserId)
            ?: throw EntityNotFoundException("Media with id $id not found")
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
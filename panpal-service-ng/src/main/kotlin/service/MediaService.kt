package com.panpal.service.service

import com.panpal.service.domain.MediaEntity
import com.panpal.service.mapping.toDto
import com.panpal.service.repository.MediaRepository
import dto.MediaType
import dto.response.media.MediaResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

@Service
class MediaService(
    private val s3StorageService: S3StorageService,
    private val userService: UserService,
    private val mediaRepository: MediaRepository
) {

    @Transactional
    fun uploadMedia(file: MultipartFile): MediaResponse {
        val url = s3StorageService.upload(file)

        val entity = mediaRepository.save(
            MediaEntity(
                uploadedBy = userService.getCurrentAuth0Id(),
                fileUrl = url,
                mediaType = MediaType.IMAGE
            )
        )
        return entity.toDto()
    }

    fun getMedia(id: UUID): MediaResponse {
        val entity = mediaRepository.getReferenceById(id)
        return entity.toDto()
    }
}
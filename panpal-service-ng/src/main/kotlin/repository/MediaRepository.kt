package com.panpal.service.repository

import com.panpal.service.domain.MediaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

@Repository
interface MediaRepository : JpaRepository<MediaEntity, UUID> {
   fun findByIdAndUploadedBy(id: UUID, uploadedBy: String): MediaEntity?
   fun findAllByUploadedBy(uploadedBy: String): List<MediaEntity>

   @Query(value = "SELECT * FROM media WHERE deleted_at < :deletedAt", nativeQuery = true)
   fun findAllByDeletedAtBefore(deletedAt: Instant): List<MediaEntity>
}

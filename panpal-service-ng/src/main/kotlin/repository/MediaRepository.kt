package com.panpal.service.repository

import com.panpal.service.domain.MediaEntity
import dto.ProcessingStatusType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

@Repository
interface MediaRepository : JpaRepository<MediaEntity, UUID> {
   fun findByIdAndUploadedBy(id: UUID, uploadedBy: String): MediaEntity?
   fun findByIdAndUploadedByAndDeletedAtIsNull(id: UUID, uploadedBy: String): MediaEntity?
   fun findAllByUploadedBy(uploadedBy: String): List<MediaEntity>

   @Query("""
       SELECT m FROM MediaEntity m
       WHERE m.uploadedBy = :uploadedBy
       AND m.deletedAt IS NULL
       AND (:status IS NULL OR m.status = :status)
       AND (:minScore IS NULL OR m.score >= :minScore)
       AND (:maxScore IS NULL OR m.score <= :maxScore)
       AND (:isDangerous IS NULL OR m.isDangerous = :isDangerous)
       ORDER BY m.createdAt DESC
   """)
   fun findAllByFilters(
       pageable: Pageable,
       uploadedBy: String,
       status: ProcessingStatusType?,
       minScore: Int?,
       maxScore: Int?,
       isDangerous: Boolean?
   ): Page<MediaEntity>

   @Query(value = "SELECT * FROM media WHERE deleted_at < :deletedAt", nativeQuery = true)
   fun findAllByDeletedAtBefore(deletedAt: Instant): List<MediaEntity>

   /** Oldest-first batch of media stuck in [status] since before [cutoff]; used by StuckAnalysisSweeper. */
   fun findTop100ByStatusAndDeletedAtIsNullAndUpdatedAtBeforeOrderByUpdatedAtAsc(
       status: ProcessingStatusType,
       cutoff: Instant
   ): List<MediaEntity>
}

package com.panpal.service.domain

import dto.MediaType
import dto.ProcessingStatusType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "media")
data class MediaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    val id: UUID? = null,

    @Column(name = "uploaded_by", nullable = false)
    val uploadedBy: String,

    @Column(name = "file_url", nullable = false)
    val fileUrl: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    var status: ProcessingStatusType = ProcessingStatusType.PENDING,

    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", nullable = false)
    val mediaType: MediaType,

    @Column(name = "score")
    var score: Int? = null,

    @Column(name = "is_dangerous", nullable = false)
    var isDangerous: Boolean = false,

    @Column(columnDefinition = "TEXT")
    var feedbackText: String? = null,

    @Column(name = "feedback_technique", columnDefinition = "TEXT")
    var feedbackTechnique: String? = null,

    @Column(name = "feedback_safety", columnDefinition = "TEXT")
    var feedbackSafety: String? = null,

    @Column(name = "feedback_quality", columnDefinition = "TEXT")
    var feedbackQuality: String? = null,

    @Column(name = "feedback_next_steps", columnDefinition = "TEXT")
    var feedbackNextSteps: String? = null,

    @Column(name = "dish_title")
    var dishTitle: String? = null,

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    val createdAt: Instant = Instant.now(),

    @Column(name = "updated_at")
    @UpdateTimestamp
    var updatedAt: Instant = Instant.now(),

    @Column(name = "deleted_at")
    var deletedAt: Instant? = null
)
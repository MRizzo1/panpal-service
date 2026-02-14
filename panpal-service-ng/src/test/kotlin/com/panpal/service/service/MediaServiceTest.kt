package com.panpal.service.service

import com.panpal.service.BaseTest
import com.panpal.service.domain.MediaEntity
import dto.MediaType
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@DisplayName("MediaService")
class MediaServiceTest : BaseTest() {

    @Autowired
    private lateinit var mediaService: MediaService

    @AfterAll
    @BeforeEach
    fun cleanUp() {
        mediaRepository.deleteAll()
        userRepository.deleteAll()
    }

    private fun saveTestMedia(
        uploadedBy: String,
        deletedAt: Instant? = null
    ): MediaEntity {
        return mediaRepository.save(
            MediaEntity(
                uploadedBy = uploadedBy,
                fileUrl = "https://test-storage.example.com/test-bucket/test-file.jpg",
                mediaType = MediaType.IMAGE,
                isDangerous = false,
                deletedAt = deletedAt
            )
        )
    }

    @DisplayName("purgeDeletedMedia")
    @Nested
    inner class PurgeDeletedMedia {

        @Test
        fun `purges media deleted more than 30 days ago`() {
            val thirtyOneDaysAgo = Instant.now().minus(31, ChronoUnit.DAYS)
            val deletedMedia = saveTestMedia(
                uploadedBy = "auth0|purge-user",
                deletedAt = thirtyOneDaysAgo
            )

            mediaService.purgeDeletedMedia()

            val remaining = mediaRepository.findAll()
            assertTrue(remaining.none { it.id == deletedMedia.id })
        }

        @Test
        fun `does not purge media deleted less than 30 days ago`() {
            val twentyNineDaysAgo = Instant.now().minus(29, ChronoUnit.DAYS)
            val recentlyDeletedMedia = saveTestMedia(
                uploadedBy = "auth0|recent-delete-user",
                deletedAt = twentyNineDaysAgo
            )

            mediaService.purgeDeletedMedia()

            val remaining = mediaRepository.findAll()
            assertTrue(remaining.any { it.id == recentlyDeletedMedia.id })
        }

        @Test
        fun `does not purge non-deleted media`() {
            val activeMedia = saveTestMedia(
                uploadedBy = "auth0|active-user",
                deletedAt = null
            )

            mediaService.purgeDeletedMedia()

            val remaining = mediaRepository.findAll()
            assertTrue(remaining.any { it.id == activeMedia.id })
        }

        @Test
        fun `handles empty result set gracefully`() {
            // No media in database
            mediaService.purgeDeletedMedia()

            assertEquals(0, mediaRepository.count())
        }
    }
}

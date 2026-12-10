package com.panpal.service.rest

import com.panpal.service.BaseTest
import com.panpal.service.BaseTestClient.Companion.testRestRequestAndObtainBodyByStatus
import com.panpal.service.domain.MediaEntity
import dto.AnalysisSectionType
import dto.MediaType
import dto.ProcessingStatusType
import dto.response.media.MediaResponse
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockMultipartFile
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@DisplayName("/media")
class MediaControllerTest : BaseTest() {

    private lateinit var testUser: com.panpal.service.context.TestAuthContext.MockUser

    @AfterAll
    @BeforeEach
    fun cleanUp() {
        mediaRepository.deleteAll()
        userRepository.deleteAll()
    }


    @DisplayName("POST /media/upload")
    @Nested
    inner class UploadMedia {

        @Test
        fun `Upload returns 401 when not authenticated`() {
            val file = createTestFile()
            mediaClient.uploadMediaUnauthenticated(file).expectStatus().isUnauthorized
        }

        @Test
        fun `Upload returns media response when authenticated`() {
            testUser = loginAs(
                sub = "auth0|upload-test-user",
                email = "uploader@example.com",
                name = "Upload User"
            )

            val file = createTestFile()
            val response = testRestRequestAndObtainBodyByStatus<MediaResponse>(
                mediaClient.uploadMedia(file)
            )!!

            assertNotNull(response.id)
            assertEquals(testUser.sub, response.uploadedBy)
            assertEquals(MediaType.IMAGE, response.type)
            assertEquals(ProcessingStatusType.PENDING, response.status)
            assertNotNull(response.fileUrl)
        }

        @Test
        fun `Upload returns 400 for an unsupported file type`() {
            loginAs()
            val file = createTestFile(name = "notes.txt", contentType = "text/plain")

            mediaClient.uploadMedia(file).expectStatus().isBadRequest
                .expectBody().jsonPath("$.message").isEqualTo("Unsupported file type. Allowed: JPEG, PNG, WEBP")
            assertEquals(0, mediaRepository.count())
        }

        @Test
        fun `Upload returns 400 when content does not match the declared type`() {
            loginAs()
            val file = createTestFile(name = "fake.png", contentType = "image/png", content = "not a png".toByteArray())

            mediaClient.uploadMedia(file).expectStatus().isBadRequest
                .expectBody().jsonPath("$.message").isEqualTo("File content does not match its type")
            assertEquals(0, mediaRepository.count())
        }

        @Test
        fun `Upload returns 400 for an empty file`() {
            loginAs()
            val file = createTestFile(content = ByteArray(0))

            mediaClient.uploadMedia(file).expectStatus().isBadRequest
                .expectBody().jsonPath("$.message").isEqualTo("File is empty")
            assertEquals(0, mediaRepository.count())
        }
    }

    @DisplayName("GET /media/{id}")
    @Nested
    inner class GetMedia {

        @Test
        fun `Get media returns 401 when not authenticated`() {
            val mediaId = UUID.randomUUID()
            mediaClient.getMediaUnauthenticated(mediaId).expectStatus().isUnauthorized
        }

        @Test
        fun `Get media returns media response when authenticated`() {
            testUser = loginAs(
                sub = "auth0|get-media-user",
                email = "getter@example.com",
                name = "Getter User"
            )

            val savedMedia = saveTestMedia(uploadedBy = testUser.sub)

            val response = testRestRequestAndObtainBodyByStatus<MediaResponse>(
                mediaClient.getMedia(savedMedia.id!!)
            )!!

            assertEquals(savedMedia.id, response.id)
            assertEquals(savedMedia.fileUrl, response.fileUrl)
            assertEquals(savedMedia.uploadedBy, response.uploadedBy)
            assertEquals(savedMedia.mediaType, response.type)
            assertEquals(savedMedia.status, response.status)
        }

        @Test
        fun `Get media returns structured sections for completed analysis`() {
            testUser = loginAs(
                sub = "auth0|sections-user",
                email = "sections@example.com",
                name = "Sections User"
            )

            val savedMedia = saveTestMedia(
                uploadedBy = testUser.sub,
                status = ProcessingStatusType.COMPLETED,
                feedback = "The toast is charred. Heat control and timing are the main issues.",
                feedbackTechnique = "The bread was left too long or on too high a setting.",
                feedbackSafety = "Heavy charring and smoke are a fire risk.",
                feedbackQuality = "The toast is brittle and bitter.",
                feedbackNextSteps = "Start on a lower setting and watch for golden-brown."
            )

            val response = testRestRequestAndObtainBodyByStatus<MediaResponse>(
                mediaClient.getMedia(savedMedia.id!!)
            )!!

            assertEquals(savedMedia.feedbackText, response.advice)
            assertEquals(4, response.sections.size)
            assertEquals(AnalysisSectionType.TECHNIQUE, response.sections[0].category)
            assertEquals(savedMedia.feedbackTechnique, response.sections[0].text)
            assertEquals(AnalysisSectionType.SAFETY, response.sections[1].category)
            assertEquals(savedMedia.feedbackSafety, response.sections[1].text)
            assertEquals(AnalysisSectionType.QUALITY, response.sections[2].category)
            assertEquals(savedMedia.feedbackQuality, response.sections[2].text)
            assertEquals(AnalysisSectionType.NEXT_STEPS, response.sections[3].category)
            assertEquals(savedMedia.feedbackNextSteps, response.sections[3].text)
        }

        @Test
        fun `Get media omits blank sections`() {
            testUser = loginAs(
                sub = "auth0|blank-sections-user",
                email = "blank-sections@example.com",
                name = "Blank Sections User"
            )

            val savedMedia = saveTestMedia(
                uploadedBy = testUser.sub,
                status = ProcessingStatusType.COMPLETED,
                feedback = "Vegetables look evenly cooked.",
                feedbackTechnique = "Even heat and timing.",
                feedbackSafety = "",
                feedbackQuality = "Color is even.",
                feedbackNextSteps = null
            )

            val response = testRestRequestAndObtainBodyByStatus<MediaResponse>(
                mediaClient.getMedia(savedMedia.id!!)
            )!!

            assertEquals(listOf(AnalysisSectionType.TECHNIQUE, AnalysisSectionType.QUALITY), response.sections.map { it.category })
        }

        @Test
        fun `Get media returns empty sections for legacy feedback only`() {
            testUser = loginAs(
                sub = "auth0|legacy-feedback-user",
                email = "legacy@example.com",
                name = "Legacy User"
            )

            val savedMedia = saveTestMedia(
                uploadedBy = testUser.sub,
                status = ProcessingStatusType.COMPLETED,
                feedback = "Old essay-style feedback with no sections."
            )

            val response = testRestRequestAndObtainBodyByStatus<MediaResponse>(
                mediaClient.getMedia(savedMedia.id!!)
            )!!

            assertEquals("Old essay-style feedback with no sections.", response.advice)
            assertEquals(emptyList(), response.sections)
        }

        @Test
        fun `Get media returns 404 when media does not exist`() {
            loginAs(
                sub = "auth0|not-found-user",
                email = "notfound@example.com",
                name = "Not Found User"
            )

            val nonExistentId = UUID.randomUUID()
            mediaClient.getMedia(nonExistentId).expectStatus().isNotFound
        }

        @Test
        fun `Get media returns 404 when media belongs to another user`() {
            val otherUserId = "auth0|mario"
            val secretMedia = saveTestMedia(uploadedBy = otherUserId, fileUrl = "http://secret-pasta.jpg")

            loginAs("auth0|luigi", "luigi@example.com")
            mediaClient.getMedia(secretMedia.id!!)
                .expectStatus().isNotFound
        }

        @Test
        fun `Get media returns 404 when media is soft deleted`() {
            testUser = loginAs(
                sub = "auth0|deleted-media-user",
                email = "deleted@example.com",
                name = "Deleted User"
            )

            val deletedMedia = saveTestMedia(uploadedBy = testUser.sub)
            deletedMedia.deletedAt = java.time.Instant.now()
            mediaRepository.save(deletedMedia)

            mediaClient.getMedia(deletedMedia.id!!)
                .expectStatus().isNotFound
        }
    }

    @DisplayName("PUT /media/{id}/analyze")
    @Nested
    inner class ReanalyzeMedia {

        @Test
        fun `Reanalyze returns 401 when not authenticated`() {
            val mediaId = UUID.randomUUID()
            mediaClient.reAnalyzeMediaUnauthenticated(mediaId).expectStatus().isUnauthorized
        }

        @Test
        fun `Reanalyze resets status to PENDING`() {
            testUser = loginAs("auth0|retry-user", "retry@panpal.com")

            val media = saveTestMedia(
                uploadedBy = testUser.sub,
                status = ProcessingStatusType.FAILED,
                feedback = "Old error",
                feedbackTechnique = "Old technique",
                feedbackSafety = "Old safety",
                feedbackQuality = "Old quality",
                feedbackNextSteps = "Old next steps"
            )

            val response = testRestRequestAndObtainBodyByStatus<MediaResponse>(
                mediaClient.reAnalyzeMedia(media.id!!)
            )!!

            assertEquals(media.id, response.id)
            assertEquals(ProcessingStatusType.PENDING, response.status)
            assertEquals(emptyList(), response.sections)

            val updatedEntity = mediaRepository.findById(media.id!!).get()
            assertEquals(ProcessingStatusType.PENDING, updatedEntity.status)
            assertEquals(null, updatedEntity.feedbackText)
            assertEquals(null, updatedEntity.feedbackTechnique)
            assertEquals(null, updatedEntity.feedbackSafety)
            assertEquals(null, updatedEntity.feedbackQuality)
            assertEquals(null, updatedEntity.feedbackNextSteps)
        }

        @Test
        fun `Cannot reanalyze someone else's media`() {
            val marioId = "auth0|mario"
            val media = saveTestMedia(uploadedBy = marioId)

            loginAs("auth0|luigi", "luigi@panpal.com")

            mediaClient.reAnalyzeMedia(media.id!!)
                .expectStatus().isNotFound
        }
    }

    @DisplayName("DELETE /media/{id}")
    @Nested
    inner class DeleteMedia {

        @Test
        fun `Delete returns 401 when not authenticated`() {
            val mediaId = UUID.randomUUID()
            mediaClient.deleteMediaUnauthenticated(mediaId).expectStatus().isUnauthorized
        }

        @Test
        fun `Delete performs soft delete when authenticated`() {
            testUser = loginAs("auth0|deleter", "delete@panpal.com")
            val media = saveTestMedia(uploadedBy = testUser.sub)

            mediaClient.deleteMedia(media.id!!)
                .expectStatus().isOk

            mediaClient.getMedia(media.id!!)
                .expectStatus().isNotFound

            val deletedItem = mediaRepository.findAllByDeletedAtBefore(java.time.Instant.now())
                .find { it.id == media.id }

            assertNotNull(deletedItem) // It exists in the "Trash"
            assertNotNull(deletedItem.deletedAt) // Timestamp is set
        }

        @Test
        fun `Cannot delete someone else's media`() {
            val marioId = "auth0|mario"
            val media = saveTestMedia(uploadedBy = marioId)

            loginAs("auth0|luigi", "luigi@panpal.com")

            mediaClient.deleteMedia(media.id!!)
                .expectStatus().isNotFound

            val stillExists = mediaRepository.existsById(media.id)
            assertEquals(true, stillExists)
        }
    }
}
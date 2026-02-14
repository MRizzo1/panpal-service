package com.panpal.service.rest

import com.panpal.service.BaseTest
import com.panpal.service.BaseTestClient.Companion.testRestRequestAndObtainBodyByStatus
import com.panpal.service.domain.MediaEntity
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

    private fun createTestFile(
        name: String = "test-image.jpg",
        contentType: String = "image/jpeg",
        content: ByteArray = "test image content".toByteArray()
    ): MockMultipartFile {
        return MockMultipartFile("file", name, contentType, content)
    }

    private fun saveTestMedia(
        uploadedBy: String,
        fileUrl: String = "https://test-storage.example.com/test-bucket/test-file.jpg",
        mediaType: MediaType = MediaType.IMAGE,
        status: ProcessingStatusType = ProcessingStatusType.PENDING,
        isDangerous: Boolean = false
    ): MediaEntity {
        return mediaRepository.save(
            MediaEntity(
                uploadedBy = uploadedBy,
                fileUrl = fileUrl,
                mediaType = mediaType,
                status = status,
                isDangerous = isDangerous
            )
        )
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
        fun `Get media returns 404 when media does not exist`() {
            loginAs(
                sub = "auth0|not-found-user",
                email = "notfound@example.com",
                name = "Not Found User"
            )

            val nonExistentId = UUID.randomUUID()
            mediaClient.getMedia(nonExistentId).expectStatus().isNotFound
        }
    }
}
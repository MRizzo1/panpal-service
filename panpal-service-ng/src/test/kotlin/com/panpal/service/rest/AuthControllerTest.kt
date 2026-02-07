package com.panpal.service.rest

import com.panpal.service.BaseTestClient.Companion.testRestRequestAndObtainBodyByStatus
import com.panpal.service.BaseTest
import dto.response.auth.UserResponse
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@DisplayName("/auth")
class AuthControllerTest : BaseTest() {

    @AfterAll
    @BeforeEach
    fun cleanUp() {
        userRepository.deleteAll()
    }

    @DisplayName("GET /me")
    @Nested
    inner class GetCurrentUser {
        @Test
        fun `Auth me returns 401 when not authenticated`() {
            authClient.getCurrentUser().expectStatus().isUnauthorized
        }

        @Test
        fun `Auth me returns current user when authenticated`() {
            val auth0Id = "auth0|test-user-123"
            val email = "testuser@example.com"

            mockMvc.perform(
                get("/auth/me")
                    .with(mockAuth(sub = auth0Id, email = email, name = "Test User"))
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.auth0Id").value(auth0Id))
                .andExpect(jsonPath("$.email").value(email))
        }

        @Test
        fun `Auth me returns existing user from DB`() {
            mockMvc.perform(
                get("/auth/me")
                    // Login as the user we just saved
                    .with(mockAuth(sub = "existingUser.auth0Id", email = "existing@panpal.com"))
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)
        }
    }

    @DisplayName("PUT /me")
    @Nested
    inner class PutCurrentUser {
        @Test
        fun `Auth me returns 401 when not authenticated`() {
            val requestBody = """
            {
                "email": "newemail@example.com",
                "displayName": "New Name"
            }
        """.trimIndent()

            mockMvc.perform(
                put("/auth/me")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody)
            )
                .andExpect(status().isUnauthorized)
        }

        @Test
        fun `Auth me updates user information when authenticated`() {
            val auth0Id = "auth0|update-test-user"
            val newEmail = "updated@example.com"
            val newDisplayName = "Updated Name"

            // First create the user
            mockMvc.perform(
                get("/auth/me")
                    .with(mockAuth(sub = auth0Id, email = "original@example.com", name = "Original Name"))
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)

            // Now update the user
            val requestBody = """
            {
                "email": "$newEmail",
                "displayName": "$newDisplayName"
            }
        """.trimIndent()

            mockMvc.perform(
                put("/auth/me")
                    .with(mockAuth(sub = auth0Id, email = "original@example.com"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody)
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.auth0Id").value(auth0Id))
                .andExpect(jsonPath("$.email").value(newEmail))
                .andExpect(jsonPath("$.displayName").value(newDisplayName))
        }

        @Test
        fun `Auth me updates only email when displayName is null`() {
            val auth0Id = "auth0|partial-update-user"
            val newEmail = "newemail@example.com"

            // First create the user
            mockMvc.perform(
                get("/auth/me")
                    .with(mockAuth(sub = auth0Id, email = "old@example.com", name = "Original Name"))
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)

            // Update only email
            val requestBody = """
            {
                "email": "$newEmail",
                "displayName": null
            }
        """.trimIndent()

            mockMvc.perform(
                put("/auth/me")
                    .with(mockAuth(sub = auth0Id, email = "old@example.com"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody)
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.email").value(newEmail))
                .andExpect(jsonPath("$.displayName").value("Original Name"))
        }
    }
}

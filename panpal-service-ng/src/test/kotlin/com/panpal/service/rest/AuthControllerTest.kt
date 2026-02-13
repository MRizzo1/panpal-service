package com.panpal.service.rest

import com.panpal.service.BaseTest
import com.panpal.service.BaseTestClient.Companion.testRestRequestAndObtainBodyByStatus
import dto.request.auth.UpdateUserRequest
import dto.response.auth.UserResponse
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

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
            authClient.getCurrentUserUnauthenticated().expectStatus().isUnauthorized
        }

        @Test
        fun `Auth me returns current user when authenticated`() {
            val user = loginAs(
                sub = "auth0|test-user-123",
                email = "testuser@example.com",
                name = "Test User"
            )

            val response = testRestRequestAndObtainBodyByStatus<UserResponse>(authClient.getCurrentUser())!!

            assertEquals(response.auth0Id, user.sub)
            assertEquals(response.email, user.email)
        }
    }

    @DisplayName("PUT /me")
    @Nested
    inner class PutCurrentUser {
        @Test
        fun `Auth me updates user information when authenticated`() {
            val auth0Id = "auth0|update-test-user"
            val newEmail = "updated@example.com"
            val newDisplayName = "Updated Name"

            // First create the user
            loginAs(sub = auth0Id, email = "original@example.com", name = "Original Name")
            authClient.getCurrentUser().expectStatus().isOk


            // Now update the user
            val response = testRestRequestAndObtainBodyByStatus<UserResponse>(authClient.updateCurrentUser(UpdateUserRequest(email = newEmail, displayName = newDisplayName)))!!
            assertEquals(response.auth0Id, auth0Id)
            assertEquals(response.email, newEmail)
            assertEquals(response.displayName, newDisplayName)
        }

        @Test
        fun `Auth me updates only email when displayName is null`() {
            val auth0Id = "auth0|partial-update-user"
            val newEmail = "newemail@example.com"

            // First create the user
            loginAs(sub = auth0Id, email = "old@example.com", name = "Original Name")
            authClient.getCurrentUser().expectStatus().isOk

            // Update only email
            val response = testRestRequestAndObtainBodyByStatus<UserResponse>(authClient.updateCurrentUser(UpdateUserRequest(email = newEmail)))!!
            assertEquals(response.auth0Id, auth0Id)
            assertEquals(response.email, newEmail)
            assertEquals(response.displayName, "Original Name")
        }
    }
}

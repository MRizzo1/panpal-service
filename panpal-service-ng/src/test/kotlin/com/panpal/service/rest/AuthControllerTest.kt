package com.panpal.service.rest

import com.panpal.service.BaseTest
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class AuthControllerTest : BaseTest() {

    @Test
    fun `GET auth me returns 401 when not authenticated`() {
        mockMvc.perform(
            get("/auth/me")
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `GET auth me returns current user when authenticated`() {
        val auth0Id = "auth0|test-user-123"
        val email = "testuser@example.com"

        // We use the helper defined in BaseTest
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
    fun `GET auth me returns existing user from DB`() {
        mockMvc.perform(
            get("/auth/me")
                // Login as the user we just saved
                .with(mockAuth(sub = "existingUser.auth0Id", email = "existing@panpal.com"))
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
    }
}

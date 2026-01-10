package com.panpal.service

import com.panpal.service.config.TestSecurityConfig
import com.panpal.service.domain.UserEntity
import com.panpal.service.repository.UserRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.RequestPostProcessor
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
abstract class BaseTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Autowired
    lateinit var userRepository: UserRepository

    /**
     * Security Helper
     * Creates a valid JWT Mock for MockMvc with the specific claims
     * your SecurityConfig expects (permissions, email, etc).
     */
    fun mockAuth(
        sub: String = "auth0|${UUID.randomUUID()}",
        email: String = "test-${UUID.randomUUID()}@panpal.com",
        name: String = "Test User",
        permissions: List<String> = emptyList()
    ): RequestPostProcessor {
        return jwt().jwt { jwt ->
            jwt.subject(sub)
            jwt.claim("email", email)
            jwt.claim("name", name)
            jwt.claim("permissions", permissions)
        }
    }

    // --- Data Helpers (Pattern based on your reference) ---
    fun saveTestUser(
        auth0Id: String = "auth0|${UUID.randomUUID()}",
        email: String = "user@example.com",
        displayName: String = "John Doe"
    ): UserEntity {
        val user = UserEntity(
            auth0Id = auth0Id,
            email = email,
            displayName = displayName,
            createdAt = Instant.now(),
            updatedAt = Instant.now()
        )
        return userRepository.save(user)
    }

    fun readFile(path: String): String {
        return this::class.java.classLoader.getResource(path)?.readText()
            ?: throw IllegalArgumentException("File not found: $path")
    }
}
package com.panpal.service.security

import com.panpal.service.PanpalServiceApplication
import com.panpal.service.config.TestSecurityConfig
import com.panpal.service.domain.UserEntity
import com.panpal.service.service.UserService
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.security.core.context.SecurityContext
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.test.context.ActiveProfiles
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@ExtendWith(MockitoExtension::class)
class CurrentUserServiceTest {

    @Mock
    private lateinit var userService: UserService

    private lateinit var currentUserService: CurrentUserService

    @BeforeEach
    fun setUp() {
        currentUserService = CurrentUserService(userService)
    }

    @AfterEach
    fun tearDown() {
        SecurityContextHolder.clearContext()
    }

    // --- Helper to reduce boilerplate in tests ---
    private fun mockSecurityContext(
        sub: String,
        email: String? = null,
        name: String? = null,
        nickname: String? = null
    ) {
        val builder = Jwt.withTokenValue("test-token")
            .header("alg", "RS256")
            .subject(sub)
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(3600))

        email?.let { builder.claim("email", it) }
        name?.let { builder.claim("name", it) }
        nickname?.let { builder.claim("nickname", it) }

        val jwt = builder.build()
        val auth = JwtAuthenticationToken(jwt, emptyList(), "test-client")

        val context = SecurityContextHolder.createEmptyContext()
        context.authentication = auth
        SecurityContextHolder.setContext(context)
    }

    @Test
    fun `getCurrentUser returns user from JWT claims`() {
        val auth0Id = "auth0|test-user"
        val email = "test@example.com"
        val displayName = "Test User"

        // Setup Context
        mockSecurityContext(sub = auth0Id, email = email, name = displayName)

        // Setup Mock Behavior
        val expectedUser = UserEntity(
            id = 1L,
            auth0Id = auth0Id,
            email = email,
            displayName = displayName
        )
        `when`(userService.getOrCreateUser(auth0Id, email, displayName)).thenReturn(expectedUser)

        // Execute
        val result = currentUserService.getCurrentUser()

        // Assert
        assertEquals(expectedUser, result)
    }

    @Test
    fun `getCurrentUser uses nickname when name is not present`() {
        val auth0Id = "auth0|test-user"
        val email = "test@example.com"
        val nickname = "testnickname"

        mockSecurityContext(sub = auth0Id, email = email, nickname = nickname)

        val expectedUser = UserEntity(
            id = 1L,
            auth0Id = auth0Id,
            email = email,
            displayName = nickname
        )
        `when`(userService.getOrCreateUser(auth0Id, email, nickname)).thenReturn(expectedUser)

        val result = currentUserService.getCurrentUser()

        assertEquals(expectedUser, result)
    }

    @Test
    fun `getCurrentUser throws when no authentication present`() {
        SecurityContextHolder.clearContext()

        assertThrows<IllegalStateException> {
            currentUserService.getCurrentUser()
        }
    }

    @Test
    fun `getCurrentAuth0Id returns subject from JWT`() {
        val auth0Id = "auth0|test-user"
        mockSecurityContext(sub = auth0Id)

        val result = currentUserService.getCurrentAuth0Id()

        assertEquals(auth0Id, result)
    }

    @Test
    fun `getCurrentAuth0Id throws when no authentication present`() {
        SecurityContextHolder.clearContext()

        assertThrows<IllegalStateException> {
            currentUserService.getCurrentAuth0Id()
        }
    }

    @Test
    fun `isAuthenticated returns true when JWT authentication is present`() {
        mockSecurityContext(sub = "auth0|user")
        assertTrue(currentUserService.isAuthenticated())
    }

    @Test
    fun `isAuthenticated returns false when no authentication present`() {
        SecurityContextHolder.clearContext()
        assertFalse(currentUserService.isAuthenticated())
    }
}

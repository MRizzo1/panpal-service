package com.panpal.service.service

import com.panpal.service.domain.UserEntity
import com.panpal.service.repository.UserRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.never
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@ExtendWith(MockitoExtension::class)
class UserServiceTest {

    @Mock
    private lateinit var userRepository: UserRepository

    private lateinit var userService: UserService

    @BeforeEach
    fun setUp() {
        userService = UserService(userRepository)
    }

    @Test
    fun `findByAuth0Id returns user when found`() {
        val auth0Id = "auth0|test-user"
        val expectedUser = UserEntity(
            id = 1L,
            auth0Id = auth0Id,
            email = "test@example.com",
            displayName = "Test User"
        )

        `when`(userRepository.findByAuth0Id(auth0Id)).thenReturn(expectedUser)

        val result = userService.findByAuth0Id(auth0Id)

        assertNotNull(result)
        assertEquals(expectedUser, result)
        verify(userRepository).findByAuth0Id(auth0Id)
    }

    @Test
    fun `findByAuth0Id returns null when user not found`() {
        val auth0Id = "auth0|nonexistent"

        `when`(userRepository.findByAuth0Id(auth0Id)).thenReturn(null)

        val result = userService.findByAuth0Id(auth0Id)

        assertNull(result)
        verify(userRepository).findByAuth0Id(auth0Id)
    }

    @Test
    fun `getOrCreateUser returns existing user when found`() {
        val auth0Id = "auth0|existing-user"
        val existingUser = UserEntity(
            id = 1L,
            auth0Id = auth0Id,
            email = "existing@example.com",
            displayName = "Existing User"
        )

        `when`(userRepository.findByAuth0Id(auth0Id)).thenReturn(existingUser)

        val result = userService.getOrCreateUser(auth0Id, "newemail@example.com", "New Name")

        assertEquals(existingUser, result)
        verify(userRepository).findByAuth0Id(auth0Id)
        verify(userRepository, never()).save(any())
    }

    @Test
    fun `getOrCreateUser creates new user when not found`() {
        val auth0Id = "auth0|new-user"
        val email = "new@example.com"
        val displayName = "New User"

        `when`(userRepository.findByAuth0Id(auth0Id)).thenReturn(null)

        val savedUser = UserEntity(
            id = 1L,
            auth0Id = auth0Id,
            email = email,
            displayName = displayName
        )
        `when`(userRepository.save(any<UserEntity>())).thenReturn(savedUser)

        val result = userService.getOrCreateUser(auth0Id, email, displayName)

        assertEquals(savedUser, result)
        verify(userRepository).findByAuth0Id(auth0Id)

        val captor = argumentCaptor<UserEntity>()
        verify(userRepository).save(captor.capture())

        val capturedUser = captor.firstValue
        assertEquals(auth0Id, capturedUser.auth0Id)
        assertEquals(email, capturedUser.email)
        assertEquals(displayName, capturedUser.displayName)
    }

    @Test
    fun `getOrCreateUser creates user with null email and displayName`() {
        val auth0Id = "auth0|minimal-user"

        `when`(userRepository.findByAuth0Id(auth0Id)).thenReturn(null)

        val savedUser = UserEntity(
            id = 1L,
            auth0Id = auth0Id,
            email = null,
            displayName = null
        )
        `when`(userRepository.save(any<UserEntity>())).thenReturn(savedUser)

        val result = userService.getOrCreateUser(auth0Id, null, null)

        assertEquals(savedUser, result)

        val captor = argumentCaptor<UserEntity>()
        verify(userRepository).save(captor.capture())

        val capturedUser = captor.firstValue
        assertEquals(auth0Id, capturedUser.auth0Id)
        assertNull(capturedUser.email)
        assertNull(capturedUser.displayName)
    }

    @Test
    fun `updateUser updates existing user successfully`() {
        val auth0Id = "auth0|update-user"
        val existingUser = UserEntity(
            id = 1L,
            auth0Id = auth0Id,
            email = "old@example.com",
            displayName = "Old Name",
            createdAt = Instant.now().minusSeconds(3600),
            updatedAt = Instant.now().minusSeconds(3600)
        )

        val newEmail = "new@example.com"
        val newDisplayName = "New Name"

        `when`(userRepository.findByAuth0Id(auth0Id)).thenReturn(existingUser)
        `when`(userRepository.save(any<UserEntity>())).thenAnswer { it.arguments[0] }

        val result = userService.updateUser(auth0Id, newEmail, newDisplayName)

        assertEquals(newEmail, result.email)
        assertEquals(newDisplayName, result.displayName)
        assertNotNull(result.updatedAt)

        verify(userRepository).findByAuth0Id(auth0Id)
        verify(userRepository).save(existingUser)
    }

    @Test
    fun `updateUser preserves existing values when new values are null`() {
        val auth0Id = "auth0|preserve-user"
        val existingEmail = "existing@example.com"
        val existingDisplayName = "Existing Name"

        val existingUser = UserEntity(
            id = 1L,
            auth0Id = auth0Id,
            email = existingEmail,
            displayName = existingDisplayName
        )

        `when`(userRepository.findByAuth0Id(auth0Id)).thenReturn(existingUser)
        `when`(userRepository.save(any<UserEntity>())).thenAnswer { it.arguments[0] }

        val result = userService.updateUser(auth0Id, null, null)

        assertEquals(existingEmail, result.email)
        assertEquals(existingDisplayName, result.displayName)

        verify(userRepository).save(existingUser)
    }

    @Test
    fun `updateUser throws exception when user not found`() {
        val auth0Id = "auth0|nonexistent"

        `when`(userRepository.findByAuth0Id(auth0Id)).thenReturn(null)

        val exception = assertThrows<IllegalArgumentException> {
            userService.updateUser(auth0Id, "email@example.com", "Display Name")
        }

        assertEquals("User not found with auth0Id: $auth0Id", exception.message)
        verify(userRepository).findByAuth0Id(auth0Id)
        verify(userRepository, never()).save(any())
    }
}

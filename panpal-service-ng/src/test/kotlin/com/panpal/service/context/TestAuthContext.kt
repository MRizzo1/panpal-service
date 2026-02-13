package com.panpal.service.context

import java.util.UUID

object TestAuthContext {

    data class MockUser(
        val sub: String = "auth0|${UUID.randomUUID()}",
        val email: String = "test-${UUID.randomUUID()}@panpal.com",
        val name: String = "Test User",
        val permissions: List<String> = emptyList()
    )

    private val currentUser = ThreadLocal<MockUser?>()

    fun setMockUser(
        sub: String = "auth0|${UUID.randomUUID()}",
        email: String = "test-${UUID.randomUUID()}@panpal.com",
        name: String = "Test User",
        permissions: List<String> = emptyList()
    ): MockUser {
        val user = MockUser(sub, email, name, permissions)
        currentUser.set(user)
        return user
    }

    fun setMockUser(user: MockUser): MockUser {
        currentUser.set(user)
        return user
    }

    fun getMockUser(): MockUser? = currentUser.get()

    fun isAuthenticated(): Boolean = currentUser.get() != null

    fun clearMockUser() {
        currentUser.remove()
    }
}
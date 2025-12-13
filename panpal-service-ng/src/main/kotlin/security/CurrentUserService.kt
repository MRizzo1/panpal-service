package com.panpal.service.security

import com.panpal.service.domain.UserEntity
import com.panpal.service.service.UserService
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.stereotype.Service

@Service
class CurrentUserService(
    private val userService: UserService
) {

    /**
     * Gets the current authenticated user, creating them if they don't exist.
     * Extracts user info from the JWT token claims.
     */
    fun getCurrentUser(): UserEntity {
        val authentication = SecurityContextHolder.getContext().authentication
            as? JwtAuthenticationToken
            ?: throw IllegalStateException("No JWT authentication found")

        val jwt = authentication.token
        val auth0Id = jwt.subject
        val email = jwt.getClaimAsString("email")
        val displayName = jwt.getClaimAsString("name") ?: jwt.getClaimAsString("nickname")

        return userService.getOrCreateUser(auth0Id, email, displayName)
    }

    /**
     * Gets the Auth0 ID (subject) from the current JWT token.
     */
    fun getCurrentAuth0Id(): String {
        val authentication = SecurityContextHolder.getContext().authentication
            as? JwtAuthenticationToken
            ?: throw IllegalStateException("No JWT authentication found")

        return authentication.token.subject
    }

    /**
     * Checks if there is a currently authenticated user.
     */
    fun isAuthenticated(): Boolean {
        val authentication = SecurityContextHolder.getContext().authentication
        return authentication is JwtAuthenticationToken && authentication.isAuthenticated
    }
}

package com.panpal.service.service

import com.panpal.service.domain.UserEntity
import com.panpal.service.mapping.toDto
import com.panpal.service.repository.UserRepository
import dto.request.auth.UpdateUserRequest
import dto.response.auth.UserResponse
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class UserService(
    private val userRepository: UserRepository
) {
    private fun getCurrentAuth0Id(): String {
        val authentication = SecurityContextHolder.getContext().authentication
            as? JwtAuthenticationToken
            ?: throw IllegalStateException("No JWT authentication found")

        return authentication.token.subject
    }

    private fun isAuthenticated(): Boolean {
        val authentication = SecurityContextHolder.getContext().authentication
        return authentication is JwtAuthenticationToken && authentication.isAuthenticated
    }

    @Transactional
    fun getOrCreateUser(auth0Id: String, email: String?, displayName: String?): UserEntity {
        return userRepository.findByAuth0Id(auth0Id)
            ?: userRepository.save(
                UserEntity(
                    auth0Id = auth0Id,
                    email = email,
                    displayName = displayName
                )
            )
    }

    fun getCurrentUser(): UserResponse {
        val authentication = SecurityContextHolder.getContext().authentication
            as? JwtAuthenticationToken
            ?: throw IllegalStateException("No JWT authentication found")

        val jwt = authentication.token
        val auth0Id = jwt.subject
        val email = jwt.getClaimAsString("email")
        val displayName = jwt.getClaimAsString("name") ?: jwt.getClaimAsString("nickname")

        val entity = getOrCreateUser(auth0Id, email, displayName)
        return entity.toDto()
    }

    @Transactional
    fun updateUser(request: UpdateUserRequest): UserResponse {
        val auth0Id = getCurrentAuth0Id()
        val user = userRepository.findByAuth0Id(auth0Id)
            ?: throw IllegalArgumentException("User not found with auth0Id: $auth0Id")

        println("DEBUG: request.email is ${request.email}")
        request.email?.let { user.email = it }
        request.displayName?.let { user.displayName = it }
        
        val entity = userRepository.save(user)
        return entity.toDto()
    }
}

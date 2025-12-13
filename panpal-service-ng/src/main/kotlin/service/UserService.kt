package com.panpal.service.service

import com.panpal.service.domain.UserEntity
import com.panpal.service.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class UserService(
    private val userRepository: UserRepository
) {

    fun findByAuth0Id(auth0Id: String): UserEntity? {
        return userRepository.findByAuth0Id(auth0Id)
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

    @Transactional
    fun updateUser(auth0Id: String, email: String?, displayName: String?): UserEntity {
        val user = userRepository.findByAuth0Id(auth0Id)
            ?: throw IllegalArgumentException("User not found with auth0Id: $auth0Id")
        
        user.email = email ?: user.email
        user.displayName = displayName ?: user.displayName
        user.updatedAt = Instant.now()
        
        return userRepository.save(user)
    }
}

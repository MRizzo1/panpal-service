package com.panpal.service.repository

import com.panpal.service.domain.UserEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface UserRepository : JpaRepository<UserEntity, UUID> {
    fun findByAuth0Id(auth0Id: String): UserEntity?
}

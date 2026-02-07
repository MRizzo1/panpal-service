package com.panpal.service.mapping

import com.panpal.service.domain.UserEntity
import dto.response.auth.UserResponse

fun UserEntity.toDto() = UserResponse(
    id = id!!,
    auth0Id = auth0Id,
    email = email,
    displayName = displayName,
    createdAt = createdAt,
    updatedAt = updatedAt
)
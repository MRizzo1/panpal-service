package com.panpal.service.rest

import com.panpal.service.security.CurrentUserService
import com.panpal.service.service.UserService
import dto.request.auth.UpdateUserRequest
import dto.response.auth.UserResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/auth")
@SecurityRequirement(name = "bearerAuth")
class AuthController(
    private val currentUserService: CurrentUserService,
    private val userService: UserService
) {

    @Operation(
        summary = "Get current user",
        description = "Returns the currently authenticated user's information. Creates the user if they don't exist."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Successfully retrieved user information"),
            ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token"),
            ApiResponse(responseCode = "500", description = "Internal Server Error")
        ]
    )
    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    fun getCurrentUser(): UserResponse {
        val user = currentUserService.getCurrentUser()
        return UserResponse(
            id = user.id!!,
            auth0Id = user.auth0Id,
            email = user.email,
            displayName = user.displayName,
            createdAt = user.createdAt,
            updatedAt = user.updatedAt
        )
    }

    @Operation(
        summary = "Update current user",
        description = "Updates the currently authenticated user's information (email and/or display name)"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Successfully updated user information"),
            ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token"),
            ApiResponse(responseCode = "500", description = "Internal Server Error")
        ]
    )
    @PutMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    fun updateCurrentUser(@Valid @RequestBody request: UpdateUserRequest): UserResponse {
        val auth0Id = currentUserService.getCurrentAuth0Id()
        val user = userService.updateUser(auth0Id, request.email, request.displayName)
        return UserResponse(
            id = user.id!!,
            auth0Id = user.auth0Id,
            email = user.email,
            displayName = user.displayName,
            createdAt = user.createdAt,
            updatedAt = user.updatedAt
        )
    }
}

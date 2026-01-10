package com.panpal.service.rest

import com.panpal.service.security.CurrentUserService
import dto.response.auth.UserResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/auth")
@SecurityRequirement(name = "bearerAuth")
class AuthController(
    private val currentUserService: CurrentUserService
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
}

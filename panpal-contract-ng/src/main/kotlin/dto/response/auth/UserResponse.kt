package dto.response.auth

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

@Schema(description = "Current authenticated user response")
data class UserResponse(
    @Schema(description = "User ID")
    val id: UUID,

    @Schema(description = "Auth0 user ID", example = "auth0|123456789")
    val auth0Id: String,

    @Schema(description = "User email", example = "user@example.com")
    val email: String?,

    @Schema(description = "User display name", example = "John Doe")
    val displayName: String?,

    @Schema(description = "Account creation timestamp")
    val createdAt: Instant,

    @Schema(description = "Last update timestamp")
    val updatedAt: Instant
)

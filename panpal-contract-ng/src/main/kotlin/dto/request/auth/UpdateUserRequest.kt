package dto.request.auth

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Request to update user information")
data class UpdateUserRequest(
    @Schema(description = "User email", example = "user@example.com")
    val email: String? = null,

    @Schema(description = "User display name", example = "John Doe")
    val displayName: String? = null,
)

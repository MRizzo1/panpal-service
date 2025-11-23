package dto.response.health

import java.time.Instant

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Health Check DTO response")
data class HealthResponse(
    @Schema(description = "Status of the service", example = "UP")
    val status: String,

    @Schema(description = "Name of the service", example = "Panpal Service")
    val service: String,

    @Schema(description = "Timestamp of the health check", example = "2024-06-01T12:00:00Z")
    val timestamp: Instant = Instant.now()
)

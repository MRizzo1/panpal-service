package com.panpal.service.service

import dto.response.health.HealthResponse
import org.springframework.stereotype.Service

@Service
class HealthCheckService {

    fun checkHealth(): HealthResponse {
        return HealthResponse(
            status = "UP",
            service = "Panpal Service"
        )
    }
}

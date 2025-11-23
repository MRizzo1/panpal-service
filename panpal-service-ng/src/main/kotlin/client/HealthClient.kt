package com.panpal.service.client

import dto.response.health.HealthResponse
import kotlinx.coroutines.runBlocking
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

class HealthClient (
    private val baseUrl: String,
    private val webClient: WebClient
) {

    companion object {
        private const val RESOURCE_PATH = "/health"
    }

    private val url
        get() = baseUrl + RESOURCE_PATH

    fun getHealthCheck(): HealthResponse =
        runBlocking {
            webClient.get()
                .retrieve()
                .awaitBody()
        }
}
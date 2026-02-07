package com.panpal.service.client

import dto.request.auth.UpdateUserRequest
import dto.response.auth.UserResponse
import kotlinx.coroutines.runBlocking
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

class AuthClient (
    private val baseUrl: String,
    private val webClient: WebClient
) {

    companion object {
        private const val RESOURCE_PATH = "/auth"
    }

    private val url
        get() = baseUrl + RESOURCE_PATH

    fun getCurrentUser(): UserResponse =
        runBlocking {
            webClient.get()
                .uri("$url/me")
                .retrieve()
                .awaitBody()
        }

    fun updateCurrentUser(request: UpdateUserRequest): UserResponse =
        runBlocking {
            webClient.put()
                .uri("$url/me")
                .bodyValue(request)
                .retrieve()
                .awaitBody()
        }
}
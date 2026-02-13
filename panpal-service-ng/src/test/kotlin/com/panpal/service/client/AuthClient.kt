package com.panpal.service.client

import com.panpal.service.BaseTestClient
import dto.request.auth.UpdateUserRequest
import org.springframework.stereotype.Component
import org.springframework.test.web.reactive.server.WebTestClient

@Component
class AuthClient : BaseTestClient() {
    companion object {
        private const val RESOURCE_PATH = "/auth"
    }

    fun getCurrentUser(): WebTestClient.ResponseSpec {
        return client.get()
            .uri("$RESOURCE_PATH/me")
            .exchange()
    }

    fun getCurrentUserUnauthenticated(): WebTestClient.ResponseSpec {
        return unauthClient.get()
            .uri("$RESOURCE_PATH/me")
            .exchange()
    }

    fun updateCurrentUser(request: UpdateUserRequest): WebTestClient.ResponseSpec {
        return client.put()
            .uri("$RESOURCE_PATH/me")
            .bodyValue(request)
            .exchange()
    }
}
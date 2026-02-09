package com.panpal.service.config

import com.panpal.service.client.AuthClient
import com.panpal.service.client.HealthClient
import com.panpal.service.client.MediaClient
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.web.reactive.function.client.WebClient

@Configuration
@ConditionalOnProperty(name = ["clients.ms-document-processor.url"])
class ClientsConfig {

    @ConditionalOnProperty(name = ["spring.security.oauth2.resourceserver.jwt.jwk-set-uri", "clients.panpal-service.url"])
    @Primary
    @Bean
    fun heathClient(
        @Value("\${clients.panpal-service.url}") baseUrl: String,
        @Qualifier("webClientTokenRelay") webClient: WebClient
    ): HealthClient {
        return HealthClient(baseUrl, webClient)
    }

    @ConditionalOnProperty(name = ["spring.security.oauth2.resourceserver.jwt.jwk-set-uri", "clients.panpal-service.url"])
    @Primary
    @Bean
    fun authClient(
        @Value("\${clients.panpal-service.url}") baseUrl: String,
        @Qualifier("webClientTokenRelay") webClient: WebClient
    ): AuthClient {
        return AuthClient(baseUrl, webClient)
    }

    @ConditionalOnProperty(name = ["spring.security.oauth2.resourceserver.jwt.jwk-set-uri", "clients.panpal-service.url"])
    @Primary
    @Bean
    fun mediaClient(
        @Value("\${clients.panpal-service.url}") baseUrl: String,
        @Qualifier("webClientTokenRelay") webClient: WebClient
    ): MediaClient {
        return MediaClient(baseUrl, webClient)
    }
}
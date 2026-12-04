package com.panpal.service.config

import com.panpal.service.service.kafka.FailingDeadLetterRecoverer
import org.apache.kafka.clients.admin.NewTopic
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.config.TopicBuilder
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries
import org.springframework.web.reactive.function.client.WebClientResponseException
import tools.jackson.core.JacksonException

/**
 * Kafka topics and error handling for the AI analysis pipeline (hub decision 0001).
 *
 * The producer and consumer factories, KafkaTemplate and listener container factory
 * come from Spring Boot auto-configuration (`spring.kafka.*`). Boot applies the
 * error-handler bean below to the auto-configured listener factory.
 */
@Configuration
class KafkaConfig {

    companion object {
        const val ANALYSIS_REQUESTED_TOPIC = "media.analysis.requested"
        const val ANALYSIS_REQUESTED_DLT = "$ANALYSIS_REQUESTED_TOPIC.DLT"
    }

    @Bean
    fun analysisRequestedTopic(): NewTopic =
        TopicBuilder.name(ANALYSIS_REQUESTED_TOPIC)
            .partitions(3)
            .replicas(1)
            .build()

    @Bean
    fun analysisRequestedDltTopic(): NewTopic =
        TopicBuilder.name(ANALYSIS_REQUESTED_DLT)
            .partitions(1)
            .replicas(1)
            .build()

    /**
     * Blocking retries with exponential backoff for transient failures (Gemini 429/5xx,
     * timeouts). When retries run out, or the error can't succeed on retry, the
     * recoverer marks the media FAILED and dead-letters the record.
     */
    @Bean
    fun analysisErrorHandler(
        recoverer: FailingDeadLetterRecoverer,
        @Value("\${analysis.retry.max-retries:3}") maxRetries: Int,
        @Value("\${analysis.retry.initial-interval-ms:2000}") initialIntervalMs: Long,
        @Value("\${analysis.retry.multiplier:2.0}") multiplier: Double,
        @Value("\${analysis.retry.max-interval-ms:30000}") maxIntervalMs: Long
    ): DefaultErrorHandler {
        val backOff = ExponentialBackOffWithMaxRetries(maxRetries).apply {
            initialInterval = initialIntervalMs
            this.multiplier = multiplier
            maxInterval = maxIntervalMs
        }
        return DefaultErrorHandler(recoverer, backOff).apply {
            addNotRetryableExceptions(
                JacksonException::class.java,                       // unreadable event payload
                IllegalArgumentException::class.java,               // bad input
                WebClientResponseException.BadRequest::class.java,   // Gemini rejected the request
                WebClientResponseException.Unauthorized::class.java, // bad API key
                WebClientResponseException.Forbidden::class.java,
                WebClientResponseException.NotFound::class.java      // wrong model name
            )
        }
    }
}

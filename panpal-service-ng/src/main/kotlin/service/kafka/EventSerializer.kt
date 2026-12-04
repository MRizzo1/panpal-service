package com.panpal.service.service.kafka

import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

/**
 * JSON for Kafka payloads. Kafka itself uses StringSerializer; the app's
 * Jackson 3 ObjectMapper does the conversion so event JSON matches the REST API.
 */
@Component
class EventSerializer(private val objectMapper: ObjectMapper) {

    fun serialize(event: Any): String = objectMapper.writeValueAsString(event)

    fun <T> deserialize(json: String, type: Class<T>): T = objectMapper.readValue(json, type)
}

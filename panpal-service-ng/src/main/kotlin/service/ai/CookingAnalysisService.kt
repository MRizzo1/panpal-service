package com.panpal.service.service.ai

import tools.jackson.databind.ObjectMapper
import dto.response.ai.AIResponse
import dto.response.ai.CookingAnalysisResponse
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono

@Service
@ConditionalOnProperty(name = ["gemini.enabled"], havingValue = "true", matchIfMissing = false)
class CookingAnalysisService(
    private val geminiWebClient: WebClient,
    private val objectMapper: ObjectMapper,
    @Value("\${gemini.api-key}") private val apiKey: String
) {

    companion object {
        private val logger = LoggerFactory.getLogger(CookingAnalysisService::class.java)

        private const val COOKING_ANALYSIS_PROMPT = """
You are a professional culinary instructor providing assistive cooking feedback. Analyze this cooking image/video.

Write each category as plain prose in its own JSON field. Do not put numbered headings or markdown like "1. **Technique**" in overview or in any other field. If a category does not apply, use an empty string. Safety notes are suggestions, not medical or food-safety authority.

Respond ONLY with a valid JSON object in this exact format (no markdown, no extra text):
{
    "dishTitle": "Brief title describing what's being cooked",
    "score": <number from 1-10 where 10 is perfect>,
    "isDangerous": <true if there are safety concerns, false otherwise>,
    "overview": "Short 2-3 sentence summary. No numbered headings.",
    "technique": "What went wrong or right with method, heat, timing, knife skills.",
    "safety": "Hazards in assistive language. No medical certainty.",
    "quality": "Doneness, texture, flavor, presentation.",
    "nextSteps": "Concrete changes for next time."
}
"""
    }

    fun analyzeImage(imageUrl: String): Mono<CookingAnalysisResponse> {
        logger.info("Starting cooking analysis for image: $imageUrl")

        val requestBody = buildGeminiRequest(imageUrl)

        return geminiWebClient
            .post()
            .uri { uriBuilder ->
                uriBuilder.queryParam("key", apiKey).build()
            }
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(AIResponse::class.java)
            .map { response -> parseGeminiResponse(response) }
            .doOnSuccess { result ->
                logger.info("Analysis completed: dishTitle=${result.dishTitle}, score=${result.score}, isDangerous=${result.isDangerous}")
            }
            .doOnError { error ->
                logger.error("Analysis failed: ${error.message}", error)
            }
    }

    private fun buildGeminiRequest(imageUrl: String): Map<String, Any> {
        return mapOf(
            "contents" to listOf(
                mapOf(
                    "parts" to listOf(
                        mapOf("text" to COOKING_ANALYSIS_PROMPT),
                        mapOf(
                            "file_data" to mapOf(
                                "mime_type" to guessMimeType(imageUrl),
                                "file_uri" to imageUrl
                            )
                        )
                    )
                )
            ),
            "generationConfig" to mapOf(
                "temperature" to 0.4,
                "topK" to 32,
                "topP" to 1,
                "maxOutputTokens" to 4096,
                "responseMimeType" to "application/json"
            )
        )
    }

    private fun guessMimeType(url: String): String {
        return when {
            url.endsWith(".png", ignoreCase = true) -> "image/png"
            url.endsWith(".gif", ignoreCase = true) -> "image/gif"
            url.endsWith(".webp", ignoreCase = true) -> "image/webp"
            url.endsWith(".mp4", ignoreCase = true) -> "video/mp4"
            url.endsWith(".mov", ignoreCase = true) -> "video/quicktime"
            url.endsWith(".avi", ignoreCase = true) -> "video/x-msvideo"
            else -> "image/jpeg"
        }
    }

    private fun parseGeminiResponse(response: AIResponse): CookingAnalysisResponse {
        val textContent = response.candidates
            ?.firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull()
            ?.text
            ?: throw IllegalStateException("No text content in Gemini response")

        val cleanedJson = textContent
            .replace("```json", "")
            .replace("```", "")
            .trim()

        return try {
            objectMapper.readValue(cleanedJson, CookingAnalysisResponse::class.java)
        } catch (e: Exception) {
            logger.warn("Failed to parse Gemini response as JSON, creating fallback result: ${e.message}")
            CookingAnalysisResponse(
                dishTitle = "Unknown Dish",
                score = 5,
                isDangerous = false,
                overview = textContent,
                technique = "",
                safety = "",
                quality = "",
                nextSteps = ""
            )
        }
    }
}

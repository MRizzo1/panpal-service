package com.panpal.service.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import com.panpal.service.service.ai.CookingAnalysisService
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@DisplayName("CookingAnalysisService")
class CookingAnalysisServiceTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var cookingAnalysisService: CookingAnalysisService
    private val objectMapper = ObjectMapper().registerKotlinModule()

    @BeforeEach
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val webClient = WebClient.builder()
            .baseUrl(mockWebServer.url("/").toString())
            .build()

        cookingAnalysisService = CookingAnalysisService(
            geminiWebClient = webClient,
            objectMapper = objectMapper,
            apiKey = "test-api-key"
        )
    }

    @AfterEach
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @DisplayName("analyzeImage")
    @Nested
    inner class AnalyzeImage {

        @Test
        fun `successfully parses valid Gemini response`() {
            val geminiResponse = """
                {
                    "candidates": [{
                        "content": {
                            "parts": [{
                                "text": "{\"dishTitle\":\"Sautéed Vegetables\",\"score\":8,\"isDangerous\":false,\"feedback\":\"Great technique! The vegetables are evenly cut and the heat looks well controlled.\"}"
                            }]
                        }
                    }]
                }
            """.trimIndent()

            mockWebServer.enqueue(
                MockResponse()
                    .setBody(geminiResponse)
                    .addHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            )

            val result = cookingAnalysisService.analyzeImage("https://example.com/cooking.jpg").block()!!

            assertEquals("Sautéed Vegetables", result.dishTitle)
            assertEquals(8, result.score)
            assertFalse(result.isDangerous)
            assertTrue(result.feedback.contains("Great technique"))
        }

        @Test
        fun `handles response with markdown code blocks`() {
            val geminiResponse = """
                {
                    "candidates": [{
                        "content": {
                            "parts": [{
                                "text": "```json\n{\"dishTitle\":\"Grilled Steak\",\"score\":7,\"isDangerous\":false,\"feedback\":\"Good sear on the steak.\"}\n```"
                            }]
                        }
                    }]
                }
            """.trimIndent()

            mockWebServer.enqueue(
                MockResponse()
                    .setBody(geminiResponse)
                    .addHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            )

            val result = cookingAnalysisService.analyzeImage("https://example.com/steak.jpg").block()!!

            assertEquals("Grilled Steak", result.dishTitle)
            assertEquals(7, result.score)
        }

        @Test
        fun `detects dangerous cooking practices`() {
            val geminiResponse = """
                {
                    "candidates": [{
                        "content": {
                            "parts": [{
                                "text": "{\"dishTitle\":\"Knife Work\",\"score\":3,\"isDangerous\":true,\"feedback\":\"WARNING: Your fingers are too close to the blade. Use the claw grip to protect your fingertips.\"}"
                            }]
                        }
                    }]
                }
            """.trimIndent()

            mockWebServer.enqueue(
                MockResponse()
                    .setBody(geminiResponse)
                    .addHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            )

            val result = cookingAnalysisService.analyzeImage("https://example.com/cutting.jpg").block()!!

            assertTrue(result.isDangerous)
            assertEquals(3, result.score)
            assertTrue(result.feedback.contains("WARNING"))
        }

        @Test
        fun `creates fallback result when JSON parsing fails`() {
            val geminiResponse = """
                {
                    "candidates": [{
                        "content": {
                            "parts": [{
                                "text": "I can see you're cooking something delicious! The technique looks good overall."
                            }]
                        }
                    }]
                }
            """.trimIndent()

            mockWebServer.enqueue(
                MockResponse()
                    .setBody(geminiResponse)
                    .addHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            )

            val result = cookingAnalysisService.analyzeImage("https://example.com/food.jpg").block()!!

            assertEquals("Unknown Dish", result.dishTitle)
            assertEquals(5, result.score)
            assertFalse(result.isDangerous)
            assertTrue(result.feedback.contains("cooking something delicious"))
        }
    }
}
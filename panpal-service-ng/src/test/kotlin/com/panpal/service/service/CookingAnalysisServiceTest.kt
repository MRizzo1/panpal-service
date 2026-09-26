package com.panpal.service.service

import tools.jackson.databind.json.JsonMapper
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
    private val objectMapper = JsonMapper.builder().build()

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
                                "text": "{\"dishTitle\":\"Sautéed Vegetables\",\"score\":8,\"isDangerous\":false,\"overview\":\"Vegetables look evenly cooked.\",\"technique\":\"Great technique! The vegetables are evenly cut and the heat looks well controlled.\",\"safety\":\"No safety concerns observed.\",\"quality\":\"Color is even.\",\"nextSteps\":\"Keep the pan from crowding.\"}"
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
            assertTrue(result.overview.contains("evenly cooked"))
            assertTrue(result.technique.contains("Great technique"))
            assertEquals("No safety concerns observed.", result.safety)
            assertEquals("Color is even.", result.quality)
            assertEquals("Keep the pan from crowding.", result.nextSteps)
        }

        @Test
        fun `handles response with markdown code blocks`() {
            val geminiResponse = """
                {
                    "candidates": [{
                        "content": {
                            "parts": [{
                                "text": "```json\n{\"dishTitle\":\"Grilled Steak\",\"score\":7,\"isDangerous\":false,\"overview\":\"Good sear on the steak.\",\"technique\":\"Even heat.\",\"safety\":\"\",\"quality\":\"Nice crust.\",\"nextSteps\":\"Rest before slicing.\"}\n```"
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
            assertEquals("Good sear on the steak.", result.overview)
            assertEquals("", result.safety)
        }

        @Test
        fun `detects dangerous cooking practices`() {
            val geminiResponse = """
                {
                    "candidates": [{
                        "content": {
                            "parts": [{
                                "text": "{\"dishTitle\":\"Knife Work\",\"score\":3,\"isDangerous\":true,\"overview\":\"Fingers are too close to the blade.\",\"technique\":\"Use the claw grip.\",\"safety\":\"WARNING: Your fingers are too close to the blade. Use the claw grip to protect your fingertips.\",\"quality\":\"Cuts are uneven.\",\"nextSteps\":\"Curl fingertips under when slicing.\"}"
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
            assertTrue(result.safety.contains("WARNING"))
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
            assertTrue(result.overview.contains("cooking something delicious"))
            assertEquals("", result.technique)
            assertEquals("", result.safety)
            assertEquals("", result.quality)
            assertEquals("", result.nextSteps)
        }
    }
}

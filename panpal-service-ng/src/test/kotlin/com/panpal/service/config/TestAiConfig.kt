package com.panpal.service.config

import com.panpal.service.service.ai.CookingAnalysisService
import dto.response.ai.CookingAnalysisResponse
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.mockito.kotlin.any
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import reactor.core.publisher.Mono

@TestConfiguration
class TestAiConfig {

    @Bean
    @Primary
    fun mockCookingAnalysisService(): CookingAnalysisService {
        val mockService = mock(CookingAnalysisService::class.java)

        `when`(mockService.analyzeImage(any())).thenReturn(
            Mono.just(
                CookingAnalysisResponse(
                    dishTitle = "Test Dish",
                    score = 8,
                    isDangerous = false,
                    overview = "Test feedback from AI",
                    technique = "Even heat and timing.",
                    safety = "No safety concerns observed.",
                    quality = "Color and texture look good.",
                    nextSteps = "Keep monitoring doneness."
                )
            )
        )

        return mockService
    }
}

package com.panpal.service

import com.panpal.service.context.TestAuthContext
import jakarta.annotation.PostConstruct
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.client.MockMvcWebTestClient
import org.springframework.test.web.servlet.request.RequestPostProcessor
import org.springframework.test.web.servlet.setup.ConfigurableMockMvcBuilder
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.test.web.servlet.setup.MockMvcConfigurer
import org.springframework.web.context.WebApplicationContext

abstract class BaseTestClient {

    @Autowired
    private lateinit var context: WebApplicationContext

    private lateinit var baseClient: WebTestClient
    private lateinit var authedClient: WebTestClient

    @PostConstruct
    fun init() {
        // Unauthenticated client
        val unauthMockMvc: MockMvc = MockMvcBuilders
            .webAppContextSetup(context)
            .apply<DefaultMockMvcBuilder>(SecurityMockMvcConfigurers.springSecurity())
            .build()
        baseClient = MockMvcWebTestClient.bindTo(unauthMockMvc).build()
        
        // Authenticated client with dynamic auth from TestAuthContext
        val authMockMvc: MockMvc = MockMvcBuilders
            .webAppContextSetup(context)
            .apply<DefaultMockMvcBuilder>(SecurityMockMvcConfigurers.springSecurity())
            .apply<DefaultMockMvcBuilder>(TestAuthContextConfigurer())
            .build()
        authedClient = MockMvcWebTestClient.bindTo(authMockMvc).build()
    }

    protected val client: WebTestClient
        get() = if (TestAuthContext.isAuthenticated()) authedClient else baseClient

    protected val unauthClient: WebTestClient
        get() = baseClient

    private class TestAuthContextConfigurer : MockMvcConfigurer {
        override fun beforeMockMvcCreated(
            builder: ConfigurableMockMvcBuilder<*>,
            context: WebApplicationContext
        ): RequestPostProcessor {
            return RequestPostProcessor { request ->
                val mockUser = TestAuthContext.getMockUser()
                if (mockUser != null) {
                    val jwtProcessor = jwt().jwt { jwtBuilder ->
                        jwtBuilder.subject(mockUser.sub)
                        jwtBuilder.claim("email", mockUser.email)
                        jwtBuilder.claim("name", mockUser.name)
                        jwtBuilder.claim("permissions", mockUser.permissions)
                    }
                    jwtProcessor.postProcessRequest(request)
                } else {
                    request
                }
            }
        }
    }

    protected inline fun <reified T : Any> verify(
        response: WebTestClient.ResponseSpec,
        expectedStatus: HttpStatus
    ): T? {
        val result = response.expectStatus().isEqualTo(expectedStatus)

        if (expectedStatus.isError) return null

        return result
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody(object : ParameterizedTypeReference<T>() {})
            .returnResult()
            .responseBody
    }

    companion object {
        inline fun <reified T : Any> testRestRequestAndObtainBodyByStatus(
            result: WebTestClient.ResponseSpec,
            expectedStatus: HttpStatus = HttpStatus.OK
        ): T? {
            return result
                .expectStatus().isEqualTo(expectedStatus)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(object : ParameterizedTypeReference<T>() {})
                .returnResult()
                .responseBody
        }
    }
}
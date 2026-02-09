package com.panpal.service

import jakarta.annotation.PostConstruct
import jakarta.servlet.Filter
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.servlet.client.MockMvcWebTestClient
import org.springframework.web.context.WebApplicationContext

open class BaseTestClient {
    @Autowired
    private lateinit var context: WebApplicationContext

    lateinit var client: WebTestClient

    protected lateinit var rawClient: WebTestClient

    @Autowired
    @Qualifier("springSecurityFilterChain")
    lateinit var springSecurityFilterChain: Filter

    @PostConstruct
    fun setClient() {
        client = MockMvcWebTestClient
            .bindToApplicationContext(context)
            .apply(SecurityMockMvcConfigurers.springSecurity())
            .build()
    }

    companion object {

        inline fun <reified T: Any> testRestRequestAndObtainBodyByStatus(
            result: WebTestClient.ResponseSpec,
            expectedStatus: HttpStatus? = null,
            contentType: String = MediaType.APPLICATION_JSON.toString()
        ): T? {
            val resultType = object : ParameterizedTypeReference<T>() {}

            return result
                .expectStatus().isEqualTo(expectedStatus ?: HttpStatus.OK)
                .expectHeader().contentType(contentType)
                .expectBody(resultType)
                .returnResult()
                .responseBody
        }
    }
}

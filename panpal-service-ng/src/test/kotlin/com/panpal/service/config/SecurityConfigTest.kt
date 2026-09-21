package com.panpal.service.config

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.cache.support.NoOpCache
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@DisplayName("SecurityConfig")
class SecurityConfigTest {

    @DisplayName("jwksCache")
    @Nested
    inner class JwksCache {

        @Test
        fun `uses a real cache instead of NoOpCache`() {
            val cache = SecurityConfig.jwksCache()

            assertFalse(cache is NoOpCache)
            assertEquals(SecurityConfig.JWKS_CACHE_NAME, cache.name)
        }
    }

    @DisplayName("jwksRestOperations")
    @Nested
    inner class JwksRestOperations {

        private lateinit var mockWebServer: MockWebServer

        @BeforeEach
        fun setUp() {
            mockWebServer = MockWebServer()
            mockWebServer.start()
        }

        @AfterEach
        fun tearDown() {
            mockWebServer.shutdown()
        }

        @Test
        fun `JWKS GET succeeds when the response takes longer than Nimbus 500ms default`() {
            mockWebServer.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody("""{"keys":[]}""")
                    .setBodyDelay(800, TimeUnit.MILLISECONDS)
            )

            val response = SecurityConfig.jwksRestOperations().exchange(
                mockWebServer.url("/.well-known/jwks.json").toUri(),
                HttpMethod.GET,
                null,
                String::class.java
            )

            assertEquals(HttpStatus.OK, response.statusCode)
            assertTrue(response.body!!.contains("keys"))
        }
    }
}

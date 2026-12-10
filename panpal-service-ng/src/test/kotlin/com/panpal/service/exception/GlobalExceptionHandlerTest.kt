package com.panpal.service.exception

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.web.multipart.MaxUploadSizeExceededException
import kotlin.test.assertEquals

// The size limit is enforced by the servlet multipart resolver, which MockMvc does not run,
// so the mapping is checked directly here.
@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    private val handler = GlobalExceptionHandler()

    @Test
    fun `Oversized upload maps to 413 with a safe message`() {
        val response = handler.handleMaxUploadSizeExceeded(MaxUploadSizeExceededException(10L * 1024 * 1024))

        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, response.statusCode)
        assertEquals("File exceeds the 10 MB limit", response.body?.message)
    }
}

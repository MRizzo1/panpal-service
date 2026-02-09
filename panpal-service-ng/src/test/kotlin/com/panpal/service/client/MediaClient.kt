package com.panpal.service.client

import com.panpal.service.BaseTestClient
import com.panpal.service.utils.Constants
import org.springframework.http.MediaType
import org.springframework.http.client.MultipartBodyBuilder
import org.springframework.stereotype.Component
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.reactive.function.BodyInserters

@Component
class MediaClient : BaseTestClient()  {
    companion object {
        private const val RESOURCE_PATH = Constants.V1 + "/media"
    }

    fun getMedia(): WebTestClient.ResponseSpec {
        return client.get()
            .uri(RESOURCE_PATH)
            .exchange()
    }

    fun uploadMedia(file: MultipartFile): WebTestClient.ResponseSpec {
        val builder = MultipartBodyBuilder()
        builder.part("file", file.resource)
        return client.put()
            .uri("$RESOURCE_PATH/upload")
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(BodyInserters.fromMultipartData(builder.build()))
            .exchange()
    }
}
package com.panpal.service.client

import com.panpal.service.BaseTestClient
import org.springframework.http.MediaType
import org.springframework.http.client.MultipartBodyBuilder
import org.springframework.stereotype.Component
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.reactive.function.BodyInserters
import java.util.UUID

@Component
class MediaClient : BaseTestClient() {
    companion object {
        private const val RESOURCE_PATH = "/media"
    }

    fun getMedia(id: UUID): WebTestClient.ResponseSpec {
        return client.get()
            .uri("$RESOURCE_PATH/$id")
            .exchange()
    }

    fun getMediaUnauthenticated(id: UUID): WebTestClient.ResponseSpec {
        return unauthClient.get()
            .uri("$RESOURCE_PATH/$id")
            .exchange()
    }

    fun uploadMedia(file: MultipartFile): WebTestClient.ResponseSpec {
        val builder = MultipartBodyBuilder()
        builder.part("file", file.resource)
        return client.post()
            .uri("$RESOURCE_PATH/upload")
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(BodyInserters.fromMultipartData(builder.build()))
            .exchange()
    }

    fun uploadMediaUnauthenticated(file: MultipartFile): WebTestClient.ResponseSpec {
        val builder = MultipartBodyBuilder()
        builder.part("file", file.resource)
        return unauthClient.post()
            .uri("$RESOURCE_PATH/upload")
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(BodyInserters.fromMultipartData(builder.build()))
            .exchange()
    }

    fun deleteMedia(id: UUID): WebTestClient.ResponseSpec {
        return client.delete()
            .uri("$RESOURCE_PATH/$id")
            .exchange()
    }

    fun deleteMediaUnauthenticated(id: UUID): WebTestClient.ResponseSpec {
        return unauthClient.delete()
            .uri("$RESOURCE_PATH/$id")
            .exchange()
    }

    fun reAnalyzeMedia(id: UUID): WebTestClient.ResponseSpec {
        return client.post()
            .uri("$RESOURCE_PATH/${id}/analyze")
            .exchange()
    }

    fun reAnalyzeMediaUnauthenticated(id: UUID): WebTestClient.ResponseSpec {
        return unauthClient.post()
            .uri("$RESOURCE_PATH/${id}/analyze")
            .exchange()
    }
}
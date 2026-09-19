package com.panpal.service.client

import dto.response.media.MediaResponse
import kotlinx.coroutines.runBlocking
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.client.MultipartBodyBuilder
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import java.util.UUID

class MediaClient (
    private val baseUrl: String,
    private val webClient: WebClient
) {

    companion object {
        private const val RESOURCE_PATH = "/media"
    }

    private val url
        get() = baseUrl + RESOURCE_PATH

    fun getMedia(): MediaResponse =
        runBlocking {
            webClient.get()
                .uri(url)
                .retrieve()
                .awaitBody()
        }

    fun getMedias(): MediaResponse =
        runBlocking {
            webClient.get()
                .uri(url)
                .retrieve()
                .awaitBody()
        }

    fun uploadMedia(file: MultipartFile): MediaResponse =
        runBlocking {
            val builder = MultipartBodyBuilder()
            builder.part("file", file.resource)

            webClient.post()
                .uri("$url/upload")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .retrieve()
                .awaitBody()
        }

    fun deleteMedia(id: UUID): ResponseEntity<Void> =
        runBlocking {
            webClient.delete()
                .uri("$url/${id}")
                .retrieve()
                .awaitBody()
        }

    fun reAnalyzeMedia(id: UUID): MediaResponse =
        runBlocking {
            webClient.post()
                .uri("$url/${id}/analyze")
                .retrieve()
                .awaitBody()
        }
}
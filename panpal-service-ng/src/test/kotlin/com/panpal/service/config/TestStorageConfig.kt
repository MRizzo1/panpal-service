package com.panpal.service.config

import com.panpal.service.service.storage.StorageService
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

@TestConfiguration
class TestStorageConfig {

    @Bean
    @Primary
    fun testStorageService(): StorageService = object : StorageService {
        override fun upload(file: MultipartFile): String {
            val extension = file.originalFilename?.substringAfterLast(".", "tmp")
            return "https://test-storage.example.com/test-bucket/${UUID.randomUUID()}.$extension"
        }

        override fun delete(fileUrl: String) {
            // No-op for tests
        }
    }
}

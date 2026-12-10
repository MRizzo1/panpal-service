package com.panpal.service.service

import org.apache.coyote.BadRequestException
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile

/**
 * Rejects uploads that are empty or not a supported image, before anything reaches storage.
 *
 * The declared content type comes from the client, so the file's leading bytes must match it too.
 * Size is enforced earlier by `spring.servlet.multipart.max-file-size`.
 * Keep the allowlist in sync with `FILE_CONFIG` in panpal-website.
 */
@Component
class MediaUploadValidator {

    companion object {
        private val JPEG = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte())
        private val PNG = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        private val RIFF = "RIFF".toByteArray()
        private val WEBP = "WEBP".toByteArray()
        private const val HEADER_SIZE = 12

        val ALLOWED_TYPES = setOf("image/jpeg", "image/png", "image/webp")
    }

    fun validate(file: MultipartFile) {
        if (file.isEmpty) {
            throw BadRequestException("File is empty")
        }

        val contentType = file.contentType?.lowercase()
        if (contentType !in ALLOWED_TYPES) {
            throw BadRequestException("Unsupported file type. Allowed: JPEG, PNG, WEBP")
        }

        val header = file.inputStream.use { it.readNBytes(HEADER_SIZE) }
        if (!matchesSignature(contentType!!, header)) {
            throw BadRequestException("File content does not match its type")
        }
    }

    private fun matchesSignature(contentType: String, header: ByteArray): Boolean =
        when (contentType) {
            "image/jpeg" -> header.startsWith(JPEG)
            "image/png" -> header.startsWith(PNG)
            // RIFF <4-byte size> WEBP
            "image/webp" -> header.size >= HEADER_SIZE &&
                header.startsWith(RIFF) &&
                header.copyOfRange(8, HEADER_SIZE).contentEquals(WEBP)
            else -> false
        }

    private fun ByteArray.startsWith(prefix: ByteArray): Boolean =
        size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }
}

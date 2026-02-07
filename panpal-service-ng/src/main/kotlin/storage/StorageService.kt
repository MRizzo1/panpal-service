package com.panpal.service.storage

import org.springframework.web.multipart.MultipartFile

interface StorageService {
    fun upload(file: MultipartFile): String // Returns the public URL
    fun delete(fileUrl: String)
}
package com.panpal.service.service.storage

import org.springframework.web.multipart.MultipartFile

interface StorageService {
    fun upload(file: MultipartFile): String
    fun delete(fileUrl: String)
}
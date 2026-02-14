package com.panpal.service.config

import com.panpal.service.storage.StorageService
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import java.net.URI
import java.util.UUID

@Configuration
@Profile("!test")
class S3StorageConfig(
    @Value("\${storage.endpoint}") val endpoint: String,
    @Value("\${storage.region}") val region: String,
    @Value("\${storage.access-key}") val accessKey: String,
    @Value("\${storage.secret-key}") val secretKey: String,
    @Value("\${storage.bucket-name}") val bucketName: String
) : StorageService {

    private val s3Client: S3Client = S3Client.builder()
        .endpointOverride(URI.create(endpoint))
        .region(Region.of(region))
        .credentialsProvider(
            StaticCredentialsProvider.create(
            AwsBasicCredentials.create(accessKey, secretKey)
        ))
        .build()

    override fun upload(file: MultipartFile): String {
        val extension = file.originalFilename?.substringAfterLast(".", "tmp")
        val key = "${UUID.randomUUID()}.$extension"

        val putOb = PutObjectRequest.builder()
            .bucket(bucketName)
            .key(key)
            .contentType(file.contentType)
            // .acl(ObjectCannedACL.PUBLIC_READ) // Uncomment if your bucket isn't public by default
            .build()

        s3Client.putObject(putOb, RequestBody.fromInputStream(file.inputStream, file.size))

        return "$endpoint/$bucketName/$key"
    }

    override fun delete(fileUrl: String) {
        val key = fileUrl.substringAfterLast("/$bucketName/")
        s3Client.deleteObject { it.bucket(bucketName).key(key) }
    }
}
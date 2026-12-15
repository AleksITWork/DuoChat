package com.example.duochat.repository.supabase

import android.content.Context
import android.net.Uri
import android.util.Log
import aws.sdk.kotlin.services.s3.S3Client
import aws.sdk.kotlin.services.s3.headObject
import aws.sdk.kotlin.services.s3.model.HeadObjectRequest
import aws.sdk.kotlin.services.s3.model.NotFound
import com.example.duochat.config.Config
import com.example.duochat.repository.StorageRepository
import aws.sdk.kotlin.services.s3.putObject
import aws.smithy.kotlin.runtime.content.ByteStream
import com.example.duochat.model.exception.AvatarNotFound
import com.example.duochat.model.exception.FileOpenException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseStorageRepository @Inject constructor(
    private val s3Client: S3Client,
    @ApplicationContext private val context: Context
) : StorageRepository {
    override suspend fun uploadAvatar(userId: Long, imageUri: Uri): Result<String> = runCatching {
        val objectKey = buildAvatarKey(userId)
        val mimeType = context.contentResolver.getType(imageUri) ?: "image/jpeg"

        val bytes = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(imageUri)
                ?.use {
                    it.readBytes()
                }
                ?: throw FileOpenException()
        }

        // Загрузка в S3
        s3Client.putObject {
            bucket = Config.AVATARS_BUCKET
            key = objectKey
            contentType = mimeType
            body = ByteStream.fromBytes(bytes)
        }

        // Возврат публичного URL
        buildPublicUrl(objectKey)
    }

    override suspend fun getAvatarUrl(userId: Long): Result<String> = runCatching {
        val objectKey = buildAvatarKey(userId)

        try {
            s3Client.headObject {
                bucket = Config.AVATARS_BUCKET
                key = objectKey
            }
        } catch (_: NotFound) {
            throw AvatarNotFound()
        }

        buildPublicUrl(objectKey)
    }

    private fun buildAvatarKey(userId: Long): String = "$userId/avatar"

    private fun buildPublicUrl(key: String): String =
        "https://${Config.PROJECT_REF}.supabase.co/storage/v1/object/public/" +
            "${Config.AVATARS_BUCKET}/$key"
}
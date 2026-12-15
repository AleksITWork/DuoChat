package com.example.duochat.repository

import android.net.Uri

interface StorageRepository {
    suspend fun uploadAvatar(userId: Long, imageUri: Uri): Result<String>
    suspend fun getAvatarUrl(userId: Long): Result<String>
}
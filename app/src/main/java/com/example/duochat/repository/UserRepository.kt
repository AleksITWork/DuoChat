package com.example.duochat.repository

import android.net.Uri
import com.example.duochat.model.domain.User

interface UserRepository {
    suspend fun getCurrentUser(): Result<User>
    suspend fun getUserById(userId: Long): Result<User>
    suspend fun searchUsers(query: String): Result<List<User>>
    suspend fun updateProfile(firstName: String, lastName: String, email: String, avatarUri: Uri? = null): Result<Unit>
    suspend fun createProfile(firstName: String, lastName: String, email: String, avatarUri: Uri? = null): Result<Unit>
}
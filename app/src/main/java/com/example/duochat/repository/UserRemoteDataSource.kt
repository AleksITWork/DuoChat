package com.example.duochat.repository

import android.net.Uri
import com.example.duochat.model.domain.User

interface UserRemoteDataSource {
    suspend fun fetchCurrentUser(): Result<User>
    suspend fun fetchUserById(userId: Long): Result<User>
    suspend fun fetchUsers(userId: Long): Result<List<User>>
    suspend fun pushProfile(firstName: String, lastName: String, email: String, avatarUri: String? = null): Result<Unit>
    suspend fun pushProfileCreate(firstName: String, lastName: String, email: String, avatarUri: String? = null): Result<User>
}
package com.example.duochat.repository

import android.net.Uri
import com.example.duochat.model.domain.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getCurrentUser(): Result<User>
    suspend fun getUserById(userId: Long): Result<User>
    suspend fun searchUsers(userId: Long): Result<List<User>>
    suspend fun updateProfile(firstName: String, lastName: String, email: String, avatarUri: Uri?): Result<Unit>
    suspend fun createProfile(firstName: String, lastName: String, email: String, avatarUri: Uri?): Result<Unit>

    fun observeCurrentUser(): Flow<User?>
    fun observeSearch(userId: Long): Flow<List<User>>
}
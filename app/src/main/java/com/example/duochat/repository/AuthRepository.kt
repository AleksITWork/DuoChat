package com.example.duochat.repository

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun register(email: String, password: String): Result<Unit>
    suspend fun logout(): Result<Unit>

    fun getCurrentUid(): String?
    fun isAuthorized(): Boolean
}
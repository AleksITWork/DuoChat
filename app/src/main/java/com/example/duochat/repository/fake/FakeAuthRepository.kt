package com.example.duochat.repository.fake

import com.example.duochat.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeAuthRepository @Inject constructor() : AuthRepository {
    private var currentUid: String? = null

    override suspend fun login(email: String, password: String): Result<Unit> {
        currentUid = "aLSCae2dSDWK2WTL56pASKZQhYg2"
        return Result.success(Unit)
    }

    override suspend fun register(email: String, password: String): Result<Unit> {
        currentUid = "aLSCae2dSDWK2WTL56pASKZQhYg2"
        return Result.success(Unit)
    }

    override suspend fun logout(): Result<Unit> {
        currentUid = null
        return Result.success(Unit)
    }

    override fun getCurrentUid(): String? = currentUid

    override fun isAuthorized(): Boolean = currentUid != null
}
package com.example.duochat.repository.fake

import com.example.duochat.repository.AuthRepository
import com.example.duochat.repository.SessionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeAuthRepository @Inject constructor(
    private val sessionRepository: SessionRepository
) : AuthRepository {
    private var currentUid: String? = null

    override suspend fun login(email: String, password: String): Result<Unit> {
        currentUid = "aLSCae2dSDWK2WTL56pASKZQhYg2"
        saveUid()
        return Result.success(Unit)
    }

    override suspend fun register(email: String, password: String): Result<Unit> {
        currentUid = "aLSCae2dSDWK2WTL56pASKZQhYg2"
        saveUid()
        return Result.success(Unit)
    }

    override suspend fun logout(): Result<Unit> {
        currentUid = null
        sessionRepository.clearUid()
        return Result.success(Unit)
    }

    override fun getCurrentUid(): String? = currentUid ?: sessionRepository.getUid()

    override fun isAuthorized(): Boolean = getCurrentUid() != null

    private fun saveUid() {
        currentUid?.let {
            sessionRepository.saveUid(it)
        }
    }
}
package com.example.duochat.repository.firebase

import com.example.duochat.repository.AuthRepository
import com.example.duochat.repository.SessionRepository
import com.example.duochat.util.LocalDataCleaner
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val sessionRepository: SessionRepository,
    private val localDataCleaner: LocalDataCleaner
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        firebaseAuth.signInWithEmailAndPassword(email, password).await()
        firebaseAuth.currentUser
            ?.uid
            ?.let {
                sessionRepository.saveUid(it)
            }
    }

    override suspend fun register(email: String, password: String): Result<Unit> = runCatching {
        firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        firebaseAuth.currentUser
            ?.uid
            ?.let {
                sessionRepository.saveUid(it)
            }
    }

    override suspend fun logout(): Result<Unit> = runCatching {
        firebaseAuth.signOut()
        sessionRepository.clearUid()

        runCatching {
            localDataCleaner.clearAll()
        }
    }

    override fun getCurrentUid(): String? =
        firebaseAuth.currentUser?.uid ?: sessionRepository.getUid()

    override fun isAuthorized(): Boolean = getCurrentUid() != null
}
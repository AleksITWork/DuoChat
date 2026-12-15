package com.example.duochat.repository.firebase

import com.example.duochat.model.domain.User
import com.example.duochat.model.exception.SessionNotFound
import com.example.duochat.model.exception.UserNotFound
import com.example.duochat.model.mapper.toUserDomain
import com.example.duochat.model.mapper.toMap
import com.example.duochat.repository.AuthRepository
import com.example.duochat.repository.UserRemoteDataSource
import com.example.duochat.util.FirestoreSequences
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseUserRemoteDataSource @Inject constructor(
    private val db: FirebaseFirestore,
    private val authRepository: AuthRepository,
    private val sequences: FirestoreSequences
) : UserRemoteDataSource {
    override suspend fun fetchCurrentUser(): Result<User> = runCatching {
        val uid = currentUid()
        val doc = db.collection(USERS)
            .document(uid)
            .get()
            .await()

        if (!doc.exists()) {
            throw UserNotFound()
        }

        doc.toUserDomain()
    }

    override suspend fun fetchUserById(userId: Long): Result<User> = runCatching {
        val doc = db.collection(USERS)
            .whereEqualTo(USER_ID, userId)
            .limit(DOCUMENT_LIMIT)
            .get()
            .await()
            .documents
            .firstOrNull()
            ?: throw UserNotFound()

        doc.toUserDomain()
    }

    override suspend fun fetchUsers(userId: Long): Result<List<User>> = runCatching {
        db.collection(USERS)
            .whereNotEqualTo(USER_ID, userId)
            .get()
            .await()
            .documents.map { doc ->
                doc.toUserDomain()
            }
    }

    override suspend fun pushProfile(
        firstName: String, lastName: String, avatarUri: String?
    ): Result<Unit> = runCatching {
        val updates = mutableMapOf<String, Any>(
            "firstName" to firstName,
            "lastName" to lastName
        )
        val uid = currentUid()

        if (avatarUri != null) {
            updates["avatarUri"] = avatarUri
        }

        db.collection(USERS)
            .document(uid)
            .update(updates)
            .await()
    }

    override suspend fun pushProfileCreate(
        firstName: String, lastName: String, email: String, avatarUri: String?
    ): Result<User> = runCatching {
        val uid = currentUid()
        val id = sequences.next(USERS)

        val user = User(
            id = id,
            lastName = lastName,
            firstName = firstName,
            email = email,
            avatarUri = avatarUri
        )

        db.collection(USERS)
            .document(uid)
            .set(
                user.toMap()
            )
            .await()

        user
    }

    private fun currentUid(): String =
        authRepository.getCurrentUid() ?: throw SessionNotFound()

    private companion object {
        const val USERS = "users"
        const val USER_ID = "id"

        const val DOCUMENT_LIMIT = 1L
    }
}
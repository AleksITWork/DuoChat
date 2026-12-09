package com.example.duochat.repository.fake

import android.net.Uri
import com.example.duochat.model.domain.User
import com.example.duochat.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeUserRepository @Inject constructor() : UserRepository {

    // Источник истины для пользователей
    private val users = mutableMapOf(
        1L to User(
            id = 1L,
            lastName = "Ларин",
            firstName = "Александр",
            email = "test@test.com",
            avatarUri = null
        ),
        2L to User(
            id = 2L,
            lastName = "Прокудин",
            firstName = "Александр",
            email = "test2@test.com",
            avatarUri = null
        )
    )

    private var currentUserId: Long = 1L

    override suspend fun getCurrentUser(): Result<User> = runCatching {
        users[currentUserId] ?: error("Текущий пользователь не найден")
    }

    override suspend fun getUserById(userId: Long): Result<User> = runCatching {
        users[userId] ?: error("Пользователь с id=$userId не найден")
    }

    override suspend fun searchUsers(query: String): Result<List<User>> = runCatching {
        val current = users[currentUserId]

        users.values
            .filter {
                it.id != current?.id
            }
            .filter { user ->
                query.isBlank() || user.id.toString() == query
            }
    }

    override suspend fun updateProfile(
        firstName: String,
        lastName: String,
        email: String,
        avatarUri: Uri?
    ): Result<Unit> = runCatching {
        val current = users[currentUserId] ?: error("Пользователь не найден")

        users[currentUserId] = current.copy(
            firstName = firstName,
            lastName = lastName,
            email = email,
            avatarUri = avatarUri?.toString()
        )
    }

    override suspend fun createProfile(
        firstName: String,
        lastName: String,
        email: String,
        avatarUri: Uri?
    ): Result<Unit> = runCatching {
        val newId = (users.keys.maxOrNull() ?: 0) + 1

        users[newId] = User(
            id = newId,
            firstName = firstName,
            lastName = lastName,
            email = email,
            avatarUri = avatarUri?.toString()
        )

        currentUserId = newId
    }
}
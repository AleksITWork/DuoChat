package com.example.duochat.repository.fake

import android.net.Uri
import com.example.duochat.model.domain.User
import com.example.duochat.repository.UserRemoteDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeUserRemoteDataSource @Inject constructor() : UserRemoteDataSource {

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

    override suspend fun fetchCurrentUser(): Result<User> = runCatching {
        users[currentUserId] ?: error("Текущий пользователь не найден")
    }

    override suspend fun fetchUserById(userId: Long): Result<User> = runCatching {
        users[userId] ?: error("Пользователь с id=$userId не найден")
    }

    override suspend fun fetchUsers(userId: Long): Result<List<User>> = runCatching {
        val current = users[currentUserId]

        users.values
            .filter {
                it.id != current?.id
            }
            .filter { user ->
                user.id == userId
            }
    }

    override suspend fun pushProfile(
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

    override suspend fun pushProfileCreate(
        firstName: String,
        lastName: String,
        email: String,
        avatarUri: Uri?
    ): Result<User> = runCatching {
        val newId = (users.keys.maxOrNull() ?: 0) + 1
        val user = User(
            id = newId,
            firstName = firstName,
            lastName = lastName,
            email = email,
            avatarUri = avatarUri?.toString()
        )

        users[newId] = user
        currentUserId = newId
        user
    }
}
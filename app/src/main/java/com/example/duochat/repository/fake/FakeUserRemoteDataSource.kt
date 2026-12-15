package com.example.duochat.repository.fake

import com.example.duochat.model.domain.User
import com.example.duochat.model.exception.UserNotFound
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
        users[currentUserId] ?: throw UserNotFound()
    }

    override suspend fun fetchUserById(userId: Long): Result<User> = runCatching {
        users[userId] ?: throw UserNotFound()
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
        avatarUri: String?
    ): Result<Unit> = runCatching {
        val current = users[currentUserId] ?: throw UserNotFound()

        users[currentUserId] = current.copy(
            firstName = firstName,
            lastName = lastName,
            email = email,
            avatarUri = avatarUri
        )
    }

    override suspend fun pushProfileCreate(
        firstName: String,
        lastName: String,
        email: String,
        avatarUri: String?
    ): Result<User> = runCatching {
        val newId = (users.keys.maxOrNull() ?: 0) + 1
        val user = User(
            id = newId,
            firstName = firstName,
            lastName = lastName,
            email = email,
            avatarUri = avatarUri
        )

        users[newId] = user
        currentUserId = newId
        user
    }
}
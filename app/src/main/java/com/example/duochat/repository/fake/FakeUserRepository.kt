package com.example.duochat.repository.fake

import com.example.duochat.model.domain.User
import com.example.duochat.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeUserRepository @Inject constructor() : UserRepository {

    private val users = listOf(
        User(
            id = 1,
            lastName = "Ларин",
            firstName = "Александр",
            email = "test@test.com",
            avatarUri = null
        ),
        User(
            id = 2,
            lastName = "Прокудин",
            firstName = "Александр",
            email = "test2@test.com",
            avatarUri = null
        )
    )

    override suspend fun getCurrentUser(): Result<User> = Result.success(users.first())

    override suspend fun getUserById(userId: Long): Result<User> = Result.success(users.first {
        it.id == userId
    })

    override suspend fun searchUsers(query: String): Result<List<User>> =
        Result.success(
            users.filter {
                it.id != 1L
            }
        )

    override suspend fun updateProfile(
        firstName: String,
        lastName: String,
        email: String,
        avatarUri: String?
    ): Result<Unit> = Result.success(Unit)

    override suspend fun createProfile(
        firstName: String,
        lastName: String,
        email: String,
        avatarUri: String?
    ): Result<Unit> = Result.success(Unit)
}
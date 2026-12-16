package com.example.duochat.repository.room

import android.net.Uri
import com.example.duochat.model.domain.User
import com.example.duochat.model.exception.SessionNotFound
import com.example.duochat.model.exception.UserNotFound
import com.example.duochat.model.mapper.toUserDomain
import com.example.duochat.model.mapper.toEntity
import com.example.duochat.repository.SessionRepository
import com.example.duochat.repository.StorageRepository
import com.example.duochat.repository.UserRemoteDataSource
import com.example.duochat.repository.UserRepository
import com.example.duochat.repository.dao.UserDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomUserRepository @Inject constructor(
    private val userDao: UserDao,
    private val remote: UserRemoteDataSource,
    private val session: SessionRepository,
    private val storageRepository: StorageRepository
) : UserRepository {
    override suspend fun getCurrentUser(): Result<User> {
        val uid = session.getUid()
            ?: return Result.failure(SessionNotFound())

        // Room
        userDao.getByUid(uid)
            ?.let {
                return Result.success(it.toUserDomain())
            }

        // Remote -> Room
        return remote.fetchCurrentUser()
            .onSuccess {
                user -> userDao.upsertAll(
                    listOf(
                        user.toEntity(uid)
                    )
                )
            }
    }

    override suspend fun getUserById(userId: Long): Result<User> {
        userDao.getById(userId)
            ?.let {
                return Result.success(it.toUserDomain())
            }
        return remote.fetchUserById(
            userId = userId
        )
            .onSuccess {
                user -> userDao.upsertAll(
                    listOf(
                        user.toEntity()
                    )
                )
            }
    }

    override suspend fun searchUsers(userId: Long): Result<List<User>> {
        val excludeId = getCurrentUser()
            .getOrNull()?.id ?: 0L

        if (userId == excludeId) {
            return Result.failure(UserNotFound())
        }

        // Remote -> Room
        return remote.fetchUsers(
            userId = userId
        )
            .onSuccess {
                list -> userDao.upsertAll(
                    list.map {
                        it.toEntity()
                    }
                )
            }
            .recoverCatching {
                // Room
                userDao.searchSync(
                    userId, excludeId
                ).map {
                    it.toUserDomain()
                }
            }
    }

    override suspend fun updateProfile(
        firstName: String, lastName: String, avatarUri: Uri?
    ): Result<Unit> {
        val uid = session.getUid()
            ?: return Result.failure(SessionNotFound())

        val newAvatarUri = avatarUri?.let { uri ->
            val userId = userDao.getByUid(
                uid = uid
            )?.id ?: return Result.failure(UserNotFound())

            storageRepository.uploadAvatar(
                userId = userId,
                imageUri = uri
            ).getOrThrow()
        }

        // Remote -> Room
        return remote.pushProfile(
            lastName = lastName,
            firstName = firstName,
            avatarUri = newAvatarUri
        )
            .onSuccess {
                userDao.getByUid(uid)
                    ?.let { entity ->
                        userDao.upsertAll(
                                listOf(
                                    entity.copy(
                                        firstName = firstName,
                                        lastName = lastName,
                                        avatarUri = newAvatarUri
                                    )
                                )
                        )
                }
            }
    }

    override suspend fun createProfile(
        firstName: String, lastName: String, email: String, avatarUri: Uri?
    ): Result<Unit> =
        // Remote -> Room
        remote.pushProfileCreate(
            firstName = firstName,
            lastName = lastName,
            email = email,
            avatarUri = avatarUri?.toString()
        )
            .onSuccess { user ->
                val uid = session.getUid()
                userDao.upsertAll(
                    listOf(
                        user.toEntity(uid)
                    )
                )
            }
            .map {

            }

    override fun observeCurrentUser(): Flow<User?> {
        val uid = session.getUid() ?: return flowOf(null)

        return userDao.observeByUid(uid)
            .onStart {
                runCatching {
                    getCurrentUser()
                }
            }
            .map {
                it?.toUserDomain()
            }
            .flowOn(Dispatchers.IO)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeSearch(userId: Long): Flow<List<User>> {
        return observeCurrentUser()
            .flatMapLatest { currentUser ->
                val excludeId = currentUser?.id ?: 0L

                userDao.observeSearch(
                    userId = userId,
                    excludeId = excludeId
                )
                    .onStart {
                        runCatching {
                            val fresh = remote.fetchUsers(
                                userId = userId
                            ).getOrThrow()
                            userDao.upsertAll(
                                fresh.map {
                                    it.toEntity()
                                }
                            )
                        }
                    }
                    .map { list ->
                        list.map {
                            it.toUserDomain()
                        }
                    }
                    .flowOn(Dispatchers.IO)
            }
    }
}
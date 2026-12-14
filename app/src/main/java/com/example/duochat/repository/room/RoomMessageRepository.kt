package com.example.duochat.repository.room

import android.util.Log
import com.example.duochat.model.domain.Message
import com.example.duochat.model.exception.SessionNotFound
import com.example.duochat.model.mapper.toDomain
import com.example.duochat.model.mapper.toEntity
import com.example.duochat.repository.MessageRemoteDataSource
import com.example.duochat.repository.MessageRepository
import com.example.duochat.repository.UserRepository
import com.example.duochat.repository.dao.MessageDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomMessageRepository @Inject constructor(
    private val messageDao: MessageDao,
    private val remote: MessageRemoteDataSource,
    private val userRepository: UserRepository
) : MessageRepository {
    override suspend fun getMessages(chatId: Long): Result<List<Message>> {
        runCatching {
            syncMessages(chatId)
        }
            .onFailure {
                Log.w("MessageRepository", "syncMessages($chatId) failed", it)
            }
        return runCatching {
            messageDao.getByChatId(chatId).map {
                it.toDomain()
            }
        }
    }

    override suspend fun sendMessage(chatId: Long, text: String): Result<Unit> {
        val senderId = userRepository
            .getCurrentUser()
            .getOrNull()?.id
            ?: return Result.failure(SessionNotFound())

        // Firebase -> Room
        return remote.pushMessage(chatId, senderId, text)
            .onSuccess { message ->
                messageDao.upsertAll(
                    listOf(
                        message.toEntity(chatId)
                    )
                )
            }
            .map { }
    }

    override suspend fun markAsRead(chatId: Long, messageIds: List<Long>): Result<Unit> {
        if (messageIds.isEmpty()) return Result.success(Unit)

        // Room
        messageDao.markAsRead(chatId, messageIds)

        // Firebase
        runCatching {
            remote.pushReadStatus(chatId, messageIds)
        }
        return Result.success(Unit)
    }

    override fun observeMessages(chatId: Long): Flow<List<Message>> =
        messageDao.observeByChatId(chatId)
            .onStart {
                runCatching {
                    syncMessages(chatId)
                }
                    .onFailure {
                        Log.w("MessageRepository", "syncMessages($chatId) failed", it)
                    }
            }
            .map {
                list -> list.map {
                    it.toDomain()
                }
            }
            .flowOn(Dispatchers.IO)

    private suspend fun syncMessages(chatId: Long) {
        val fresh = remote.fetchMessages(chatId).getOrThrow()
        messageDao.upsertAll(
            fresh.map {
                it.toEntity(chatId)
            }
        )
    }
}
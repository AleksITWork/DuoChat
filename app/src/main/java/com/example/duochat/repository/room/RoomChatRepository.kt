package com.example.duochat.repository.room

import android.util.Log
import com.example.duochat.model.domain.ChatWithInterlocutor
import com.example.duochat.model.domain.User
import com.example.duochat.model.entity.ChatEntity
import com.example.duochat.model.exception.SessionNotFound
import com.example.duochat.model.mapper.toDomain
import com.example.duochat.model.mapper.toEntity
import com.example.duochat.repository.ChatRemoteDataSource
import com.example.duochat.repository.ChatRepository
import com.example.duochat.repository.MessageRemoteDataSource
import com.example.duochat.repository.UserRepository
import com.example.duochat.repository.dao.ChatDao
import com.example.duochat.repository.dao.MessageDao
import com.example.duochat.repository.dao.UserDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomChatRepository @Inject constructor(
    private val chatDao: ChatDao,
    private val userDao: UserDao,
    private val messageDao: MessageDao,
    private val chatRemote: ChatRemoteDataSource,
    private val messageRemote: MessageRemoteDataSource,
    private val userRepository: UserRepository
) : ChatRepository {
    override suspend fun getChatsWithInterlocutors(
        userId: Long
    ): Result<List<ChatWithInterlocutor>> {
        runCatching {
            syncChats(userId)
        }
            .onFailure {
                Log.w("ChatRepository", "syncChats($userId) failed", it)
            }
        return runCatching {
            chatDao.getByUserId(userId).map {
                buildAggregate(it)
            }
        }
    }

    override suspend fun getChatWithInterlocutorById(
        chatId: Long
    ): Result<ChatWithInterlocutor> {
        runCatching {
            syncChat(chatId)
        }
            .onFailure {
                Log.w("ChatRepository", "syncChat($chatId) failed", it)
            }
        return runCatching {
            val chat = chatDao.getByChatId(chatId)
                ?: error("Чат $chatId не найден")

            buildAggregate(chat)
        }
    }

    override suspend fun createChatWithUser(userId: Long): Result<Long> {
        val meId = userRepository.getCurrentUser().getOrNull()?.id
            ?: return Result.failure(SessionNotFound())

        // Проверка на дубликат
        chatDao.getByUserId(
            userId = meId
        )
            .firstOrNull {
                it.otherId == userId
            }
            ?.let {
                return Result.success(it.id)
            }

        // Remote -> Room
        return chatRemote.pushChat(
            meId = meId,
            otherId = userId
        )
            .onSuccess { newId ->
                chatDao.upsertAll(
                    listOf(
                        ChatEntity(
                            id = newId,
                            meId = meId,
                            otherId = userId
                        )
                    )
                )
                userRepository.getUserById(userId)
            }
    }

    override fun observeChatsWithInterlocutors(
        userId: Long
    ): Flow<List<ChatWithInterlocutor>> =
        chatDao.observeByUserId(
            userId = userId
        )
            .onStart {
                runCatching {
                    syncChats(userId)
                }
                    .onFailure {
                        Log.w("ChatRepository", "syncChats($userId) failed", it)
                    }
            }
            .map {
                list -> list.map {
                    buildAggregate(it)
                }
            }
            .flowOn(Dispatchers.IO)

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeChatWithInterlocutor(
        chatId: Long
    ): Flow<ChatWithInterlocutor?> =
        combine(
            chatDao.observeByChatId(
                chatId = chatId
            ),
            messageDao.observeByChatId(
                chatId = chatId
            )
        ) {
            chat, messages -> chat to messages
        }
            .flatMapLatest { (chat, messages) ->
                if (chat == null) {
                    flowOf(null)
                }
                else {
                    userDao.observeById(chat.otherId)
                        .map { user ->
                            user?.let {
                                ChatWithInterlocutor(
                                    chat = chat.toDomain(messages.map {
                                        m -> m.toDomain()
                                    }),
                                    interlocutor = it.toDomain()
                                )
                            }
                    }
                }
            }
            .flowOn(Dispatchers.IO)

    private suspend fun syncChats(userId: Long) {
        val remoteChats = chatRemote.fetchChats(
            userId = userId
        )
            .getOrThrow()

        chatDao.upsertAll(remoteChats.map {
            it.toEntity()
        })

        for ((id, meId, otherId1) in remoteChats) {
            val otherId = if (meId == userId) {
                otherId1
            } else {
                meId
            }
            userRepository.getUserById(
                userId = otherId
            )

            val messages = messageRemote.fetchMessages(
                chatId = id
            ).getOrThrow()

            messageDao.upsertAll(messages.map {
                it.toEntity(id)
            })
        }
    }

    private suspend fun syncChat(chatId: Long) {
        val remoteChat = chatRemote.fetchChat(chatId)
            .getOrThrow()

        chatDao.upsertAll(
            listOf(
                remoteChat.toEntity()
            )
        )
        userRepository.getUserById(
            remoteChat.otherId
        )

        val messages = messageRemote.fetchMessages(
            chatId = chatId
        )
            .getOrThrow()

        messageDao.upsertAll(messages.map {
            it.toEntity(chatId)
        })
    }

    private suspend fun buildAggregate(chat: ChatEntity): ChatWithInterlocutor {
        val messages = messageDao.getByChatId(chat.id)
            .map {
                it.toDomain()
            }

        val interlocutor = userDao.getById(chat.otherId)
            ?.toDomain()
            ?: User(
                id = chat.otherId,
                lastName = "?",
                firstName = "?",
                email = "",
                avatarUri = null
            )

        return ChatWithInterlocutor(
            chat = chat.toDomain(messages),
            interlocutor = interlocutor
        )
    }
}
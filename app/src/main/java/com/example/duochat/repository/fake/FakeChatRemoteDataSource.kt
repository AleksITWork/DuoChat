package com.example.duochat.repository.fake

import com.example.duochat.model.domain.Chat
import com.example.duochat.repository.ChatRemoteDataSource
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.Long

@Singleton
class FakeChatRemoteDataSource @Inject constructor(): ChatRemoteDataSource {

    private val chats = mutableMapOf(
        1L to Chat(
            id = 1L,
            meId = 1L,
            otherId = 2L,
            messages = emptyList()
        )
    )

    private var nextChatId: Long = 2L

    override suspend fun fetchChats(
        userId: Long
    ): Result<List<Chat>> = runCatching {
        chats.values
            .filter {
                it.meId == userId
                        || it.otherId == userId
            }.toList()
    }

    override suspend fun fetchChat(chatId: Long, userId: Long): Result<Chat> = runCatching {
        chats.getValue(chatId)
    }

    override suspend fun pushChat(meId: Long, otherId: Long): Result<Long> = runCatching {
        val id = nextChatId++
        chats[id] = Chat(
            id = id,
            meId = meId,
            otherId = otherId,
            messages = emptyList()
        )
        id
    }
}
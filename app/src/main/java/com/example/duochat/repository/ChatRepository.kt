package com.example.duochat.repository

import com.example.duochat.model.domain.ChatWithInterlocutor
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun getChatsWithInterlocutors(userId: Long): Result<List<ChatWithInterlocutor>>
    suspend fun getChatWithInterlocutorById(chatId: Long): Result<ChatWithInterlocutor>
    suspend fun createChatWithUser(userId: Long): Result<Long>

    fun observeChatsWithInterlocutors(userId: Long): Flow<List<ChatWithInterlocutor>>
    fun observeChatWithInterlocutor(chatId: Long): Flow<ChatWithInterlocutor?>
}
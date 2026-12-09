package com.example.duochat.repository

import com.example.duochat.model.domain.ChatWithInterlocutor

interface ChatRepository {
    suspend fun getChatsWithInterlocutors(userId: Long): Result<List<ChatWithInterlocutor>>
    suspend fun getChatWithInterlocutorById(chatId: Long): Result<ChatWithInterlocutor>
    suspend fun createChatWithUser(userId: Long): Result<Long>
}
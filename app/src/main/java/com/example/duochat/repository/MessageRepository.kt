package com.example.duochat.repository

import com.example.duochat.model.domain.Message
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    suspend fun getMessages(chatId: Long): Result<List<Message>>
    suspend fun sendMessage(chatId: Long, text: String): Result<Unit>
    suspend fun markAsRead(chatId: Long, messageIds: List<Long>): Result<Unit>

    fun observeMessages(chatId: Long): Flow<List<Message>>
}
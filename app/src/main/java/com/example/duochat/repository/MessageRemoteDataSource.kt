package com.example.duochat.repository

import com.example.duochat.model.domain.Message

interface MessageRemoteDataSource {
    suspend fun fetchMessages(chatId: Long): Result<List<Message>>
    suspend fun pushMessage(chatId: Long, senderId: Long, text: String): Result<Message>
    suspend fun pushReadStatus(chatId: Long, messageIds: List<Long>): Result<Unit>
}
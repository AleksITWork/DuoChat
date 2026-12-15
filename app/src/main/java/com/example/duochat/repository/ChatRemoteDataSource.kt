package com.example.duochat.repository

import com.example.duochat.model.domain.Chat

interface ChatRemoteDataSource {
    suspend fun fetchChats(userId: Long): Result<List<Chat>>
    suspend fun fetchChat(chatId: Long, userId: Long): Result<Chat>
    suspend fun pushChat(meId: Long, otherId: Long): Result<Long>
}
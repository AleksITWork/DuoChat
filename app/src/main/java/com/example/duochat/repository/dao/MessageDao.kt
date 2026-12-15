package com.example.duochat.repository.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.duochat.model.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY time ASC")
    fun observeByChatId(chatId: Long): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY time ASC")
    suspend fun getByChatId(chatId: Long): List<MessageEntity>

    @Upsert
    suspend fun upsertAll(messages: List<MessageEntity>)

    @Query("UPDATE messages SET read = 1 WHERE chatId = :chatId AND id IN (:ids)")
    suspend fun markAsRead(chatId: Long, ids: List<Long>)

    @Query("DELETE FROM messages")
    suspend fun deleteAll()
}
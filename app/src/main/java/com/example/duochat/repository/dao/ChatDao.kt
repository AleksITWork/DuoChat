package com.example.duochat.repository.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.duochat.model.entity.ChatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chats WHERE meId = :userId OR otherId = :userId ORDER BY id")
    fun observeByUserId(userId: Long): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE meId = :userId OR otherId = :userId ORDER BY id")
    suspend fun getByUserId(userId: Long): List<ChatEntity>

    @Query("SELECT * FROM chats WHERE id = :chatId")
    fun observeByChatId(chatId: Long): Flow<ChatEntity?>

    @Query("SELECT * FROM chats WHERE id = :chatId")
    suspend fun getByChatId(chatId: Long): ChatEntity?

    @Upsert
    suspend fun upsertAll(chats: List<ChatEntity>)

    @Query("DELETE FROM chats")
    suspend fun deleteAll()
}
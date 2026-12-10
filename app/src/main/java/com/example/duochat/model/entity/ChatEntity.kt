package com.example.duochat.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.duochat.model.domain.Chat
import com.example.duochat.model.domain.Message

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: Long,
    val meId: Long,
    val otherId: Long
)

fun ChatEntity.toDomain(messages: List<Message>): Chat =
    Chat(
        id = id,
        meId = meId,
        otherId = otherId,
        messages = messages
    )
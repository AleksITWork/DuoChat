package com.example.duochat.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: Long,
    val meId: Long,
    val otherId: Long
)
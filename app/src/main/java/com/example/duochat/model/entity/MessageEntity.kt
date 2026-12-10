package com.example.duochat.model.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.duochat.model.domain.Message

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class,
            parentColumns = ["id"],
            childColumns = ["chatId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("chatId")
    ]
)
data class MessageEntity(
    @PrimaryKey val id: Long,
    val chatId: Long,
    val text: String,
    val time: Long,
    val userId: Long,
    val read: Boolean
)

fun MessageEntity.toDomain(): Message =
    Message(
        id = id,
        text = text,
        time = time,
        userId = userId,
        read = read
    )
package com.example.duochat.model.domain

import com.example.duochat.model.entity.ChatEntity

data class Chat(
    val id: Long,
    val meId: Long,
    val otherId: Long,
    val messages: List<Message>
)

fun Chat.toEntity(): ChatEntity =
    ChatEntity(
        id = id,
        meId = meId,
        otherId = otherId
    )
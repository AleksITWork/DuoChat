package com.example.duochat.model.mapper

import com.example.duochat.model.domain.Chat
import com.example.duochat.model.domain.Message
import com.example.duochat.model.domain.User
import com.example.duochat.model.entity.ChatEntity
import com.example.duochat.model.entity.MessageEntity
import com.example.duochat.model.entity.UserEntity

fun ChatEntity.toDomain(messages: List<Message>): Chat =
    Chat(
        id = id,
        meId = meId,
        otherId = otherId,
        messages = messages
    )

fun MessageEntity.toDomain(): Message =
    Message(
        id = id,
        text = text,
        time = time,
        userId = userId,
        read = read
    )

fun UserEntity.toDomain(): User =
    User(
        id = id,
        lastName = lastName,
        firstName = firstName,
        email = email,
        avatarUri = avatarUri
    )
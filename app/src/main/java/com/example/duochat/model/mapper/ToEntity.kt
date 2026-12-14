package com.example.duochat.model.mapper

import com.example.duochat.model.domain.Chat
import com.example.duochat.model.domain.Message
import com.example.duochat.model.domain.User
import com.example.duochat.model.entity.ChatEntity
import com.example.duochat.model.entity.MessageEntity
import com.example.duochat.model.entity.UserEntity

fun Chat.toEntity(): ChatEntity =
    ChatEntity(
        id = id,
        meId = meId,
        otherId = otherId
    )

fun Message.toEntity(chatId: Long): MessageEntity =
    MessageEntity(
        id = id,
        chatId = chatId,
        text = text,
        time = time,
        userId = userId,
        read = read
    )

fun User.toEntity(uid: String? = null): UserEntity =
    UserEntity(
        id = id,
        uid = uid,
        lastName = lastName,
        firstName = firstName,
        email = email,
        avatarUri = avatarUri
    )
package com.example.duochat.model.mapper

import com.example.duochat.model.domain.ChatWithInterlocutor
import com.example.duochat.model.domain.Message
import com.example.duochat.model.domain.User
import com.example.duochat.model.ui.item.ChatListUi
import com.example.duochat.model.ui.item.MessageOwner
import com.example.duochat.model.ui.item.MessageUi
import com.example.duochat.model.ui.item.UserUi

fun ChatWithInterlocutor.toListItemUi(): ChatListUi =
    ChatListUi(
        chatId = chat.id,
        fullName = interlocutor.toUi().fullName,
        avatarUri = interlocutor.avatarUri,
        lastMessageText = chat.messages.maxByOrNull {
            it.time
        }?.text ?: "",
        unreadCount = chat.messages.count {
            it.userId == interlocutor.id && !it.read
        }
    )

fun Message.toUi(currentUserId: Long): MessageUi =
    MessageUi(
        id = id,
        text = text,
        time = time,
        owner = if (userId == currentUserId) MessageOwner.ME else MessageOwner.OTHER,
        read = read
    )

fun User.toUi(): UserUi =
    UserUi(
        id = id,
        fullName = "$lastName $firstName",
        email = email,
        avatarUri = avatarUri
    )
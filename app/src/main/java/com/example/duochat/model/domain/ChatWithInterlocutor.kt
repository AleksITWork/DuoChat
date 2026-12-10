package com.example.duochat.model.domain

import com.example.duochat.model.ui.item.ChatListUi
import com.example.duochat.model.ui.item.ChatUi

data class ChatWithInterlocutor(
    val chat: Chat,
    val interlocutor: User
)

fun ChatWithInterlocutor.toUi(): ChatUi = ChatUi(
    id = chat.id,
    meId = chat.meId,
    interlocutor = interlocutor.toUi(),
    messages = chat.messages.map {
        it.toUi(chat.meId)
    }
)

fun ChatWithInterlocutor.toListItemUi(): ChatListUi = ChatListUi(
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
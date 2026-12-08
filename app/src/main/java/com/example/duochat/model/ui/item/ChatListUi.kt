package com.example.duochat.model.ui.item

data class ChatListUi(
    val chatId: Long,
    val fullName: String,
    val avatarUri: String?,
    val lastMessageText: String,
    val unreadCount: Int
)

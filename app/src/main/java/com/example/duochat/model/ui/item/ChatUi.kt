package com.example.duochat.model.ui.item

data class ChatUi(
    val id: Long,
    val meId: Long,
    val interlocutor: UserUi,
    val messages: List<MessageUi>
)
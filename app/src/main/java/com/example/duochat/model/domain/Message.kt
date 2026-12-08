package com.example.duochat.model.domain

import com.example.duochat.model.ui.item.MessageOwner
import com.example.duochat.model.ui.item.MessageUi

data class Message(
    val id: Long,
    val text: String,
    val time: Long,
    val userId: Long,
    val read: Boolean
)

fun Message.toUi(currentUserId: Long): MessageUi = MessageUi(
    id = id,
    text = text,
    time = time,
    owner = if (userId == currentUserId) MessageOwner.ME else MessageOwner.OTHER,
    read = read
)
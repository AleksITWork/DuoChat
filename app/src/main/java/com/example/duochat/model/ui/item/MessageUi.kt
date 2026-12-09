package com.example.duochat.model.ui.item

data class MessageUi(
    val id: Long,
    val text: String,
    val time: Long,
    val owner: MessageOwner,
    val read: Boolean
)
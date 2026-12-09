package com.example.duochat.model.domain

data class Chat(
    val id: Long,
    val meId: Long,
    val otherId: Long,
    val messages: List<Message>
)
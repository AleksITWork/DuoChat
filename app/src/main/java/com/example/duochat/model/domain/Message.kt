package com.example.duochat.model.domain

data class Message(
    val id: Long,
    val text: String,
    val time: Long,
    val userId: Long,
    val read: Boolean
)
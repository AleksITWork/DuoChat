package com.example.duochat.model.mapper

import com.example.duochat.model.domain.Message
import com.example.duochat.model.domain.User

fun User.toMap(): Map<String, Any?> = mapOf(
    "id" to id,
    "lastName" to lastName,
    "firstName" to firstName,
    "email" to email,
    "avatarUri" to avatarUri
)

fun Message.toMap(): Map<String, Any?> = mapOf(
    "id" to id,
    "text" to text,
    "time" to time,
    "user" to user,
    "read" to read
)
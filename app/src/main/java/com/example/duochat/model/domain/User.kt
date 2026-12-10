package com.example.duochat.model.domain

data class User(
    val id: Long,
    val lastName: String,
    val firstName: String,
    val email: String,
    val avatarUri: String?
)
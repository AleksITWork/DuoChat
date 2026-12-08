package com.example.duochat.model.domain

import com.example.duochat.model.ui.item.UserUi

data class User(
    val id: Long,
    val lastName: String,
    val firstName: String,
    val email: String,
    val avatarUri: String?
)

fun User.toUi(): UserUi = UserUi(
    id = id,
    fullName = "$lastName $firstName",
    email = email,
    avatarUri = avatarUri
)

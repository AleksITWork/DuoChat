package com.example.duochat.model.exception

open class OperationException(
    override val message: String,
) : IllegalStateException(message)

class SessionNotFound(
    message: String = "Активная сессия не найдена!"
) : OperationException(message)

class UserNotFound(
    message: String = "Пользователь не найден!"
) : OperationException(message)
package com.example.duochat.model.exception

open class OperationException(
    override val message: String,
    cause: Throwable? = null
) : IllegalStateException(message, cause)

class SessionNotFound(
    message: String = "Активная сессия не найдена!",
    cause: Throwable? = null
) : OperationException(message, cause)

class UserNotFound(
    message: String = "Пользователь не найден!",
    cause: Throwable? = null
) : OperationException(message, cause)

class ChatNotFound(
    message: String = "Чат не найден!",
    cause: Throwable? = null
) : OperationException(message, cause)

class AvatarNotFound(
    message: String = "Аватарка не найдена!",
    cause: Throwable? = null
) : OperationException(message, cause)

class FileOpenException(
    message: String = "Не удалось открыть файл!",
    cause: Throwable? = null
) : OperationException(message, cause)
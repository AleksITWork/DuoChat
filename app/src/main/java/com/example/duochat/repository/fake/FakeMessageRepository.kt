package com.example.duochat.repository.fake

import com.example.duochat.model.domain.Message
import com.example.duochat.repository.MessageRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeMessageRepository @Inject constructor() : MessageRepository {
    private val messages: List<Message> = listOf(
        Message(
            id = 2,
            text = "Узнаю насчет практики в Postgres Professional",
            time = 1794238672316,
            userId = 2,
            read = false
        ),
        Message(
            id = 1,
            text = "Как дела?",
            time = 1794238666316,
            userId = 1,
            read = true
        )
    )

    override suspend fun getMessages(chatId: Long): Result<List<Message>> = Result.success(messages)

    override suspend fun sendMessage(chatId: Long, text: String): Result<Unit> = Result.success(Unit)
}
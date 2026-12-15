package com.example.duochat.repository.fake

import com.example.duochat.model.domain.Message
import com.example.duochat.repository.MessageRemoteDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeMessageRemoteDataSource @Inject constructor() : MessageRemoteDataSource {

    private val messagesByChat = mutableMapOf(
        1L to mutableListOf(
            Message(
                id = 1L,
                text = "Как дела?",
                time = 1794238666316,
                user = 1,
                read = true
            ),
            Message(
                id = 2L,
                text = "Узнаю насчет практики в Postgres Professional",
                time = 1794238672316,
                user = 2,
                read = false
            )
        )
    )

    override suspend fun fetchMessages(chatId: Long): Result<List<Message>> = runCatching {
        messagesByChat[chatId] ?: emptyList()
    }

    override suspend fun pushMessage(chatId: Long, senderId: Long, text: String): Result<Message> = runCatching {
        val list = messagesByChat.getOrPut(chatId) {
            mutableListOf()
        }
        val newId = (list.maxOfOrNull {
            it.id
        } ?: 0L) + 1L

        val message = Message(
            id = newId,
            text = text,
            time = System.currentTimeMillis(),
            user = senderId,
            read = true
        )
        list += message
        message
    }

    override suspend fun pushReadStatus(
        chatId: Long, messageIds: List<Long>
    ): Result<Unit> = runCatching {
        messagesByChat[chatId]?.let { list ->
            messagesByChat[chatId] = list
                .map {
                    if (it.id in messageIds && !it.read) {
                        it.copy(read = true)
                    } else it
                }
                .toMutableList()
        }
    }
}
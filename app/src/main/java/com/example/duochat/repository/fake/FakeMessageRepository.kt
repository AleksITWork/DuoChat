package com.example.duochat.repository.fake

import com.example.duochat.model.domain.Message
import com.example.duochat.repository.MessageRepository
import com.example.duochat.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeMessageRepository @Inject constructor(
    private val userRepository: UserRepository
) : MessageRepository {

    private val messagesByChat = mutableMapOf(
        1L to mutableListOf(
            Message(
                id = 1L,
                text = "Как дела?",
                time = 1794238666316,
                userId = 1,
                read = true
            ),
            Message(
                id = 2L,
                text = "Узнаю насчет практики в Postgres Professional",
                time = 1794238672316,
                userId = 2,
                read = false
            )
        )
    )

    override suspend fun getMessages(chatId: Long): Result<List<Message>> = runCatching {
        messagesByChat[chatId]?.reversed() ?: emptyList()
    }

    override suspend fun sendMessage(chatId: Long, text: String): Result<Unit> = runCatching {
        val list = messagesByChat.getOrPut(chatId) {
            mutableListOf()
        }
        val newId = (list.maxOfOrNull { it.id } ?: 0) + 1
        val currentUserId = userRepository.getCurrentUser().getOrThrow().id

        list += Message(
            id = newId,
            text = text,
            time = System.currentTimeMillis(),
            userId = currentUserId,
            read = false
        )
    }

    override suspend fun markAsRead(
        chatId: Long, messageIds: List<Long>
    ): Result<Unit> = runCatching {
        messagesByChat[chatId]
            ?.let { list ->
                messagesByChat[chatId] = list.map { message ->
                    if (message.id in messageIds && !message.read) {
                        message.copy(
                            read = true
                        )
                    } else message
            }.toMutableList()
        }
    }
}
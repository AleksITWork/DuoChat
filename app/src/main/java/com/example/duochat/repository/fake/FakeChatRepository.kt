package com.example.duochat.repository.fake

import android.util.Log
import com.example.duochat.model.domain.Chat
import com.example.duochat.model.domain.ChatWithInterlocutor
import com.example.duochat.model.domain.Message
import com.example.duochat.model.domain.User
import com.example.duochat.repository.ChatRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.Long

@Singleton
class FakeChatRepository @Inject constructor(): ChatRepository {

    private val messages: List<Message> = listOf(
        Message(
            id = 1,
            text = "Как дела?",
            time = 1794238666316,
            userId = 1,
            read = true
        ),
        Message(
            id = 2,
            text = "Узнаю насчет практики в Postgres Professional",
            time = 1794238672316,
            userId = 2,
            read = false
        )
    )

    private val chats = mutableListOf(
        ChatWithInterlocutor(
            chat = Chat(
                id = 1,
                meId = 1,
                otherId = 2,
                messages = messages
            ),
            interlocutor = User(
                id = 2,
                lastName = "Прокудин",
                firstName = "Александр",
                email = "test2@test.com",
                avatarUri = null
            )
        )
    )

    private var nextChatId = 2L

    override suspend fun getChatsWithInterlocutors(userId: Long): Result<List<ChatWithInterlocutor>> = runCatching {
        chats.filter {
            it.chat.meId == userId
                    || it.chat.otherId == userId
        }
    }

    override suspend fun getChatWithInterlocutorById(chatId: Long): Result<ChatWithInterlocutor> = runCatching {
        chats.first {
            it.chat.id == chatId
        }
    }

    override suspend fun createChatWithUser(userId: Long): Result<Long> = runCatching {
        val existingChat = chats.find {
            it.interlocutor.id == userId
        }

        if (existingChat != null) {
            existingChat.chat.id
        } else {
            val newChatId = nextChatId++
            val newChat = ChatWithInterlocutor(
                chat = Chat(
                    id = newChatId,
                    meId = 1,
                    otherId = userId,
                    messages = emptyList()
                ),
                interlocutor = User(
                    id = userId,
                    lastName = "Новый",
                    firstName = "Пользователь",
                    email = "new@test.com",
                    avatarUri = null
                )
            )
            chats.add(newChat)
            newChatId
        }
    }
}
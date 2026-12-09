package com.example.duochat.repository.fake

import com.example.duochat.model.domain.Chat
import com.example.duochat.model.domain.ChatWithInterlocutor
import com.example.duochat.repository.ChatRepository
import com.example.duochat.repository.MessageRepository
import com.example.duochat.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.Long

@Singleton
class FakeChatRepository @Inject constructor(
    private val userRepository: UserRepository,
    private val messageRepository: MessageRepository
): ChatRepository {

    private val chats = mutableMapOf(
        1L to Chat(
            id = 1L,
            meId = 1L,
            otherId = 2L,
            messages = emptyList()
        )
    )

    private var nextChatId: Long = 2L

    override suspend fun getChatsWithInterlocutors(
        userId: Long
    ): Result<List<ChatWithInterlocutor>> = runCatching {
        chats.values
            .filter {
                it.meId == userId
                        || it.otherId == userId
            }
            .map {
                chat -> buildChatWithInterlocutor(chat)
            }
    }

    override suspend fun getChatWithInterlocutorById(chatId: Long): Result<ChatWithInterlocutor> = runCatching {
        val chat = chats[chatId] ?: error("Чат с id=$chatId не найден")
        buildChatWithInterlocutor(chat)
    }

    override suspend fun createChatWithUser(userId: Long): Result<Long> = runCatching {
        val currentUser = userRepository.getCurrentUser().getOrThrow()

        val existing = chats.values.find {
            (it.meId == currentUser.id && it.otherId == userId)
                    || (it.otherId == currentUser.id && it.meId == userId)
        }
        if (existing != null) return@runCatching existing.id

        val newChatId = nextChatId++
        chats[newChatId] = Chat(
            id = newChatId,
            meId = currentUser.id,
            otherId = userId,
            messages = emptyList()
        )
        newChatId
    }

    private suspend fun buildChatWithInterlocutor(
        chat: Chat
    ): ChatWithInterlocutor {
        val currentUser = userRepository.getCurrentUser()
            .getOrThrow()
        val otherId = if (chat.meId == currentUser.id) {
            chat.otherId
        } else {
            chat.meId
        }

        val interlocutor = userRepository.getUserById(otherId)
            .getOrThrow()
        val messages = messageRepository.getMessages(chat.id)
            .getOrThrow()

        return ChatWithInterlocutor(
            chat = chat.copy(
                messages = messages
            ),
            interlocutor = interlocutor
        )
    }
}
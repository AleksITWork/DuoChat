package com.example.duochat.repository.firebase

import com.example.duochat.model.domain.Chat
import com.example.duochat.model.domain.Message
import com.example.duochat.model.exception.ChatNotFound
import com.example.duochat.model.mapper.toChatDomain
import com.example.duochat.model.mapper.toMessageDomain
import com.example.duochat.repository.ChatRemoteDataSource
import com.example.duochat.util.FirestoreSequences
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseChatRemoteDataSource @Inject constructor(
    private val db: FirebaseFirestore,
    private val sequences: FirestoreSequences
) : ChatRemoteDataSource {
    override suspend fun fetchChats(userId: Long): Result<List<Chat>> = runCatching {
        db.collection(CHATS)
            .whereArrayContains(USERS, userId)
            .get()
            .await()
            .documents
            .map { doc ->
                val messages = fetchMessagesOf(doc.reference)
                doc.toChatDomain(
                    messages = messages,
                    meId = userId
                )
            }
    }

    override suspend fun fetchChat(chatId: Long, userId: Long): Result<Chat> = runCatching {
        val doc = chatDoc(chatId) ?: throw ChatNotFound()

        doc.toChatDomain(
            messages = fetchMessagesOf(doc.reference),
            meId = userId
        )
    }

    override suspend fun pushChat(meId: Long, otherId: Long): Result<Long> = runCatching {
        val existing = db.collection(CHATS)
            .whereArrayContains(USERS, meId)
            .get().await()
            .documents
            .firstOrNull { doc ->
                val users = (doc.get(USERS) as? List<*>)
                    ?.mapNotNull {
                        (it as? Number)?.toLong()
                    } ?: emptyList()
                users.contains(meId) && users.contains(otherId)
            }

        if (existing != null) {
            return@runCatching existing.getLong(CHAT_ID) ?: throw ChatNotFound()
        }

        val id = sequences.next(CHATS)

        db.collection(CHATS)
            .document()
            .set(
                mapOf(
                    CHAT_ID to id,
                    USERS to listOf(meId, otherId),
                    MESSAGE_SEQUENCE to DEFAULT_MESSAGE_SEQ
                )
            )
            .await()
        id
    }

    private suspend fun fetchMessagesOf(
        chatRef: DocumentReference
    ): List<Message> = chatRef.collection(MESSAGES)
        .orderBy(MESSAGE_ID)
        .get()
        .await()
        .documents
        .map {
            it.toMessageDomain()
        }

    private suspend fun chatDoc(chatId: Long): DocumentSnapshot? =
        db.collection(CHATS)
            .whereEqualTo(CHAT_ID, chatId)
            .limit(DOCUMENT_LIMIT)
            .get()
            .await()
            .documents
            .firstOrNull()

    private companion object {
        const val CHATS = "chats"
        const val MESSAGES = "messages"
        const val USERS = "users"

        const val CHAT_ID = "id"
        const val MESSAGE_ID = "id"
        const val MESSAGE_SEQUENCE = "messageSeq"

        const val DEFAULT_MESSAGE_SEQ = 0L

        const val DOCUMENT_LIMIT = 1L
    }
}
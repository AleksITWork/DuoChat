package com.example.duochat.repository.firebase

import com.example.duochat.model.domain.Message
import com.example.duochat.model.exception.ChatNotFound
import com.example.duochat.model.mapper.toMap
import com.example.duochat.model.mapper.toMessageDomain
import com.example.duochat.repository.MessageRemoteDataSource
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseMessageRemoteDataSource @Inject constructor(
    private val db: FirebaseFirestore
) : MessageRemoteDataSource {
    override suspend fun fetchMessages(chatId: Long): Result<List<Message>> = runCatching {
        val chatRef = chatRef(chatId) ?: throw ChatNotFound()
        chatRef.collection(MESSAGES)
            .orderBy(MESSAGE_ID)
            .get()
            .await()
            .documents
            .map {
                it.toMessageDomain()
            }
    }

    override suspend fun pushMessage(
        chatId: Long, senderId: Long, text: String
    ): Result<Message> = runCatching {
        val chatRef = chatRef(chatId) ?: throw ChatNotFound()

        val msgRef = chatRef.collection(MESSAGES)
            .document()
        val time = System.currentTimeMillis()

        db.runTransaction { tx ->
            val seq = (tx.get(
                chatRef
            ).getLong(MESSAGE_SEQUENCE) ?: DEFAULT_MESSAGE_SEQ) + 1

            tx.update(chatRef, MESSAGE_SEQUENCE, seq)

            val message = Message(
                id = seq,
                text = text,
                time = time,
                user = senderId,
                read = false
            )
            tx.set(
                msgRef, message.toMap()
            )

            message
        }.await()
    }

    override suspend fun pushReadStatus(
        chatId: Long, messageIds: List<Long>
    ): Result<Unit> = runCatching {
        if (messageIds.isEmpty()) return@runCatching

        val chatRef = chatRef(chatId) ?: throw ChatNotFound()

        messageIds.chunked(30).forEach { chunk ->
            val docs = chatRef.collection(MESSAGES)
                .whereIn(MESSAGE_ID, chunk)
                .get()
                .await()
                .documents

            val batch = db.batch()
            docs.forEach {
                batch.update(
                    it.reference, MESSAGE_READ, true
                )
            }
            batch.commit()
                .await()
        }
    }

    private suspend fun chatRef(chatId: Long): DocumentReference? =
        db.collection(CHATS)
            .whereEqualTo(CHAT_ID, chatId)
            .limit(DOCUMENT_LIMIT)
            .get()
            .await()
            .documents
            .firstOrNull()
            ?.reference

    private companion object {
        const val CHATS = "chats"
        const val MESSAGES = "messages"

        const val CHAT_ID = "id"
        const val MESSAGE_ID = "id"
        const val MESSAGE_SEQUENCE = "messageSeq"
        const val MESSAGE_READ = "read"

        const val DEFAULT_MESSAGE_SEQ = 0L

        const val DOCUMENT_LIMIT = 1L
    }
}
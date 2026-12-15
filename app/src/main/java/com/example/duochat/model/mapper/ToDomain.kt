package com.example.duochat.model.mapper

import com.example.duochat.model.domain.Chat
import com.example.duochat.model.domain.Message
import com.example.duochat.model.domain.User
import com.example.duochat.model.entity.ChatEntity
import com.example.duochat.model.entity.MessageEntity
import com.example.duochat.model.entity.UserEntity
import com.google.firebase.firestore.DocumentSnapshot

fun ChatEntity.toChatDomain(messages: List<Message>): Chat =
    Chat(
        id = id,
        meId = meId,
        otherId = otherId,
        messages = messages
    )

fun MessageEntity.toMessageDomain(): Message =
    Message(
        id = id,
        text = text,
        time = time,
        user = userId,
        read = read
    )

fun UserEntity.toUserDomain(): User =
    User(
        id = id,
        lastName = lastName,
        firstName = firstName,
        email = email,
        avatarUri = avatarUri
    )

fun DocumentSnapshot.toUserDomain(): User = User(
    id = getLong("id") ?: 0L,
    lastName = getString("lastName") ?: "",
    firstName = getString("firstName") ?: "",
    email = getString("email") ?: "",
    avatarUri = getString("avatarUri")
)

fun DocumentSnapshot.toChatDomain(messages: List<Message>, meId: Long): Chat {
    val users = (get("users") as? List<*>)
        ?.mapNotNull {
            (it as? Number)?.toLong()
        } ?: emptyList()

    val otherId = users.firstOrNull {
        it != meId
    }
        ?: 0L

    return Chat(
        id = getLong("id") ?: 0L,
        meId = meId,
        otherId = otherId,
        messages = messages
    )
}

fun DocumentSnapshot.toMessageDomain(): Message = Message(
    id = getLong("id") ?: 0L,
    text = getString("text") ?: "",
    time = getLong("time") ?: 0L,
    user = getLong("user") ?: 0L,
    read = getBoolean("read") ?: false
)
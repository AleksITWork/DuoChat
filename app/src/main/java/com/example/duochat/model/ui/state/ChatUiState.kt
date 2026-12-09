package com.example.duochat.model.ui.state

import com.example.duochat.model.domain.Chat
import com.example.duochat.model.domain.User

data class ChatUiState(
    val chat: Chat? = null,
    val user: User? = null,
    val message: String = "",
    val loading: Boolean = false,
    val sending: Boolean = false,
    val error: String? = null
)
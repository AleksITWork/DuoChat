package com.example.duochat.model.ui.state

import com.example.duochat.model.domain.ChatWithInterlocutor

data class ChatListUiState(
    val chats: List<ChatWithInterlocutor> = emptyList(),
    val loading: Boolean = false,
    val navigateToSearch: Boolean = false,
    val error: String? = null
)
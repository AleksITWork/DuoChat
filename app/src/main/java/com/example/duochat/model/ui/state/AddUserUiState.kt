package com.example.duochat.model.ui.state

import com.example.duochat.model.domain.User

data class AddUserUiState(
    val searchQuery: String = "",
    val users: List<User> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val chatId: Long? = null
)
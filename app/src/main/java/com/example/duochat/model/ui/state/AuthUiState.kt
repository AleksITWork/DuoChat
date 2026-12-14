package com.example.duochat.model.ui.state

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val checkingSession: Boolean = true,
    val error: String? = null,
    val navigateToChatList: Boolean = false,
    val navigateToRegister: Boolean = false
)
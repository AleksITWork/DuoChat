package com.example.duochat.model.ui.state

data class RegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val navigateToChatList: Boolean = false,
    val navigateToLogin: Boolean = false
)
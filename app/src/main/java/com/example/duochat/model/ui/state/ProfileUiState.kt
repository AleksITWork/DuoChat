package com.example.duochat.model.ui.state

import com.example.duochat.model.domain.User

data class ProfileUiState(
    val user: User? = null,
    val loading: Boolean = false,
    val navigateToExit: Boolean = false,
    val navigateToEdit: Boolean = false,
    val error: String? = null
)
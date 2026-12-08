package com.example.duochat.model.ui.state

import com.example.duochat.model.domain.User

data class CheckOtherProfileUiState(
    val user: User? = null,
    val loading: Boolean = false,
    val error: String? = null
)

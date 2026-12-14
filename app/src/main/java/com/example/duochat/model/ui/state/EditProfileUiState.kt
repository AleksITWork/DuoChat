package com.example.duochat.model.ui.state

import android.net.Uri
import com.example.duochat.model.domain.User

data class EditProfileUiState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val user: User? = null,
    val selectedImageUri: Uri? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val isSaved: Boolean = false,
    val isInitialize: Boolean = false
)

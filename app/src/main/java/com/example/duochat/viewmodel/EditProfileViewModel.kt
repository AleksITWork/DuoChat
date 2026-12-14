package com.example.duochat.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duochat.model.ui.state.EditProfileUiState
import com.example.duochat.repository.UserRepository
import com.example.duochat.util.validateOnBlank
import com.example.duochat.util.validateOnEmail
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            userRepository.observeCurrentUser()
                .catch { exception ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = exception.message ?: "Ошибка загрузки данных профиля"
                        )
                    }
                }
                .collect { user ->
                    if (user == null) return@collect

                    _uiState.update { state ->
                        if (!state.isInitialize) {
                            state.copy(
                                user = user,
                                firstName = user.firstName,
                                lastName = user.lastName,
                                email = user.email,
                                loading = false,
                                isInitialize = true
                            )
                        } else {
                            state.copy(user = user)
                        }
                    }
                }
        }
    }

    fun onFirstNameChanged(name: String) {
        _uiState.update {
            it.copy(
                firstName = name,
                error = null
            )
        }
    }

    fun onLastNameChanged(name: String) {
        _uiState.update {
            it.copy(
                lastName = name,
                error = null
            )
        }
    }

    fun onEmailChanged(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                error = null
            )
        }
    }

    fun onImageSelected(uri: Uri) {
        _uiState.update {
            it.copy(
                selectedImageUri = uri,
                error = null
            )
        }
    }

    fun onSave() {
        val state = _uiState.value
        val lastName = state.lastName
        val firstName = state.firstName
        val email = state.email
        val avatarUri = state.selectedImageUri

        var isValidated = validateOnBlank(
            lastName, firstName, email
        )

        // Валидация
        if (!isValidated) {
            _uiState.update {
                it.copy(
                    error = "Заполните все поля!"
                )
            }
            return
        }

        isValidated = validateOnEmail(
            email = email
        )

        if (!isValidated) {
            _uiState.update {
                it.copy(
                    error = "Email-адрес не корректен!"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = true,
                    error = null
                )
            }

            userRepository.updateProfile(
                lastName = lastName,
                firstName = firstName,
                email = email,
                avatarUri = avatarUri
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        loading = false,
                        isSaved = true,
                        selectedImageUri = null
                    )
                }
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        loading = false,
                        error = exception.message ?: "Ошибка сохранения"
                    )
                }
            }
        }
    }

    fun onSavedHandled() {
        _uiState.update {
            it.copy(
                isSaved = false
            )
        }
    }
}
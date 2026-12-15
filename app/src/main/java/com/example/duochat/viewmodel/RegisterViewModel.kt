package com.example.duochat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duochat.model.ui.state.RegisterUiState
import com.example.duochat.repository.AuthRepository
import com.example.duochat.repository.UserRepository
import com.example.duochat.util.validateOnBlank
import com.example.duochat.util.validateOnEmail
import com.example.duochat.util.validateOnPassword
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onLastNameChanged(lastName: String) {
        _uiState.update {
            it.copy(
                lastName = lastName,
                error = null
            )
        }
    }

    fun onFirstNameChanged(firstName: String) {
        _uiState.update {
            it.copy(
                firstName = firstName,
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

    fun onPasswordChanged(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                error = null
            )
        }
    }

    fun onRegister() {
        val state = _uiState.value
        val loading = state.loading

        if (loading) return

        val lastName: String = state.lastName
        val firstName: String = state.firstName
        val email: String = state.email
        val password: String = state.password

        var isValidated = validateOnBlank(
            lastName, firstName, email, password
        )

        if (!isValidated) {
            _uiState.update {
                it.copy(
                    error = "Заполните все поля"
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

        isValidated = validateOnPassword(
            password = password
        )

        if (!isValidated) {
            _uiState.update {
                it.copy(
                    error = "Пароль не корректен!"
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

            authRepository.register(
                email = email,
                password = password
            )
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = exception.message ?: "Ошибка регистрации"
                        )
                    }
                }
                .onSuccess {
                    userRepository.createProfile(
                        firstName = firstName,
                        lastName = lastName,
                        email = email,
                        avatarUri = null
                    )
                        .onSuccess {
                            _uiState.update {
                                it.copy(
                                    loading = false,
                                    navigateToChatList = true
                                )
                            }
                        }
                        .onFailure { exception ->
                            authRepository.logout()
                            _uiState.update {
                                it.copy(
                                    loading = false,
                                    error = exception.message ?: "Ошибка создания профиля"
                                )
                            }
                        }
                }
        }
    }

    fun onLogin() {
        _uiState.update {
            it.copy(
                navigateToLogin = true
            )
        }
    }

    fun onRegisterHandled() {
        _uiState.update {
            it.copy(
                navigateToChatList = false
            )
        }
    }

    fun onLoginHandled() {
        _uiState.update {
            it.copy(
                navigateToLogin = false
            )
        }
    }
}
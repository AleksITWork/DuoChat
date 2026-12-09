package com.example.duochat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duochat.model.ui.state.AuthUiState
import com.example.duochat.repository.AuthRepository
import com.example.duochat.repository.SessionRepository
import com.example.duochat.util.validateOnBlank
import com.example.duochat.util.validateOnEmail
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            if (sessionRepository.hasUid()) {
                _uiState.update {
                    it.copy(
                        checkingSession = false,
                        navigateToChatList = true
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        checkingSession = false
                    )
                }
            }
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

    fun onLogin() {
        val state = _uiState.value
        val email = state.email
        val password = state.password

        var isValidate = validateOnBlank(
            email, password
        )

        if (!isValidate) {
            _uiState.update {
                it.copy(
                    error = "Заполните все поля!"
                )
            }
            return
        }

        isValidate = validateOnEmail(
            email = email
        )

        if (!isValidate) {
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

            authRepository.login(
                email = state.email,
                password = state.password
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
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = exception.message ?: "Ошибка авторизации"
                        )
                    }
                }
        }
    }

    fun onRegister() {
        _uiState.update {
            it.copy(
                navigateToRegister = true
            )
        }
    }

    fun onLoginHandled() {
        _uiState.update {
            it.copy(
                navigateToChatList = false
            )
        }
    }

    fun onRegisterHandled() {
        _uiState.update {
            it.copy(
                navigateToRegister = false
            )
        }
    }
}
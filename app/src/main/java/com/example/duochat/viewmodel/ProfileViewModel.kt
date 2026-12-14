package com.example.duochat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duochat.model.ui.state.ProfileUiState
import com.example.duochat.repository.AuthRepository
import com.example.duochat.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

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
                            error = exception.message ?: "Ошибка загрузки профиля"
                        )
                    }
                }
                .collect { user ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            user = user
                        )
                    }
                }
        }
    }

    fun onEdit() {
        _uiState.update {
            it.copy(
                navigateToEdit = true
            )
        }
    }

    fun onExit() {
        viewModelScope.launch {
            authRepository.logout()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            navigateToExit = true
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            error = exception.message ?: "Ошибка выхода"
                        )
                    }
                }
        }
    }

    fun onEditHandled() {
        _uiState.update {
            it.copy(
                navigateToEdit = false
            )
        }
    }

    fun onExitHandled() {
        _uiState.update {
            it.copy(
                navigateToExit = false
            )
        }
    }
}
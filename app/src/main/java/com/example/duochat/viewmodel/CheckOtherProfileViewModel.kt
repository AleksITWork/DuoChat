package com.example.duochat.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duochat.model.ui.state.CheckOtherProfileUiState
import com.example.duochat.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CheckOtherProfileViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val userRepository: UserRepository
) : ViewModel() {

    private val userId: Long = savedStateHandle.get<Long>("userId") ?: 1L

    private val _uiState = MutableStateFlow(CheckOtherProfileUiState())
    val uiState: StateFlow<CheckOtherProfileUiState> = _uiState.asStateFlow()

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = true
                )
            }

            userRepository.getUserById(userId)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            user = user
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = exception.message ?: "Ошибка загрузки пользователя"
                        )
                    }
                }
        }
    }
}
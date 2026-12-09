package com.example.duochat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duochat.model.domain.toUi
import com.example.duochat.model.ui.state.AddUserUiState
import com.example.duochat.repository.ChatRepository
import com.example.duochat.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AddUserViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddUserUiState())
    val uiState: StateFlow<AddUserUiState> = _uiState.asStateFlow()

    init {
        loadUsers("")
    }

    private fun loadUsers(query: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = true
                )
        }

            try {
                val allUsers = userRepository
                    .searchUsers(query = query)
                    .getOrThrow()

                _uiState.update {
                    it.copy(
                        loading = false,
                        users = allUsers
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        loading = false,
                        error = e.message ?: "Ошибка поиска пользователей"
                    )
                }
            }
        }
    }

    fun onSearchChanged(search: String) {
        _uiState.update {
            it.copy(
                searchQuery = search
            )
        }
        loadUsers(search)
    }

    fun onClick(userId: Long) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = true
                )
            }
            try {
               val chatId = chatRepository
                   .createChatWithUser(userId)
                   .getOrThrow()

                _uiState.update {
                    it.copy(
                        loading = false,
                        chatId = chatId
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        loading = false,
                        error = e.message ?: "Ошибка создания чата"
                    )
                }
            }
        }
    }

    fun onOpenChatHandled() {
        _uiState.update {
            it.copy(
                chatId = null
            )
        }
    }
}
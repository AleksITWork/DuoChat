package com.example.duochat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duochat.model.ui.state.ChatListUiState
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
class ChatListViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ChatListUiState())
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()

    init {
        loadChats()
    }

    private fun loadChats() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = true
                )
            }
            userRepository.getCurrentUser()
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = exception.message ?: "Пользователь не авторизован"
                        )
                    }
                }
                .onSuccess { me ->
                    chatRepository.getChatsWithInterlocutors(
                        userId = me.id
                    )
                        .onSuccess { chats ->
                            _uiState.update {
                                it.copy(
                                    loading = false,
                                    chats = chats
                                )
                            }
                        }
                        .onFailure { exception ->
                            _uiState.update {
                                it.copy(
                                    loading = false,
                                    error = exception.message ?: "Ошибка загрузки чатов"
                                )
                            }
                        }
                }
        }
    }

    fun onRefresh() {
        loadChats()
    }

    fun onSearch() {
        _uiState.update {
            it.copy(
                navigateToSearch = true
            )
        }
    }

    fun onSearchHandled() {
        _uiState.update {
            it.copy(
                navigateToSearch = false
            )
        }
    }
}
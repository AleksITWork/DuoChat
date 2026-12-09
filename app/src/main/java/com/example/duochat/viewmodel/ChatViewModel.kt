package com.example.duochat.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duochat.model.ui.state.ChatUiState
import com.example.duochat.repository.ChatRepository
import com.example.duochat.repository.MessageRepository
import com.example.duochat.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ChatViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val chatRepository: ChatRepository,
    private val messageRepository: MessageRepository,
    private val userRepository: UserRepository
): ViewModel() {
    private val chatId: Long = savedStateHandle.get<Long>("chatId") ?: 1L

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        loadChat()
    }

    private fun loadChat() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = true
                )
            }

            chatRepository.getChatWithInterlocutorById(chatId)
                .onSuccess { chatWithInterlocutor ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            chat = chatWithInterlocutor.chat,
                            user = chatWithInterlocutor.interlocutor
                        )
                    }
                    markMessagesAsRead()
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = exception.message ?: "Ошибка загрузки чата"
                        )
                    }
                }
        }
    }

    private suspend fun markMessagesAsRead() {
        val state = _uiState.value
        val chat = state.chat ?: return

        val currentUserId = userRepository.getCurrentUser()
            .getOrNull()?.id ?: return

        val unreadIds = chat.messages
            .filter {
                it.userId != currentUserId
                        && !it.read
            }
            .map {
                it.id
            }

        if (unreadIds.isEmpty()) return

        messageRepository.markAsRead(chatId, unreadIds)
            .onSuccess {
                _uiState.update { currentState ->
                    val updatedMessages = currentState.chat
                        ?.messages
                        ?.map { msg ->
                            if (msg.id in unreadIds) {
                                msg.copy(
                                    read = true
                                )
                            } else {
                                msg
                            }
                        } ?: emptyList()
                    currentState.copy(
                        chat = currentState.chat
                            ?.copy(
                                messages = updatedMessages
                            )
                    )
                }
            }
    }

    fun onMessageChanged(text: String) {
        _uiState.update {
            it.copy(
                message = text
            )
        }
    }

    fun onSendMessage() {
        val state = _uiState.value
        val text = state.message.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sending = true
                )
            }

            messageRepository.sendMessage(chatId, text)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            message = "",
                            sending = false
                        )
                    }
                    loadChat()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            sending = false,
                            error = e.message ?: "Ошибка отправки сообщения"
                        )
                    }
                }
        }
    }
}
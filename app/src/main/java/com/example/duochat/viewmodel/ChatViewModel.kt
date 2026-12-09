package com.example.duochat.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duochat.model.ui.state.ChatUiState
import com.example.duochat.repository.ChatRepository
import com.example.duochat.repository.MessageRepository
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
    private val messageRepository: MessageRepository
): ViewModel() {
    private val chatId: Long = savedStateHandle.get<Long>("chatId") ?: 1L

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        loadChat()
    }

    private fun loadChat() {
        _uiState.update {
            it.copy(
                loading = true
            )
        }

        viewModelScope.launch {
            chatRepository.getChatWithInterlocutorById(chatId)
                .onSuccess { chatWithInterlocutor ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            chat = chatWithInterlocutor.chat,
                            user = chatWithInterlocutor.interlocutor
                        )
                    }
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
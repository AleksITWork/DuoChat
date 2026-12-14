package com.example.duochat.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duochat.model.domain.Message
import com.example.duochat.model.ui.state.ChatUiState
import com.example.duochat.repository.ChatRepository
import com.example.duochat.repository.MessageRepository
import com.example.duochat.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flowOn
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

    private val markedAsRead = mutableSetOf<Long>()
    private var myId: Long? = null

    init {
        loadChat()
    }

    fun onMessageChanged(text: String) {
        _uiState.update {
            it.copy(
                message = text
            )
        }
    }

    fun onSendMessage() {
        val text = _uiState.value.message.trim()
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
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            sending = false,
                            error = exception.message ?: "Ошибка отправки"
                        )
                    }
                }
        }
    }

    private fun loadChat() {
        viewModelScope.launch {
            myId = userRepository
                .getCurrentUser()
                .getOrNull()?.id

            chatRepository.observeChatWithInterlocutor(chatId)
                .catch { exception ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = exception.message ?: "Ошибка загрузки чата"
                        )
                    }
                }
                .collect { aggregate ->
                    if (aggregate == null) {
                        _uiState.update {
                            it.copy(
                                loading = false,
                                error = "Чат не найден"
                            )
                        }
                        return@collect
                    }

                    val sortedChat = aggregate.chat.copy(
                        messages = aggregate.chat.messages.sortedByDescending {
                            it.time
                        }
                    )

                    _uiState.update {
                        it.copy(
                            loading = false,
                            chat = sortedChat,
                            user = aggregate.interlocutor
                        )
                    }
                    markUnreadAsRead(sortedChat.messages)
                }
        }
    }

    private suspend fun markUnreadAsRead(messages: List<Message>) {
        val me = myId ?: return

        val toMark = messages
            .filter {
                it.userId != me
                        && !it.read
                        && it.id !in markedAsRead
            }
            .map {
                it.id
            }
        if (toMark.isEmpty()) return

        markedAsRead += toMark
        messageRepository.markAsRead(chatId, toMark)
    }
}
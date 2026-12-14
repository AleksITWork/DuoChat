package com.example.duochat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duochat.model.ui.state.AddUserUiState
import com.example.duochat.repository.ChatRepository
import com.example.duochat.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class AddUserViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")

    private val _uiState = MutableStateFlow(AddUserUiState())
    val uiState: StateFlow<AddUserUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun loadUsers() {
        viewModelScope.launch {
            _searchQuery
                .debounce(300.milliseconds)
                .flatMapLatest {
                    query -> userRepository.observeSearch(query.toLong())
                }
                .catch { exception ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = exception.message ?: "Ошибка поиска"
                        )
                    }
                }
                .collect { users ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            users = users
                        )
                    }
                }
        }
    }

    fun onSearchChanged(search: String) {
        _searchQuery.value = search
        _uiState.update {
            it.copy(
                searchQuery = search,
                loading = true
            )
        }
        loadUsers()
    }

    fun onClick(userId: Long) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = true
                )
            }
            chatRepository.createChatWithUser(userId)
                .onSuccess { chatId ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            chatId = chatId
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = exception.message ?: "Ошибка создания чата"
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
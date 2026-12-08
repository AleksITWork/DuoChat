package com.example.duochat.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duochat.R
import com.example.duochat.model.domain.toUi
import com.example.duochat.template.UnifiedBackButton
import com.example.duochat.template.UnifiedIndicator
import com.example.duochat.template.UnifiedNewChat
import com.example.duochat.template.UnifiedTextBox
import com.example.duochat.ui.theme.spacingMedium
import com.example.duochat.viewmodel.AddUserViewModel

@Composable
fun AddUserScreen(
    viewModel: AddUserViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onOpenChat: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.chatId) {
        uiState.chatId?.let { chatId ->
            viewModel.onOpenChatHandled()
            onOpenChat(chatId)
        }
    }

    val userTextPlaceholder = stringResource(
        id = R.string.user_enter_placeholder
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                spacingMedium
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UnifiedBackButton(
                onBack = onBack
            )

            Box(
                modifier = Modifier
                    .weight(1f)
            ) {
                UnifiedTextBox(
                    value =  uiState.searchQuery,
                    onValueChanged = viewModel::onSearchChanged,
                    placeholder = userTextPlaceholder,
                    maxLines = 1,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )
            }
        }

        if (uiState.loading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                UnifiedIndicator()
            }
            return
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            items(uiState.users, key = {
                it.id
            }) { user ->
                val userUi = user.toUi()

                UnifiedNewChat(
                    fullName = userUi.fullName,
                    uri = userUi.avatarUri,
                    userId = userUi.id,
                    onClick = {
                        viewModel.onClick(userUi.id)
                    }
                )
            }
        }
    }
}
package com.example.duochat.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duochat.R
import com.example.duochat.model.domain.toListItemUi
import com.example.duochat.model.domain.toUi
import com.example.duochat.template.UnifiedChatItem
import com.example.duochat.template.UnifiedIconButton
import com.example.duochat.template.UnifiedIndicator
import com.example.duochat.template.UnifiedLogo
import com.example.duochat.template.UnifiedTextWithCard
import com.example.duochat.ui.theme.iconButtonSizeMedium
import com.example.duochat.ui.theme.radiusMedium
import com.example.duochat.ui.theme.spacingMedium
import com.example.duochat.ui.theme.spacingSmall
import com.example.duochat.viewmodel.ChatListViewModel

@Composable
fun ChatListScreen(
    viewModel: ChatListViewModel = hiltViewModel(),
    onSearch: () -> Unit,
    onOpenChat: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Перезагрузка экрана при каждом возвращении
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onRefresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(uiState.navigateToSearch) {
        if (uiState.navigateToSearch) {
            viewModel.onSearchHandled()
            onSearch()
        }
    }

    val searchButtonContentDescription = stringResource(
        id = R.string.search_button_content_description
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                spacingMedium
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    spacingMedium
                ),
            shape = RoundedCornerShape(
                radiusMedium
            ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        spacingSmall
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                UnifiedLogo()

                UnifiedIconButton(
                    onClick = viewModel::onSearch,
                    buttonSize = iconButtonSizeMedium,
                    imageVector = Icons.Default.Search,
                    contentDescription = searchButtonContentDescription
                )
            }
        }

        Spacer(
            modifier = Modifier
                .height(
                    spacingMedium
                )
        )

        if (uiState.loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                UnifiedIndicator()
            }
            return
        }

        if (uiState.chats.isEmpty()) {
            UnifiedTextWithCard(
                text = stringResource(
                    id = R.string.no_chats_found
                ),
                onClick = null
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                items(
                    items = uiState.chats,
                    key = {
                        it.chat.id
                    }) { chatWithInterlocutor ->
                    UnifiedChatItem(
                        uri = chatWithInterlocutor.interlocutor.avatarUri,
                        fullName = chatWithInterlocutor.interlocutor.toUi().fullName,
                        lastMessageText = chatWithInterlocutor.toListItemUi().lastMessageText,
                        countNewMessages = chatWithInterlocutor.toListItemUi().unreadCount,
                        onClick = {
                            onOpenChat(chatWithInterlocutor.chat.id)
                        }
                    )
                }
            }
        }
    }
}
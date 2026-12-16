package com.example.duochat.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duochat.R
import com.example.duochat.model.mapper.toUi
import com.example.duochat.template.UnifiedAvatar
import com.example.duochat.template.UnifiedBackButton
import com.example.duochat.template.UnifiedIconButton
import com.example.duochat.template.UnifiedIndicator
import com.example.duochat.template.UnifiedMessage
import com.example.duochat.template.UnifiedTextBox
import com.example.duochat.template.UnifiedTextWithCard
import com.example.duochat.ui.theme.avatarSizeMedium
import com.example.duochat.ui.theme.iconButtonSizeMedium
import com.example.duochat.ui.theme.spacingMedium
import com.example.duochat.ui.theme.spacingSmall
import com.example.duochat.viewmodel.ChatViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onOpenProfile: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    val chat = uiState.chat
    val user = uiState.user?.toUi()

    if (chat == null || user == null) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            UnifiedIndicator()
        }
        return
    }

    val sendButtonContentDescription = stringResource(
        id = R.string.send_button_content_description
    )

    val messageTextPlaceholder = stringResource(
        id = R.string.message_enter_placeholder
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    paddingValues = innerPadding
                )
                .padding(
                    spacingMedium
                ),
            contentAlignment = Alignment.TopStart
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                if (chat.messages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        UnifiedTextWithCard(
                            text = stringResource(
                                id = R.string.no_messages_found
                            ),
                            onClick = null
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        state = listState,
                        reverseLayout = true,
                        contentPadding = PaddingValues(
                            horizontal = spacingMedium,
                            vertical = spacingSmall
                        )
                    ) {
                        items(
                            items = chat.messages,
                            key = {
                                it.id
                            }
                        ) { message ->
                            val messageUi = message.toUi(
                                currentUserId = chat.meId
                            )

                            UnifiedMessage(
                                messageText = messageUi.text,
                                time = messageUi.time,
                                messageOwner = messageUi.owner,
                                isRead = messageUi.read
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        UnifiedTextBox(
                            value = uiState.message,
                            onValueChanged = viewModel::onMessageChanged,
                            placeholder = messageTextPlaceholder,
                            maxLines = 50
                        )
                    }

                    UnifiedIconButton(
                        onClick = viewModel::onSendMessage,
                        buttonSize = iconButtonSizeMedium,
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = sendButtonContentDescription,
                        enabled = uiState.message.isNotBlank() && !uiState.sending
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UnifiedBackButton(
                    onBack = onBack
                )

                UnifiedAvatar(
                    fullName = user.fullName,
                    uri = user.avatarUri,
                    size = avatarSizeMedium
                )

                Spacer(
                    modifier = Modifier
                        .width(
                            spacingSmall
                        )
                        .weight(1f)
                )

                UnifiedTextWithCard(
                    text = user.fullName,
                    onClick = {
                        onOpenProfile(user.id)
                    }
                )
            }
        }
    }
}
package com.example.duochat.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duochat.R
import com.example.duochat.model.domain.toUi
import com.example.duochat.template.UnifiedIconTextButton
import com.example.duochat.template.UnifiedIndicator
import com.example.duochat.template.UnifiedProfileCard
import com.example.duochat.ui.theme.spacingMedium
import com.example.duochat.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onEdit: () -> Unit,
    onExit: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.navigateToEdit) {
        if (uiState.navigateToEdit) {
            viewModel.onEditHandled()
            onEdit()
        }
    }

    LaunchedEffect(uiState.navigateToExit) {
        if (uiState.navigateToExit) {
            viewModel.onExitHandled()
            onExit()
        }
    }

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

    val user = uiState.user?.toUi() ?: return

    val editProfileButtonText = stringResource(
        id = R.string.edit_profile_button_text,
    )
    val exitAccountButtonText = stringResource(
        id = R.string.exit_account_button_text
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                spacingMedium
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceAround
    ) {
        UnifiedProfileCard(
            fullName = user.fullName,
            uri = user.avatarUri,
            userId = user.id,
            email = user.email
        )

        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            UnifiedIconTextButton(
                onClick = viewModel::onEdit,
                contentColor = MaterialTheme.colorScheme.primary,
                imageVector = Icons.Default.Create,
                buttonText = editProfileButtonText
            )

            UnifiedIconTextButton(
                onClick = viewModel::onExit,
                contentColor = MaterialTheme.colorScheme.error,
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                buttonText = exitAccountButtonText
            )
        }
    }
}
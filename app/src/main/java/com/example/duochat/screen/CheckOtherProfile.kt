package com.example.duochat.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duochat.model.domain.toUi
import com.example.duochat.template.UnifiedBackButton
import com.example.duochat.template.UnifiedErrorText
import com.example.duochat.template.UnifiedIndicator
import com.example.duochat.template.UnifiedProfileCard
import com.example.duochat.ui.theme.spacingMedium
import com.example.duochat.viewmodel.CheckOtherProfileViewModel

@Composable
fun CheckOtherProfile(
    viewModel: CheckOtherProfileViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        spacingMedium
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                UnifiedBackButton(
                    onBack = onBack
                )
            }
        }
    ) { innerPadding ->
        if (uiState.loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                UnifiedIndicator()
            }
            return@Scaffold
        }

        uiState.error?.let { error ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                UnifiedErrorText(error = error)
            }
            return@Scaffold
        }

        val user = uiState.user?.toUi() ?: return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    paddingValues = innerPadding
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            UnifiedProfileCard(
                fullName = user.fullName,
                uri = user.avatarUri,
                userId = user.id,
                email = user.email
            )
        }
    }
}
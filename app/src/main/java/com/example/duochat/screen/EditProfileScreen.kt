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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Scaffold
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
import com.example.duochat.template.UnifiedAuthButton
import com.example.duochat.template.UnifiedAvatar
import com.example.duochat.template.UnifiedBackButton
import com.example.duochat.template.UnifiedErrorText
import com.example.duochat.template.UnifiedIndicator
import com.example.duochat.template.UnifiedOutlinedTextField
import com.example.duochat.template.UnifiedUserFullNameText
import com.example.duochat.ui.theme.avatarSizeLarge
import com.example.duochat.ui.theme.spacingLarge
import com.example.duochat.ui.theme.spacingSmall
import com.example.duochat.viewmodel.EditProfileViewModel

@Composable
fun EditProfileScreen(
    viewModel: EditProfileViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            viewModel.onSavedHandled()
            onSaved()
        }
    }

    val lastNameLabelText = stringResource(
        id = R.string.last_name_placeholder
    )
    val lastNamePlaceholderText = stringResource(
        id = R.string.last_name_enter_placeholder
    )

    val firstNameLabelText = stringResource(
        id = R.string.first_name_placeholder
    )
    val firstNamePlaceholderText = stringResource(
        id = R.string.first_name_enter_placeholder
    )

    val emailLabelText = stringResource(
        id = R.string.email_placeholder
    )
    val emailPlaceholderText = stringResource(
        id = R.string.email_enter_placeholder
    )

    val applyEditAccountButtonText = stringResource(
        id = R.string.apply_edit_profile_button_text
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                UnifiedBackButton(
                    onBack = onBack
                )
            }
        }
    ) { innerPadding ->
        if (!uiState.isInitialize) {
            Scaffold { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    UnifiedIndicator()
                }
            }
            return@Scaffold
        }

        val user = uiState.user ?: return@Scaffold
        val userUi = user.toUi()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    paddingValues = innerPadding
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            UnifiedAvatar(
                fullName = userUi.fullName,
                uri = userUi.avatarUri,
                size = avatarSizeLarge
            )

            Spacer(
                modifier = Modifier
                    .height(
                        spacingSmall
                    )
            )

            UnifiedUserFullNameText(
                null,
                "ID = ${userUi.id}"
            )

            Spacer(
                modifier = Modifier
                    .height(
                        spacingLarge
                    )
            )

            UnifiedOutlinedTextField(
                value = uiState.lastName,
                onValueChanged = viewModel::onLastNameChanged,
                labelText = lastNameLabelText,
                placeholderText = lastNamePlaceholderText,
                leadingIcon = Icons.Default.AccountBox,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.PersonName
                )
            )

            Spacer(
                modifier = Modifier
                    .height(
                        spacingSmall
                    )
            )

            UnifiedOutlinedTextField(
                value = uiState.firstName,
                onValueChanged = viewModel::onFirstNameChanged,
                labelText = firstNameLabelText,
                placeholderText = firstNamePlaceholderText,
                leadingIcon = Icons.Default.AccountBox,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.PersonName
                )
            )

            Spacer(
                modifier = Modifier
                    .height(
                        spacingSmall
                    )
            )

            UnifiedOutlinedTextField(
                value = uiState.email,
                onValueChanged = viewModel::onEmailChanged,
                labelText = emailLabelText,
                placeholderText = emailPlaceholderText,
                leadingIcon = Icons.Default.Email,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                )
            )

            uiState.error?.let { error ->
                Spacer(modifier = Modifier
                    .height(
                        spacingSmall
                    )
                )
                UnifiedErrorText(error = error)
            }

            Spacer(
                modifier = Modifier
                    .height(
                        spacingLarge
                    )
            )

            UnifiedAuthButton(
                onClick = viewModel::onSave,
                loading = uiState.loading,
                buttonText = applyEditAccountButtonText
            )
        }
    }
}
package com.example.duochat.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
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
import com.example.duochat.template.UnifiedIconButton
import com.example.duochat.template.UnifiedIndicator
import com.example.duochat.template.UnifiedOutlinedTextField
import com.example.duochat.template.UnifiedTextWithCard
import com.example.duochat.ui.theme.avatarSizeLarge
import com.example.duochat.ui.theme.iconButtonSizeMedium
import com.example.duochat.ui.theme.spacingLarge
import com.example.duochat.ui.theme.spacingSmall
import com.example.duochat.viewmodel.EditProfileViewModel

@Composable
fun EditProfileScreen(
    viewModel: EditProfileViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            viewModel.onSavedHandled()
            onSave()
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.onImageSelected(it)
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
            Box(
                modifier = Modifier
                    .size(avatarSizeLarge),
                contentAlignment = Alignment.BottomEnd
            ) {
                val uri = uiState.selectedImageUri?.toString() ?: user.avatarUri

                UnifiedAvatar(
                    fullName = user.fullName,
                    uri = uri,
                    size = avatarSizeLarge
                )

                UnifiedIconButton(
                    onClick = {
                        imagePickerLauncher.launch("image/*")
                    },
                    buttonSize = iconButtonSizeMedium,
                    imageVector = Icons.Default.Add,
                    contentDescription = "Выбрать фото"
                )
            }

            Spacer(
                modifier = Modifier
                    .height(
                        spacingSmall
                    )
            )

            UnifiedTextWithCard(
                text = "ID = ${user.id}",
                onClick = null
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
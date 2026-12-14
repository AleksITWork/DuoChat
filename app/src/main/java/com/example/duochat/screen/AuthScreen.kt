package com.example.duochat.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.duochat.R
import com.example.duochat.template.UnifiedAuthButton
import com.example.duochat.template.UnifiedErrorText
import com.example.duochat.template.UnifiedIndicator
import com.example.duochat.template.UnifiedLogo
import com.example.duochat.template.UnifiedNavigationButton
import com.example.duochat.template.UnifiedOutlinedTextField
import com.example.duochat.ui.theme.spacingExtraLarge
import com.example.duochat.ui.theme.spacingMedium
import com.example.duochat.ui.theme.spacingSmall
import com.example.duochat.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = hiltViewModel(),
    onLogin: () -> Unit,
    onRegister: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.checkingSession) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            UnifiedIndicator()
        }
        return
    }

    LaunchedEffect(uiState.navigateToChatList) {
        if (uiState.navigateToChatList) {
            viewModel.onLoginHandled()
            onLogin()
        }
    }

    LaunchedEffect(uiState.navigateToRegister) {
        if (uiState.navigateToRegister) {
            viewModel.onRegisterHandled()
            onRegister()
        }
    }

    val emailLabelText = stringResource(
        id = R.string.email_placeholder
    )
    val emailPlaceholder = stringResource(
        id = R.string.email_enter_placeholder
    )

    val passwordLabelText = stringResource(
        id = R.string.password_placeholder
    )
    val passwordPlaceholder = stringResource(
        id = R.string.password_enter_placeholder
    )

    val loginButtonText = stringResource(
        id = R.string.login_main_text_button
    )
    val registerButtonText = stringResource(
        id = R.string.register_second_text_button
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    paddingValues = innerPadding
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        spacingMedium
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                UnifiedLogo()

                Spacer(
                    modifier = Modifier
                        .height(
                            spacingExtraLarge
                        )
                )

                UnifiedOutlinedTextField(
                    value = uiState.email,
                    onValueChanged = viewModel::onEmailChanged,
                    labelText = emailLabelText,
                    placeholderText = emailPlaceholder,
                    leadingIcon = Icons.Default.MailOutline,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    )
                )

                Spacer(
                    modifier = Modifier
                        .height(
                            spacingSmall
                        )
                )

                UnifiedOutlinedTextField(
                    value = uiState.password,
                    onValueChanged = viewModel::onPasswordChanged,
                    labelText = passwordLabelText,
                    placeholderText = passwordPlaceholder,
                    leadingIcon = Icons.Default.Lock,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    visualTransformation = PasswordVisualTransformation()
                )

                uiState.error?.let { error ->
                    Spacer(
                        modifier = Modifier
                            .height(
                                spacingSmall
                            )
                    )

                    UnifiedErrorText(
                        error = error
                    )
                }

                Spacer(
                    modifier = Modifier
                        .height(
                            spacingExtraLarge
                        )
                )

                UnifiedAuthButton(
                    onClick = viewModel::onLogin,
                    loading = uiState.loading,
                    buttonText = loginButtonText
                )

                Spacer(
                    modifier = Modifier
                        .height(
                            spacingSmall
                        )
                )

                UnifiedNavigationButton(
                    onClick = viewModel::onRegister,
                    buttonText = registerButtonText
                )
            }
        }
    }
}
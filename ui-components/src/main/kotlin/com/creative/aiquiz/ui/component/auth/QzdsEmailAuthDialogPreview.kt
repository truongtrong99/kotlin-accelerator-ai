package com.creative.aiquiz.ui.component.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.launcher.UniversalBackground
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Preview
@Composable
private fun QzdsEmailAuthDialogSignInPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        QzdsEmailAuthDialog(
            uiState = QzdsEmailAuthUiState(mode = EmailAuthMode.SIGN_IN),
            hazeState = haze,
            onSignIn = { _, _ -> },
            onSignUp = { _, _, _ -> },
            onForgotPassword = {},
            onVerifyOtp = { _, _ -> },
            onResetPassword = { _, _, _ -> },
            onModeChange = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
private fun QzdsEmailAuthDialogSignUpPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        QzdsEmailAuthDialog(
            uiState = QzdsEmailAuthUiState(mode = EmailAuthMode.SIGN_UP),
            hazeState = haze,
            onSignIn = { _, _ -> },
            onSignUp = { _, _, _ -> },
            onForgotPassword = {},
            onVerifyOtp = { _, _ -> },
            onResetPassword = { _, _, _ -> },
            onModeChange = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
private fun QzdsEmailAuthDialogForgotPasswordPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        QzdsEmailAuthDialog(
            uiState = QzdsEmailAuthUiState(mode = EmailAuthMode.FORGOT_PASSWORD),
            hazeState = haze,
            onSignIn = { _, _ -> },
            onSignUp = { _, _, _ -> },
            onForgotPassword = {},
            onVerifyOtp = { _, _ -> },
            onResetPassword = { _, _, _ -> },
            onModeChange = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
private fun QzdsEmailAuthDialogErrorPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        QzdsEmailAuthDialog(
            uiState = QzdsEmailAuthUiState(
                mode = EmailAuthMode.SIGN_IN,
                errorMessage = "Invalid email or password"
            ),
            hazeState = haze,
            onSignIn = { _, _ -> },
            onSignUp = { _, _, _ -> },
            onForgotPassword = {},
            onVerifyOtp = { _, _ -> },
            onResetPassword = { _, _, _ -> },
            onModeChange = {},
            onDismiss = {}
        )
    }
}

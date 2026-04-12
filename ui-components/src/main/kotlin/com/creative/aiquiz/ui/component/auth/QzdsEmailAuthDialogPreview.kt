package com.creative.aiquiz.ui.component.auth

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing

@Preview
@Composable
private fun QzdsEmailAuthDialogSignInPreview() {
    QzdsEmailAuthDialog(
        uiState = QzdsEmailAuthUiState(mode = EmailAuthMode.SIGN_IN),
        onSignIn = { _, _ -> },
        onSignUp = { _, _, _ -> },
        onForgotPassword = {},
        onVerifyOtp = { _, _ -> },
        onResetPassword = { _, _, _ -> },
        onModeChange = {},
        onDismiss = {},
        modifier = Modifier.padding(QzdsPrimitiveSpacing.Md)
    )
}

@Preview
@Composable
private fun QzdsEmailAuthDialogSignUpPreview() {
    QzdsEmailAuthDialog(
        uiState = QzdsEmailAuthUiState(mode = EmailAuthMode.SIGN_UP),
        onSignIn = { _, _ -> },
        onSignUp = { _, _, _ -> },
        onForgotPassword = {},
        onVerifyOtp = { _, _ -> },
        onResetPassword = { _, _, _ -> },
        onModeChange = {},
        onDismiss = {},
        modifier = Modifier.padding(QzdsPrimitiveSpacing.Md)
    )
}

@Preview
@Composable
private fun QzdsEmailAuthDialogForgotPasswordPreview() {
    QzdsEmailAuthDialog(
        uiState = QzdsEmailAuthUiState(mode = EmailAuthMode.FORGOT_PASSWORD),
        onSignIn = { _, _ -> },
        onSignUp = { _, _, _ -> },
        onForgotPassword = {},
        onVerifyOtp = { _, _ -> },
        onResetPassword = { _, _, _ -> },
        onModeChange = {},
        onDismiss = {},
        modifier = Modifier.padding(QzdsPrimitiveSpacing.Md)
    )
}

@Preview
@Composable
private fun QzdsEmailAuthDialogErrorPreview() {
    QzdsEmailAuthDialog(
        uiState = QzdsEmailAuthUiState(
            mode = EmailAuthMode.SIGN_IN,
            errorMessage = "Invalid email or password"
        ),
        onSignIn = { _, _ -> },
        onSignUp = { _, _, _ -> },
        onForgotPassword = {},
        onVerifyOtp = { _, _ -> },
        onResetPassword = { _, _, _ -> },
        onModeChange = {},
        onDismiss = {},
        modifier = Modifier.padding(QzdsPrimitiveSpacing.Md)
    )
}

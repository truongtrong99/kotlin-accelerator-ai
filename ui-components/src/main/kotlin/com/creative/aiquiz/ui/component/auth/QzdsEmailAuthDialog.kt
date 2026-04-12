package com.creative.aiquiz.ui.component.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing

@Composable
fun QzdsEmailAuthDialog(
    uiState: QzdsEmailAuthUiState,
    onSignIn: (email: String, password: String) -> Unit,
    onSignUp: (email: String, password: String, confirmPassword: String) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onVerifyOtp: (email: String, token: String) -> Unit,
    onResetPassword: (email: String, newPassword: String, confirmPassword: String) -> Unit,
    onModeChange: (EmailAuthMode) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    QzdsEmailAuthForm(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(QzdsPrimitiveSpacing.Md)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { /* consume clicks on content */ },
        uiState = uiState,
        onSignIn = onSignIn,
        onSignUp = onSignUp,
        onForgotPassword = onForgotPassword,
        onVerifyOtp = onVerifyOtp,
        onResetPassword = onResetPassword,
        onModeChange = onModeChange,
        onDismiss = onDismiss
    )
}

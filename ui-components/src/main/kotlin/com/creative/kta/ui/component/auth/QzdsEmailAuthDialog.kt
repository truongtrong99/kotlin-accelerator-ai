package com.creative.kta.ui.component.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveSpacing

internal val textFieldColors: TextFieldColors
    @Composable
    get() = OutlinedTextFieldDefaults.colors(
        focusedTextColor = QzdsPrimitiveColors.Black900,
        unfocusedTextColor = QzdsPrimitiveColors.Black900,
        focusedBorderColor = QzdsPrimitiveColors.Purple500,
        unfocusedBorderColor = QzdsPrimitiveColors.Black600.copy(alpha = 0.3f),
        focusedLabelColor = QzdsPrimitiveColors.Purple500,
        unfocusedLabelColor = QzdsPrimitiveColors.Black600,
        focusedPlaceholderColor = QzdsPrimitiveColors.Black600,
        unfocusedPlaceholderColor = QzdsPrimitiveColors.Black600,
        cursorColor = QzdsPrimitiveColors.Purple500
    )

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
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }

    val handleModeChange: (EmailAuthMode) -> Unit = { newMode ->
        password = ""
        confirmPassword = ""
        otpCode = ""
        newPassword = ""
        confirmNewPassword = ""
        onModeChange(newMode)
    }

    val submitCurrentMode: () -> Unit = {
        when (uiState.mode) {
            EmailAuthMode.SIGN_IN -> onSignIn(email.trim(), password)
            EmailAuthMode.SIGN_UP -> onSignUp(email.trim(), password, confirmPassword)
            EmailAuthMode.FORGOT_PASSWORD -> onForgotPassword(email.trim())
            EmailAuthMode.VERIFY_OTP -> onVerifyOtp(email, otpCode)
            EmailAuthMode.RESET_PASSWORD -> onResetPassword(email, newPassword, confirmNewPassword)
        }
    }

    QzdsEmailAuthFormCard(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(QzdsPrimitiveSpacing.Md)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { /* consume clicks on content */ },
        title = stringResource(uiState.mode.titleRes)
    ) {
        QzdsEmailAuthStatusMessages(
            errorMessage = uiState.errorMessage,
            successMessage = uiState.successMessage
        )

        QzdsEmailAuthModeContent(
            mode = uiState.mode,
            email = email,
            onEmailChange = { email = it },
            password = password,
            onPasswordChange = { password = it },
            confirmPassword = confirmPassword,
            onConfirmPasswordChange = { confirmPassword = it },
            otpCode = otpCode,
            onOtpCodeChange = { otpCode = it },
            newPassword = newPassword,
            onNewPasswordChange = { newPassword = it },
            confirmNewPassword = confirmNewPassword,
            onConfirmNewPasswordChange = { confirmNewPassword = it },
            textFieldColors = textFieldColors,
            onSignIn = { onSignIn(email.trim(), password) },
            onSignUp = { onSignUp(email.trim(), password, confirmPassword) },
            onForgotPassword = { onForgotPassword(email.trim()) },
            onForgotPasswordMode = { handleModeChange(EmailAuthMode.FORGOT_PASSWORD) },
            onVerifyOtp = { onVerifyOtp(email, otpCode) },
            onResetPassword = { onResetPassword(email, newPassword, confirmNewPassword) }
        )

        QzdsEmailAuthActions(
            mode = uiState.mode,
            onSubmit = submitCurrentMode,
            onModeChange = handleModeChange,
            onDismiss = onDismiss
        )
    }
}

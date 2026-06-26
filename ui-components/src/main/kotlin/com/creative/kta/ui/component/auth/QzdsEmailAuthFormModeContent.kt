package com.creative.kta.ui.component.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.creative.kta.core.R
import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveIconSize
import com.creative.kta.theme.QzdsPrimitiveMotion
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.theme.QzdsTheme
import com.creative.kta.ui.component.button.QzdsGameButton
import com.creative.kta.ui.component.button.QzdsGameButtonUiState

@Composable
internal fun QzdsEmailAuthModeContent(
    mode: EmailAuthMode,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    otpCode: String,
    onOtpCodeChange: (String) -> Unit,
    newPassword: String,
    onNewPasswordChange: (String) -> Unit,
    confirmNewPassword: String,
    onConfirmNewPasswordChange: (String) -> Unit,
    textFieldColors: TextFieldColors,
    onSignIn: () -> Unit,
    onSignUp: () -> Unit,
    onForgotPassword: () -> Unit,
    onForgotPasswordMode: () -> Unit,
    onVerifyOtp: () -> Unit,
    onResetPassword: () -> Unit
) {
    AnimatedContent(
        targetState = mode,
        transitionSpec = {
            (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                    fadeOut(tween(QzdsPrimitiveMotion.SHORT))) using
                    SizeTransform(clip = false)
        },
        label = "auth_mode_transition"
    ) { targetMode ->
        when (targetMode) {
            EmailAuthMode.SIGN_IN -> QzdsSignInFields(
                email = email,
                onEmailChange = onEmailChange,
                password = password,
                onPasswordChange = onPasswordChange,
                textFieldColors = textFieldColors,
                onSignIn = onSignIn,
                onForgotPassword = onForgotPasswordMode
            )

            EmailAuthMode.SIGN_UP -> QzdsSignUpFields(
                email = email,
                onEmailChange = onEmailChange,
                password = password,
                onPasswordChange = onPasswordChange,
                confirmPassword = confirmPassword,
                onConfirmPasswordChange = onConfirmPasswordChange,
                textFieldColors = textFieldColors,
                onSignUp = onSignUp
            )

            EmailAuthMode.FORGOT_PASSWORD -> QzdsForgotPasswordFields(
                email = email,
                onEmailChange = onEmailChange,
                textFieldColors = textFieldColors,
                onSubmit = onForgotPassword
            )

            EmailAuthMode.VERIFY_OTP -> QzdsVerifyOtpFields(
                otpCode = otpCode,
                onOtpCodeChange = onOtpCodeChange,
                resetEmail = email,
                textFieldColors = textFieldColors,
                onVerify = onVerifyOtp
            )

            EmailAuthMode.RESET_PASSWORD -> QzdsResetPasswordFields(
                newPassword = newPassword,
                onNewPasswordChange = onNewPasswordChange,
                confirmNewPassword = confirmNewPassword,
                onConfirmNewPasswordChange = onConfirmNewPasswordChange,
                textFieldColors = textFieldColors,
                onReset = onResetPassword
            )
        }
    }
}

@Composable
internal fun QzdsEmailAuthActions(
    mode: EmailAuthMode,
    onSubmit: () -> Unit,
    onModeChange: (EmailAuthMode) -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = QzdsPrimitiveSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val (buttonText, buttonColor) = when (mode) {
            EmailAuthMode.SIGN_IN -> stringResource(R.string.sign_in) to QzdsPrimitiveColors.Purple500
            EmailAuthMode.SIGN_UP -> stringResource(R.string.create_account) to QzdsPrimitiveColors.Green500
            EmailAuthMode.FORGOT_PASSWORD -> stringResource(R.string.send_otp) to QzdsPrimitiveColors.Blue500
            EmailAuthMode.VERIFY_OTP -> stringResource(R.string.verify) to QzdsPrimitiveColors.Blue500
            EmailAuthMode.RESET_PASSWORD -> stringResource(R.string.reset_password) to QzdsPrimitiveColors.Green500
        }

        QzdsGameButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(QzdsPrimitiveIconSize.Xxl),
            uiState = QzdsGameButtonUiState(
                text = buttonText,
                iconUrl = null,
                iconRes = null,
                color = buttonColor,
                textGlow = false
            ),
            onClick = onSubmit,
        )

        val (modeSwitchText, targetMode) = when (mode) {
            EmailAuthMode.SIGN_IN ->
                stringResource(R.string.don_t_have_an_account_sign_up) to EmailAuthMode.SIGN_UP

            EmailAuthMode.SIGN_UP ->
                stringResource(R.string.already_have_an_account_sign_in) to EmailAuthMode.SIGN_IN

            else -> stringResource(R.string.back_to_sign_in) to EmailAuthMode.SIGN_IN
        }

        Text(
            modeSwitchText,
            modifier = Modifier
                .clickable { onModeChange(targetMode) }
                .padding(vertical = QzdsPrimitiveSpacing.Xs),
            style = QzdsTheme.typography.caption1,
            color = QzdsPrimitiveColors.Blue500,
            textAlign = TextAlign.Center
        )

        QzdsGameButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(QzdsPrimitiveIconSize.Xxl),
            uiState = QzdsGameButtonUiState(
                text = stringResource(R.string.back).uppercase(),
                color = QzdsPrimitiveColors.Grey700,
            ),
            onClick = onDismiss,
        )
    }
}

package com.creative.aiquiz.ui.component.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.component.text.QzDsAnimatedText

// Brush constants to avoid recomposition allocations
internal val headerRadialGradient = object : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val biggerDimension = maxOf(size.height, size.width)
        return RadialGradientShader(
            colors = listOf(QzdsPrimitiveColors.Yellow100.copy(alpha = 0.42F), QzdsPrimitiveColors.Transparent),
            center = size.center,
            radius = biggerDimension / 2.5f,
            colorStops = listOf(0f, 0.95f)
        )
    }
}

internal val cardBackgroundGradient = Brush.verticalGradient(
    colors = listOf(QzdsPrimitiveColors.Purple600, QzdsPrimitiveColors.Purple50)
)

internal val cardBorderGradient = Brush.verticalGradient(
    colors = listOf(QzdsPrimitiveColors.White.copy(alpha = 0.3F), QzdsPrimitiveColors.White.copy(alpha = 0.1F))
)

@Composable
internal fun QzdsEmailAuthForm(
    modifier: Modifier,
    uiState: QzdsEmailAuthUiState,
    onSignIn: (email: String, password: String) -> Unit,
    onSignUp: (email: String, password: String, confirmPassword: String) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onVerifyOtp: (email: String, token: String) -> Unit,
    onResetPassword: (email: String, newPassword: String, confirmPassword: String) -> Unit,
    onModeChange: (EmailAuthMode) -> Unit,
    onDismiss: () -> Unit
) {
    // Shared state: email persists across SIGN_IN/SIGN_UP/FORGOT_PASSWORD
    var email by rememberSaveable { mutableStateOf("") }
    // Sensitive fields use remember (not rememberSaveable) to avoid persisting across process death
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }

    // Reset password/OTP fields on mode change (security-first)
    val handleModeChange: (EmailAuthMode) -> Unit = { newMode ->
        password = ""
        confirmPassword = ""
        otpCode = ""
        newPassword = ""
        confirmNewPassword = ""
        onModeChange(newMode)
    }

    val title = when (uiState.mode) {
        EmailAuthMode.SIGN_IN -> "SIGN IN"
        EmailAuthMode.SIGN_UP -> "CREATE ACCOUNT"
        EmailAuthMode.FORGOT_PASSWORD -> "RESET PASSWORD"
        EmailAuthMode.VERIFY_OTP -> "VERIFY CODE"
        EmailAuthMode.RESET_PASSWORD -> "NEW PASSWORD"
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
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

    Box(modifier.padding(QzdsPrimitiveSpacing.Sm)) {
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(brush = cardBackgroundGradient, shape = QzdsPrimitiveShape.Lg)
                .border(QzdsPrimitiveSpacing.Xxxs, brush = cardBorderGradient, QzdsPrimitiveShape.Lg)
                .padding(QzdsPrimitiveSpacing.Md)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .clip(QzdsPrimitiveShape.Lg)
                    .background(color = QzdsPrimitiveColors.White, shape = QzdsPrimitiveShape.Lg)
                    .border(QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.2F), QzdsPrimitiveShape.Lg)
            ) {
                // Yellow header strip
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(QzdsPrimitiveSpacing.Xxl)
                        .background(
                            QzdsPrimitiveColors.Yellow500,
                            shape = QzdsTheme.bottomSheet.containerShape
                        )
                        .innerShadow(
                            shape = QzdsTheme.bottomSheet.containerShape,
                            shadow = Shadow(
                                radius = QzdsPrimitiveSpacing.Sm2,
                                color = QzdsPrimitiveColors.White.copy(alpha = 0.64F),
                            )
                        )
                        .background(brush = headerRadialGradient),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        QzDsAnimatedText(
                            text = title,
                        ) { char ->
                            Text(
                                char.toString(),
                                color = QzdsPrimitiveColors.White,
                                style = QzdsTheme.typography.subtitle2.copy(
                                    shadow = androidx.compose.ui.graphics.Shadow(
                                        color = QzdsPrimitiveColors.White,
                                        blurRadius = 4f
                                    )
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Content below header
                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(top = QzdsPrimitiveSpacing.Xxl)
                        .padding(top = QzdsPrimitiveSpacing.Md)
                        .padding(horizontal = QzdsPrimitiveSpacing.Md)
                ) {
                    AnimatedVisibility(
                        visible = uiState.errorMessage != null,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Text(
                            uiState.errorMessage.orEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = QzdsPrimitiveSpacing.Xs),
                            style = QzdsTheme.typography.body2,
                            color = QzdsPrimitiveColors.Red500,
                            textAlign = TextAlign.Center
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.successMessage != null,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Text(
                            uiState.successMessage.orEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = QzdsPrimitiveSpacing.Xs),
                            style = QzdsTheme.typography.body2,
                            color = QzdsPrimitiveColors.Green500,
                            textAlign = TextAlign.Center
                        )
                    }

                    // AnimatedContent for mode transitions
                    AnimatedContent(
                        targetState = uiState.mode,
                        transitionSpec = {
                            (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                                    fadeOut(tween(QzdsPrimitiveMotion.Short))) using
                                    SizeTransform(clip = false)
                        },
                        label = "auth_mode_transition"
                    ) { targetMode ->
                        when (targetMode) {
                            EmailAuthMode.SIGN_IN -> QzdsSignInFields(
                                email = email,
                                onEmailChange = { email = it },
                                password = password,
                                onPasswordChange = { password = it },
                                textFieldColors = textFieldColors,
                                isLoading = uiState.isLoading,
                                onSignIn = { onSignIn(email.trim(), password) },
                                onForgotPassword = { handleModeChange(EmailAuthMode.FORGOT_PASSWORD) }
                            )

                            EmailAuthMode.SIGN_UP -> QzdsSignUpFields(
                                email = email,
                                onEmailChange = { email = it },
                                password = password,
                                onPasswordChange = { password = it },
                                confirmPassword = confirmPassword,
                                onConfirmPasswordChange = { confirmPassword = it },
                                textFieldColors = textFieldColors,
                                isLoading = uiState.isLoading,
                                onSignUp = { onSignUp(email.trim(), password, confirmPassword) }
                            )

                            EmailAuthMode.FORGOT_PASSWORD -> QzdsForgotPasswordFields(
                                email = email,
                                onEmailChange = { email = it },
                                textFieldColors = textFieldColors,
                                isLoading = uiState.isLoading,
                                onSubmit = { onForgotPassword(email.trim()) }
                            )

                            EmailAuthMode.VERIFY_OTP -> QzdsVerifyOtpFields(
                                otpCode = otpCode,
                                onOtpCodeChange = { otpCode = it },
                                resetEmail = email,
                                textFieldColors = textFieldColors,
                                isLoading = uiState.isLoading,
                                onVerify = { onVerifyOtp(email, otpCode) }
                            )

                            EmailAuthMode.RESET_PASSWORD -> QzdsResetPasswordFields(
                                newPassword = newPassword,
                                onNewPasswordChange = { newPassword = it },
                                confirmNewPassword = confirmNewPassword,
                                onConfirmNewPasswordChange = { confirmNewPassword = it },
                                textFieldColors = textFieldColors,
                                isLoading = uiState.isLoading,
                                onReset = {
                                    onResetPassword(email, newPassword, confirmNewPassword)
                                }
                            )
                        }
                    }

                    // AnimatedContent for loading ↔ buttons
                    AnimatedContent(
                        targetState = uiState.isLoading,
                        transitionSpec = {
                            fadeIn(tween(QzdsPrimitiveMotion.Medium)) togetherWith fadeOut(tween(QzdsPrimitiveMotion.Medium))
                        },
                        label = "loading_transition"
                    ) { isLoading ->
                        if (isLoading) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = QzdsPrimitiveSpacing.Md),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = QzdsPrimitiveColors.Purple500,
                                    modifier = Modifier.size(QzdsPrimitiveIconSize.Xxl)
                                )
                            }
                        } else {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = QzdsPrimitiveSpacing.Md),
                                verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val (buttonText, buttonColor, buttonAction) = when (uiState.mode) {
                                    EmailAuthMode.SIGN_IN -> Triple(
                                        "SIGN IN", QzdsPrimitiveColors.Purple500
                                    ) { onSignIn(email.trim(), password) }

                                    EmailAuthMode.SIGN_UP -> Triple(
                                        "CREATE ACCOUNT", QzdsPrimitiveColors.Green500
                                    ) { onSignUp(email.trim(), password, confirmPassword) }

                                    EmailAuthMode.FORGOT_PASSWORD -> Triple(
                                        "SEND OTP", QzdsPrimitiveColors.Blue500
                                    ) { onForgotPassword(email.trim()) }

                                    EmailAuthMode.VERIFY_OTP -> Triple(
                                        "VERIFY", QzdsPrimitiveColors.Blue500
                                    ) { onVerifyOtp(email, otpCode) }

                                    EmailAuthMode.RESET_PASSWORD -> Triple(
                                        "RESET PASSWORD", QzdsPrimitiveColors.Green500
                                    ) {
                                        onResetPassword(
                                            email, newPassword, confirmNewPassword
                                        )
                                    }
                                }

                                QzdsGameButton(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(QzdsPrimitiveIconSize.Xxl),
                                    QzdsGameButtonUiState(
                                        text = buttonText,
                                        iconUrl = null,
                                        iconRes = null,
                                        color = buttonColor,
                                        textGlow = false
                                    )
                                ) {
                                    buttonAction()
                                }

                                // Mode switch text — disabled during loading
                                val modeSwitchText = when (uiState.mode) {
                                    EmailAuthMode.SIGN_IN ->
                                        "Don't have an account? Sign Up" to EmailAuthMode.SIGN_UP

                                    EmailAuthMode.SIGN_UP ->
                                        "Already have an account? Sign In" to EmailAuthMode.SIGN_IN

                                    else -> "Back to Sign In" to EmailAuthMode.SIGN_IN
                                }
                                Text(
                                    modeSwitchText.first,
                                    modifier = Modifier
                                        .clickable(enabled = !uiState.isLoading) {
                                            handleModeChange(modeSwitchText.second)
                                        }
                                        .padding(vertical = QzdsPrimitiveSpacing.Xs),
                                    style = QzdsTheme.typography.caption1,
                                    color = QzdsPrimitiveColors.Blue500,
                                    textAlign = TextAlign.Center
                                )

                                QzdsGameButton(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(QzdsPrimitiveIconSize.Xxl),
                                    QzdsGameButtonUiState(
                                        text = "BACK",
                                        iconUrl = null,
                                        iconRes = null,
                                        color = QzdsPrimitiveColors.Grey700,
                                        textGlow = false
                                    )
                                ) {
                                    onDismiss()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

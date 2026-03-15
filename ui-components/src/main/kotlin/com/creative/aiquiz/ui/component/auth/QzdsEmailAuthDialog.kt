package com.creative.aiquiz.ui.component.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun QzdsEmailAuthDialog(
    uiState: QzdsEmailAuthUiState?,
    hazeState: HazeState,
    onSignIn: (email: String, password: String) -> Unit,
    onSignUp: (email: String, password: String, confirmPassword: String) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onVerifyOtp: (email: String, token: String) -> Unit,
    onResetPassword: (email: String, newPassword: String, confirmPassword: String) -> Unit,
    onModeChange: (EmailAuthMode) -> Unit,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = uiState != null,
        modifier = Modifier,
        enter = fadeIn(animationSpec = tween(easing = LinearEasing)),
        exit = fadeOut(animationSpec = tween(easing = LinearEasing))
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .hazeEffect(hazeState, style = defaultHazeStyle)
        ) {
            uiState?.let {
                QzdsEmailAuthForm(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(QzdsPrimitiveSpacing.Md)
                        .clickable { },
                    uiState = it,
                    onSignIn = onSignIn,
                    onSignUp = onSignUp,
                    onForgotPassword = onForgotPassword,
                    onVerifyOtp = onVerifyOtp,
                    onResetPassword = onResetPassword,
                    onModeChange = onModeChange,
                    onDismiss = onDismiss
                )
            }
        }
    }
}

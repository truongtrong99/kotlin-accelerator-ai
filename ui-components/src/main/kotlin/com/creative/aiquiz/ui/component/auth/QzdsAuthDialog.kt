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
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.rememberHazeState

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun QzdsAuthDialog(
    uiState: QzdsAuthUiState?,
    hazeState: HazeState,
    onSignInClick: () -> Unit,
    onEmailSignInClick: () -> Unit,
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
                QzdsAuth(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(QzdsPrimitiveSpacing.Md)
                        .clickable {  },
                    uiState = it,
                    onSignIn = onSignInClick,
                    onEmailSignIn = onEmailSignInClick,
                    onDismiss = onDismiss
                )
            }
        }
    }
}

@Preview
@Composable
private fun QzdsAuthDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        QzdsAuthDialog(
            uiState = QzdsAuthUiState(
                title = "Sync Your Progress",
                message = "Sign in with Google to sync your game progress across devices and compete on the global leaderboard.",
                signInButtonText = "Sign in with Google",
                emailSignInButtonText = "Sign in with Email",
                dismissButtonText = "Continue as Guest",
                isAuthenticating = false,
                errorMessage = null
            ),
            hazeState = haze,
            onSignInClick = {},
            onEmailSignInClick = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
private fun QzdsAuthDialogAuthenticatingPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        QzdsAuthDialog(
            uiState = QzdsAuthUiState(
                title = "Sync Your Progress",
                message = "Sign in with Google to sync your game progress across devices and compete on the global leaderboard.",
                signInButtonText = "Sign in with Google",
                emailSignInButtonText = "Sign in with Email",
                dismissButtonText = "Continue as Guest",
                isAuthenticating = true,
                errorMessage = null
            ),
            hazeState = haze,
            onSignInClick = {},
            onEmailSignInClick = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
private fun QzdsAuthDialogErrorPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        QzdsAuthDialog(
            uiState = QzdsAuthUiState(
                title = "Sync Your Progress",
                message = "Sign in with Google to sync your game progress across devices and compete on the global leaderboard.",
                signInButtonText = "Sign in with Google",
                emailSignInButtonText = "Sign in with Email",
                dismissButtonText = "Continue as Guest",
                isAuthenticating = false,
                errorMessage = "Sign in failed. Please try again."
            ),
            hazeState = haze,
            onSignInClick = {},
            onEmailSignInClick = {},
            onDismiss = {}
        )
    }
}

package com.creative.aiquiz.feature.menu.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.feature.menu.dialog.MenuDialogLayer
import com.creative.aiquiz.feature.menu.viewmodel.IMenuViewModel
import com.creative.aiquiz.feature.menu.viewmodel.MenuUiEvent
import com.creative.aiquiz.feature.menu.viewmodel.MenuViewModel
import com.creative.aiquiz.feature.onboard.OnboardingOverlay
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.koin.androidx.compose.koinViewModel

@Composable
fun MenuRoute(
    onNavigateToGame: (category: String?, isPractice: Boolean) -> Unit,
    onNavigateToDailyGame: () -> Unit = {},
    onNavigateToPaywall: () -> Unit,
) {
    val viewModel: IMenuViewModel = koinViewModel<MenuViewModel>()
    val snackbarHostState = remember { SnackbarHostState() }
    val hazeState = rememberHazeState()

    val contentState by viewModel.contentState.collectAsStateWithLifecycle()
    val dialogState by viewModel.dialogState.collectAsStateWithLifecycle()

    BackHandler(enabled = true) {}

    MenuScreenContent(
        modifier = Modifier.fillMaxSize().hazeSource(hazeState),
        contentState = contentState,
        viewModel = viewModel,
    )

    MenuDialogLayer(
        viewModel = viewModel,
        dialogState = dialogState,
        hazeState = hazeState,
    )

    OnboardingOverlay(hazeState = hazeState)

    Box(Modifier.fillMaxSize()) {
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.safeContentPadding().align(Alignment.BottomCenter)
        )
        AnimatedVisibility(
            visible = contentState.isLoading,
            enter = fadeIn(tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseDecelerate)),
            exit = fadeOut(tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseAccelerate))
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(color = QzdsPrimitiveColors.Black.copy(alpha = 0.55f)).clickable {},
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = QzdsPrimitiveColors.White)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.menuUiEvents.collect { event ->
            when (event) {
                is MenuUiEvent.NavigateToGame -> onNavigateToGame(event.category, event.isPractice)
                is MenuUiEvent.NavigateToPaywall -> onNavigateToPaywall()
                is MenuUiEvent.Message -> snackbarHostState.showSnackbar(event.message)
                is MenuUiEvent.NavigateToDailyGame -> onNavigateToDailyGame()
            }
        }
    }
}

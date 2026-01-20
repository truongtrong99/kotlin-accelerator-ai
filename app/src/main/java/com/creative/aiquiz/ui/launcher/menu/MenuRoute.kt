package com.creative.aiquiz.ui.launcher.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.auth.QzdsAuthDialog
import com.creative.aiquiz.ui.component.auth.QzdsAuthUiState
import com.creative.aiquiz.ui.component.auth.QzdsSignOutConfirmDialog
import com.creative.aiquiz.ui.component.auth.QzdsSignOutConfirmUiState
import com.creative.aiquiz.ui.viewmodel.menu.IMenuViewModel
import com.creative.aiquiz.ui.viewmodel.menu.MenuUiEvent
import com.creative.aiquiz.ui.viewmodel.menu.MenuViewModel
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.koin.androidx.compose.koinViewModel

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
fun MenuRoute(
    onNavigateToGame: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: IMenuViewModel = koinViewModel<MenuViewModel>()
    val menuUiState by viewModel.menuUiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val hazeState = rememberHazeState()

    // Prevent back button during active game
    BackHandler(enabled = true) {
        // Do nothing - back button is disabled during game
    }

    // Auth dialog UI state - reads isLoading from menuUiState to show loading spinner
    val authDialogUiState = if (menuUiState.dialogState is MenuDialogState.Auth) {
        QzdsAuthUiState(
            title = stringResource(R.string.sync_your_progress),
            message = stringResource(R.string.sync_progress_message),
            signInButtonText = stringResource(R.string.sign_in_with_google),
            dismissButtonText = stringResource(R.string.continue_as_guest),
            isAuthenticating = menuUiState.isLoading,
            errorMessage = null
        )
    } else null

    // Sign out dialog UI state - reads isLoading from menuUiState to show loading spinner
    val signOutDialogUiState = if (menuUiState.dialogState is MenuDialogState.SignOutConfirm) {
        QzdsSignOutConfirmUiState(
            title = stringResource(R.string.sign_out),
            message = stringResource(R.string.sign_out_confirm_message),
            confirmButtonText = stringResource(R.string.sign_out),
            cancelButtonText = stringResource(R.string.cancel),
            isLoading = menuUiState.isLoading
        )
    } else null

    Box(modifier.hazeSource(hazeState)) {
        MenuScreenContent(
            modifier = Modifier.fillMaxSize(),
            uiState = menuUiState,
            onStartGameClick = { viewModel.startNewGame() },
            onLeaderboardClick = { viewModel.navigateToLeaderboard() },
            onSettingsClick = { viewModel.navigateToSettings() },
            onAuthClick = {
                // Route based on auth status
                when (menuUiState.authStatus) {
                    MenuAuthStatus.GUEST -> viewModel.showAuthDialog()
                    MenuAuthStatus.AUTHENTICATED -> viewModel.showSignOutConfirmDialog()
                }
            }
        )
    }

    // Auth Dialog
    QzdsAuthDialog(
        uiState = authDialogUiState,
        hazeState = hazeState,
        onSignInClick = { viewModel.signIn(context) },
        onDismiss = { viewModel.dismissAuthDialog() }
    )

    // Sign Out Confirmation Dialog
    QzdsSignOutConfirmDialog(
        uiState = signOutDialogUiState,
        hazeState = hazeState,
        onConfirm = { viewModel.signOut() },
        onDismiss = { viewModel.dismissSignOutConfirmDialog() }
    )

    Box(Modifier.fillMaxSize()) {
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.safeContentPadding().align(Alignment.BottomCenter)
        )
    }
    // Handle navigation gameEvents - Use collectLatest for efficient event collection
    LaunchedEffect(Unit) {
        viewModel.menuUiEvents.collect { event ->
            when (event) {
                is MenuUiEvent.NavigateToGame -> onNavigateToGame()
                is MenuUiEvent.NavigateToSettings -> onNavigateToSettings()
                is MenuUiEvent.NavigateToLeaderboard -> onNavigateToLeaderboard()
                is MenuUiEvent.Message -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }
}


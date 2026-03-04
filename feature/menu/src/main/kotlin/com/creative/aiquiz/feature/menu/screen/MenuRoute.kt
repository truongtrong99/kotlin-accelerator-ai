package com.creative.aiquiz.feature.menu.screen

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
import com.creative.aiquiz.feature.menu.viewmodel.IMenuViewModel
import com.creative.aiquiz.feature.menu.viewmodel.MenuUiEvent
import com.creative.aiquiz.feature.menu.viewmodel.MenuViewModel
import com.creative.aiquiz.ui.component.auth.QzdsAuthDialog
import com.creative.aiquiz.ui.component.auth.QzdsAuthUiState
import com.creative.aiquiz.ui.component.auth.QzdsEmailAuthDialog
import com.creative.aiquiz.ui.component.auth.QzdsEmailAuthUiState
import com.creative.aiquiz.ui.component.auth.QzdsSignOutConfirmDialog
import com.creative.aiquiz.ui.component.auth.QzdsSignOutConfirmUiState
import com.creative.aiquiz.ui.component.auth.QzdsUpdatePasswordDialog
import com.creative.aiquiz.ui.component.auth.QzdsUpdatePasswordUiState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.koin.androidx.compose.koinViewModel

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

    // Stable callbacks - prevent lambda allocation on every recomposition
    val authStatus = menuUiState.authStatus
    val onStartGame: () -> Unit = remember { { viewModel.startNewGame() } }
    val onLeaderboard: () -> Unit = remember { { viewModel.navigateToLeaderboard() } }
    val onSettings: () -> Unit = remember { { viewModel.navigateToSettings() } }
    val onAuthClick = remember(authStatus) {
        {
            when (authStatus) {
                MenuAuthStatus.GUEST -> viewModel.showAuthDialog()
                MenuAuthStatus.AUTHENTICATED -> viewModel.showSignOutConfirmDialog()
            }
        }
    }
    val onGoogleSignIn: () -> Unit = remember { { viewModel.signIn(context) } }
    val onEmailAuthShow = viewModel::showEmailAuthDialog
    val onDismissAuth = viewModel::dismissAuthDialog
    val onSignInEmail: (String, String) -> Unit = remember {
        { email, password -> viewModel.signInWithEmail(email, password) }
    }
    val onSignUpEmail: (String, String, String) -> Unit = remember {
        { email, password, confirm -> viewModel.signUpWithEmail(email, password, confirm) }
    }
    val onForgotPw: (String) -> Unit = remember { { email -> viewModel.resetPassword(email) } }
    val onVerifyOtp: (String, String) -> Unit = remember {
        { email, token -> viewModel.verifyRecoveryOtp(email, token) }
    }
    val onResetPw: (String, String, String) -> Unit = remember {
        { email, newPw, confirmPw -> viewModel.resetPasswordAfterOtp(email, newPw, confirmPw) }
    }
    val onModeChange = viewModel::changeEmailAuthMode
    val onDismissEmail = viewModel::dismissEmailAuthDialog
    val onSignOut: () -> Unit = remember { { viewModel.signOut() } }
    val onShowUpdatePw = viewModel::showUpdatePasswordDialog
    val onDismissSignOut = viewModel::dismissSignOutConfirmDialog
    val onUpdatePw: (String, String) -> Unit = remember {
        { newPw, confirmPw -> viewModel.updatePassword(newPw, confirmPw) }
    }
    val onDismissUpdatePw = viewModel::dismissUpdatePasswordDialog

    // Prevent back button during active game
    BackHandler(enabled = true) {
        // Do nothing - back button is disabled during game
    }

    // Static strings - resolved once, never reallocated
    val syncTitle = stringResource(R.string.sync_your_progress)
    val syncMessage = stringResource(R.string.sync_progress_message)
    val googleBtnText = stringResource(R.string.sign_in_with_google)
    val emailBtnText = stringResource(R.string.sign_in_with_email)
    val guestBtnText = stringResource(R.string.continue_as_guest)
    val signOutText = stringResource(R.string.sign_out)
    val signOutMessage = stringResource(R.string.sign_out_confirm_message)
    val cancelText = stringResource(R.string.cancel)

    // Dialog UI states - only reallocated when their inputs change
    val dialogState = menuUiState.dialogState
    val isLoading = menuUiState.isLoading

    val authDialogUiState = remember(dialogState, isLoading) {
        if (dialogState is MenuDialogState.Auth) {
            QzdsAuthUiState(
                title = syncTitle, message = syncMessage,
                signInButtonText = googleBtnText, emailSignInButtonText = emailBtnText,
                dismissButtonText = guestBtnText, isAuthenticating = isLoading, errorMessage = null
            )
        } else null
    }

    val emailAuthDialogUiState = remember(dialogState, isLoading) {
        (dialogState as? MenuDialogState.EmailAuth)?.let { state ->
            QzdsEmailAuthUiState(
                mode = state.mode, isLoading = isLoading,
                errorMessage = state.errorMessage, successMessage = state.successMessage
            )
        }
    }

    val signOutDialogUiState = remember(dialogState, isLoading, menuUiState.isEmailAuthenticated) {
        if (dialogState is MenuDialogState.SignOutConfirm) {
            QzdsSignOutConfirmUiState(
                title = signOutText, message = signOutMessage,
                confirmButtonText = signOutText, cancelButtonText = cancelText,
                isLoading = isLoading, isEmailAuthenticated = menuUiState.isEmailAuthenticated
            )
        } else null
    }

    val updatePasswordUiState = remember(dialogState, isLoading) {
        (dialogState as? MenuDialogState.UpdatePassword)?.let { state ->
            QzdsUpdatePasswordUiState(
                isLoading = isLoading,
                errorMessage = state.errorMessage, successMessage = state.successMessage
            )
        }
    }

    Box(modifier.hazeSource(hazeState)) {
        MenuScreenContent(
            modifier = Modifier.fillMaxSize(),
            uiState = menuUiState,
            onStartGameClick = onStartGame,
            onLeaderboardClick = onLeaderboard,
            onSettingsClick = onSettings,
            onAuthClick = onAuthClick
        )
    }

    // Auth Dialog (Google + Email chooser)
    QzdsAuthDialog(
        uiState = authDialogUiState,
        hazeState = hazeState,
        onSignInClick = onGoogleSignIn,
        onEmailSignInClick = onEmailAuthShow,
        onDismiss = onDismissAuth
    )

    // Email Auth Dialog (sign-in, sign-up, forgot password, OTP verify, reset password)
    QzdsEmailAuthDialog(
        uiState = emailAuthDialogUiState,
        hazeState = hazeState,
        onSignIn = onSignInEmail,
        onSignUp = onSignUpEmail,
        onForgotPassword = onForgotPw,
        onVerifyOtp = onVerifyOtp,
        onResetPassword = onResetPw,
        onModeChange = onModeChange,
        onDismiss = onDismissEmail
    )

    QzdsSignOutConfirmDialog(
        uiState = signOutDialogUiState,
        hazeState = hazeState,
        onConfirm = onSignOut,
        onUpdatePassword = onShowUpdatePw,
        onDismiss = onDismissSignOut
    )

    // Update Password Dialog
    QzdsUpdatePasswordDialog(
        uiState = updatePasswordUiState,
        hazeState = hazeState,
        onUpdatePassword = onUpdatePw,
        onDismiss = onDismissUpdatePw
    )

    Box(Modifier.fillMaxSize()) {
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.safeContentPadding().align(Alignment.BottomCenter)
        )
    }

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

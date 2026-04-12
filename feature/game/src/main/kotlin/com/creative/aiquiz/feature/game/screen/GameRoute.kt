package com.creative.aiquiz.feature.game.screen

import android.app.Activity
import android.content.Intent
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.feature.game.dialog.GameDialogHost
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.feature.game.viewmodel.GameEvent
import com.creative.aiquiz.feature.game.viewmodel.GameViewModel
import com.creative.aiquiz.feature.game.viewmodel.IGameViewModel
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonType
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.koin.androidx.compose.koinViewModel

@Composable
fun GameRoute(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
    onNavigateToPaywall: () -> Unit = {},
    isPractice: Boolean = false,
    isDailyChallenge: Boolean = false,
) {
    val gameViewModel: IGameViewModel = koinViewModel<GameViewModel>()
    val uiState by gameViewModel.gameScreenUiState.collectAsStateWithLifecycle()
    val timerUiState by gameViewModel.timerUiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val hazeState = rememberHazeState()
    val context = LocalContext.current

    // Keep screen on during gameplay to prevent timeout on timed questions
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    BackHandler {
        gameViewModel.handleGameFeatureClick(GameFeatureButtonType.EXIT_GAME)
    }

    LaunchedEffect(Unit) {
        gameViewModel.setPracticeMode(isPractice)
        if (isDailyChallenge) {
            gameViewModel.startDailyChallenge()
        } else {
            gameViewModel.startNewGame()
        }
        gameViewModel.gameEvents.collect { event ->
            when (event) {
                is GameEvent.ShowMessageDebug -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short
                    )
                }

                is GameEvent.NavigateToMenu -> onNavigateBack()
                is GameEvent.NavigateToPaywall -> onNavigateToPaywall()
                is GameEvent.ShareResult -> {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        putExtra(Intent.EXTRA_TEXT, event.text)
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, null))
                }
            }
        }
    }

    val onMoneyAmountClick = remember { { gameViewModel.toggleMoneyLadder(true) } }

    Box(modifier) {
        GameScreenCompose(
            modifier = Modifier.fillMaxSize().hazeSource(hazeState),
            uiState = uiState,
            timerUiState = timerUiState,
            onMoneyAmountClick = onMoneyAmountClick,
            onAnswerClick = gameViewModel::submitAnswer,
            onGameFeatureClick = gameViewModel::handleGameFeatureClick
        )

        GameDialogHost(
            dialog = uiState.dialog,
            hazeState = hazeState,
            listener = gameViewModel
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(QzdsPrimitiveSpacing.Md)
        )
    }
}

package com.creative.aiquiz.ui.launcher.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.ui.launcher.game.dialog.GameDialogHost
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.viewmodel.game.GameEvent
import com.creative.aiquiz.ui.viewmodel.game.GameViewModel
import com.creative.aiquiz.ui.viewmodel.game.IGameViewModel
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.koin.androidx.compose.koinViewModel

/**
 * Created by dan on 12/1/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
fun GameRoute(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
) {
    val gameViewModel: IGameViewModel = koinViewModel<GameViewModel>()
    val uiState by gameViewModel.gameScreenUiState.collectAsStateWithLifecycle()
    val timerUiState by gameViewModel.timerUiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val hazeState = rememberHazeState()
    // Prevent back button during active game
    BackHandler {
        // Do nothing - back button is disabled during game
    }

    LaunchedEffect(Unit) {
        gameViewModel.startNewGame()
        gameViewModel.gameEvents.collect { event ->
            when (event) {
                is GameEvent.ShowMessageDebug -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short
                    )
                }
                is GameEvent.NavigateToMenu -> onNavigateBack()
            }
        }
    }

    Box(modifier) {
        GameScreenCompose(
            modifier = Modifier.fillMaxSize().hazeSource(hazeState),
            uiState = uiState,
            timerUiState = timerUiState,
            onMoneyAmountClick = { gameViewModel.toggleMoneyLadder(true) },
            onAnswerClick = { answerText -> gameViewModel.submitAnswer(answerText) },
            onGameFeatureClick = gameViewModel::handleGameFeatureClick
        )

        GameDialogHost(
            dialog = uiState.dialog,
            hazeState = hazeState,
            listener = gameViewModel
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(SpaceMedium)
        )
    }
}


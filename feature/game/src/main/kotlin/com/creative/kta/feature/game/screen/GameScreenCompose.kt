package com.creative.kta.feature.game.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.creative.kta.ui.component.game.countdown.GameCountDownTimerUiState
import com.creative.kta.ui.component.game.lifeline.GameFeatureButtonType
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun GameScreenCompose(
    modifier: Modifier = Modifier,
    uiState: GameScreenUiState,
    timerUiState: GameCountDownTimerUiState? = null,
    onMoneyAmountClick: () -> Unit = {},
    onAnswerClick: (String) -> Unit = {},
    onGameFeatureClick: (GameFeatureButtonType) -> Unit = {}
) {
    Box(modifier) {
        val hazeState = rememberHazeState()
        GameScreenBackground(hazeState = hazeState)
        GameScreenCenterContent(
            uiState = uiState,
            hazeState = hazeState,
            onMoneyAmountClick = onMoneyAmountClick,
            onAnswerClick = onAnswerClick
        )
        GameScreenFeatureBar(
            gameFeatureButtons = uiState.gameFeatureButtons,
            onGameFeatureClick = onGameFeatureClick
        )
        GameScreenTopControls(
            timerUiState = timerUiState,
            hazeState = hazeState,
            onExitClick = { onGameFeatureClick(GameFeatureButtonType.EXIT_GAME) }
        )
    }
}

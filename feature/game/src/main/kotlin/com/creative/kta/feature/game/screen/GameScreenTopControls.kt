package com.creative.kta.feature.game.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.creative.kta.core.R
import com.creative.kta.theme.QzdsPrimitiveIconSize
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.ui.component.button.QzdsActionButton
import com.creative.kta.ui.component.game.countdown.GameCountDownTimer
import com.creative.kta.ui.component.game.countdown.GameCountDownTimerUiState
import dev.chrisbanes.haze.HazeState
import com.creative.kta.feature.game.R as GameR

@Composable
internal fun BoxScope.GameScreenTopControls(
    timerUiState: GameCountDownTimerUiState?,
    hazeState: HazeState,
    onExitClick: () -> Unit
) {
    Column(
        Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .padding(horizontal = QzdsPrimitiveSpacing.Md)
    ) {
        Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        Box(Modifier.fillMaxWidth()) {
            QzdsActionButton(
                modifier = Modifier.size(QzdsPrimitiveIconSize.Xl).align(Alignment.CenterStart),
                iconRes = R.drawable.ic_back,
                contentDescription = stringResource(GameR.string.exit_game)
            ) {
                onExitClick()
            }
            GameCountDownTimer(
                modifier = Modifier.align(Alignment.Center),
                uiState = timerUiState,
                hazeState = hazeState
            )
        }
    }
}

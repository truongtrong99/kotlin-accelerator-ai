package com.creative.aiquiz.ui.component.game.countdown

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.util.progressBorder
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun GameCountDownTimer(
    modifier: Modifier,
    uiState: GameCountDownTimerUiState?,
    hazeState: HazeState
) {
    if (uiState == null) return
    Box(
        modifier = modifier
            .widthIn(min = QzdsPrimitiveSpacing.Massive)
            .clip(QzdsPrimitiveShape.Full)
            .hazeEffect(hazeState, defaultHazeStyle)
            .background(
                color = QzdsPrimitiveColors.White.copy(alpha = 0.1f),
                shape = QzdsPrimitiveShape.Full
            )
            .progressBorder(
                progress = uiState.progress,
                colors = listOf(
                    QzdsPrimitiveColors.White.copy(alpha = 0.1f),
                    QzdsPrimitiveColors.White.copy(alpha = 1f),
                    QzdsPrimitiveColors.White.copy(alpha = 0.5f)
                )
            ).animateContentSize()
    ) {
        Text(
            uiState.formattedTime,
            modifier = Modifier.align(Alignment.Center)
                .padding(
                    vertical = QzdsPrimitiveSpacing.Sm,
                    horizontal = QzdsPrimitiveSpacing.Xxl
                ),
            color = QzdsPrimitiveColors.White,
            style = QzdsTheme.typography.h5,
            textAlign = TextAlign.Center
        )
    }
}

@Preview
@Composable
fun GameCountDownTimerPreview() {
    Column(
        modifier = Modifier.wrapContentSize().padding(QzdsPrimitiveSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Md)
    ) {
        val hazeState = rememberHazeState()
        GameCountDownTimer(
            modifier = Modifier.wrapContentSize(),
            uiState = GameCountDownTimerUiState(
                totalTime = 30000L,
                remainingTime = 30000L
            ), hazeState
        )
        GameCountDownTimer(
            modifier = Modifier.wrapContentSize(),
            uiState = GameCountDownTimerUiState(
                totalTime = 30000L,
                remainingTime = 22500L
            ), hazeState
        )
        GameCountDownTimer(
            modifier = Modifier.wrapContentSize(),
            uiState = GameCountDownTimerUiState(
                totalTime = 30000L,
                remainingTime = 15000L
            ), hazeState
        )
    }
}

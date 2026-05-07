package com.creative.kta.ui.component.game.countdown

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.creative.kta.ui.launcher.popup.defaultHazeStyle
import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveMotion
import com.creative.kta.theme.QzdsPrimitiveShape
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.theme.QzdsTheme
import com.creative.kta.ui.util.progressBorder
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

    val isCritical = uiState.progress <= 0.2f
    val isWarning = uiState.progress <= 0.4f

    val timerColor by animateColorAsState(
        targetValue = when {
            isCritical -> QzdsPrimitiveColors.Red500
            isWarning -> QzdsPrimitiveColors.Yellow500
            else -> QzdsPrimitiveColors.White
        },
        animationSpec = tween(QzdsPrimitiveMotion.MEDIUM),
        label = "timerColor"
    )

    val borderColors = when {
        isCritical -> listOf(
            QzdsPrimitiveColors.Red500.copy(alpha = 0.3f),
            QzdsPrimitiveColors.Red500,
            QzdsPrimitiveColors.Red500.copy(alpha = 0.6f)
        )
        isWarning -> listOf(
            QzdsPrimitiveColors.Yellow500.copy(alpha = 0.2f),
            QzdsPrimitiveColors.Yellow500,
            QzdsPrimitiveColors.Yellow500.copy(alpha = 0.5f)
        )
        else -> listOf(
            QzdsPrimitiveColors.White.copy(alpha = 0.1f),
            QzdsPrimitiveColors.White,
            QzdsPrimitiveColors.White.copy(alpha = 0.5f)
        )
    }

    val pulseScale = if (isCritical) {
        val infiniteTransition = rememberInfiniteTransition(label = "timerPulse")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(QzdsPrimitiveMotion.SLOW, easing = QzdsPrimitiveMotion.EaseStandard),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseScale"
        )
        scale
    } else 1f

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .widthIn(min = QzdsPrimitiveSpacing.Massive)
            .clip(QzdsPrimitiveShape.Full)
            .hazeEffect(hazeState, defaultHazeStyle)
            .background(
                color = QzdsPrimitiveColors.White.copy(alpha = 0.1f),
                shape = QzdsPrimitiveShape.Full
            )
            .progressBorder(
                progress = uiState.progress,
                colors = borderColors
            ).animateContentSize()
    ) {
        Text(
            uiState.formattedTime,
            modifier = Modifier.align(Alignment.Center)
                .padding(
                    vertical = QzdsPrimitiveSpacing.Sm,
                    horizontal = QzdsPrimitiveSpacing.Xxl
                ),
            color = timerColor,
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
        GameCountDownTimer(
            modifier = Modifier.wrapContentSize(),
            uiState = GameCountDownTimerUiState(
                totalTime = 30000L,
                remainingTime = 10000L
            ), hazeState
        )
        GameCountDownTimer(
            modifier = Modifier.wrapContentSize(),
            uiState = GameCountDownTimerUiState(
                totalTime = 30000L,
                remainingTime = 4000L
            ), hazeState
        )
    }
}

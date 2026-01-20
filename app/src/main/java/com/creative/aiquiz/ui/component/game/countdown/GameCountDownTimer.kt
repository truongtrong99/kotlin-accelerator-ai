package com.creative.aiquiz.ui.component.game.countdown

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import com.creative.aiquiz.ui.theme.RadiusFull
import com.creative.aiquiz.ui.theme.SpaceMassive
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXXL
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.typographyH5
import com.creative.aiquiz.utils.progressBorder
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.rememberHazeState

/**
 * Created by dan on 5/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
fun GameCountDownTimer(
    modifier: Modifier,
    uiState: GameCountDownTimerUiState?,
    hazeState: HazeState
) {
    if (uiState == null) return
    Box(
        modifier = modifier
            .widthIn(min = SpaceMassive)
            .clip(RoundedCornerShape(RadiusFull))
            .hazeEffect(hazeState, defaultHazeStyle)
            .background(
                color = White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(RadiusFull)
            )
            .progressBorder(
                progress = uiState.progress,
                colors = listOf(
                    White.copy(alpha = 0.1f),
                    White.copy(alpha = 1f),
                    White.copy(alpha = 0.5f)
                )
            ).animateContentSize()
    ) {
        Text(
            uiState.formattedTime,
            modifier = Modifier.align(Alignment.Center)
                .padding(
                    vertical = SpaceSmall,
                    horizontal = SpaceXXL
                ),
            color = White,
            style = typographyH5,
            textAlign = TextAlign.Center
        )
    }
}

@Preview
@Composable
fun GameCountDownTimerPreview() {
    Column(
        modifier = Modifier.wrapContentSize().padding(SpaceMedium),
        verticalArrangement = Arrangement.spacedBy(SpaceMedium)
    ) {
        val hazeState = rememberHazeState()
        GameCountDownTimer(
            modifier = Modifier.wrapContentSize(),
            uiState = GameCountDownTimerUiState(
                totalTime = 30000L, // 30 seconds
                remainingTime = 30000L // Full time
            ), hazeState
        )
        GameCountDownTimer(
            modifier = Modifier.wrapContentSize(),
            uiState = GameCountDownTimerUiState(
                totalTime = 30000L,
                remainingTime = 22500L // 75% remaining
            ), hazeState
        )
        GameCountDownTimer(
            modifier = Modifier.wrapContentSize(),
            uiState = GameCountDownTimerUiState(
                totalTime = 30000L,
                remainingTime = 15000L // 50% remaining
            ), hazeState
        )
    }
}
package com.creative.aiquiz.ui.component.game.answer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.component.effect.QzdsGlitchConfig
import com.creative.aiquiz.ui.component.effect.qzdsGlitchEffect
import com.creative.aiquiz.ui.component.text.QzDsAnimatedText
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import com.creative.aiquiz.ui.theme.Blue500
import com.creative.aiquiz.ui.theme.Mint500
import com.creative.aiquiz.ui.theme.RadiusFull
import com.creative.aiquiz.ui.theme.SpaceLarge
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.typographySubtitle1
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay

/**
 * Created by dan on 9/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
fun AnswerOption(
    modifier: Modifier = Modifier,
    uiState: AnswerOptionUiState,
    hazeState: HazeState,
    onClick: () -> Unit = {}
) {
    var backgroundColor by remember { mutableStateOf(White) }
    var borderColor by remember { mutableStateOf(White) }
    LaunchedEffect(uiState) {
        when (uiState.state) {
            AnswerState.CORRECT -> {
                val correctBgColor = AnswerState.CORRECT.toBackgroundColor()
                val correctBorderColor = AnswerState.CORRECT.toBorderColor()
                val normalBgColor = AnswerState.IDLE.toBackgroundColor()
                val normalBorderColor = AnswerState.IDLE.toBorderColor()
                for (i in 0..10) {
                    if (i % 2 == 0) {
                        backgroundColor = correctBgColor
                        borderColor = correctBorderColor
                    } else {
                        backgroundColor = normalBgColor
                        borderColor = normalBorderColor
                    }
                    delay(100L)
                }
            }

            else -> {
                backgroundColor = uiState.state.toBackgroundColor()
                borderColor = uiState.state.toBorderColor()
            }
        }
    }

    Box(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = SpaceMedium)
                .clip(RoundedCornerShape(RadiusFull))
                .border(
                    width = SpaceXXXS,
                    color = borderColor,
                    shape = RoundedCornerShape(RadiusFull)
                )
                .hazeEffect(hazeState, defaultHazeStyle)
                .background(
                    color = backgroundColor,
                    shape = RoundedCornerShape(RadiusFull)
                )
                .clickable(uiState.answerLabel.isNotEmpty()) {
                    onClick.invoke()
                }
                .padding(vertical = SpaceSmall, horizontal = SpaceLarge)
        ) {
            Text(
                uiState.answerLabel,
                style = typographySubtitle1,
                modifier = Modifier.align(Alignment.CenterStart).padding(end = SpaceXS),
                textAlign = TextAlign.Center,
                color = White
            )
            
            // Trigger glitch effect when answerText changes
            var answerTextGlitchTrigger by remember { mutableIntStateOf(0) }
            LaunchedEffect(uiState.answerText) {
                if (uiState.answerText.isNotEmpty()) {
                    answerTextGlitchTrigger++
                }
            }
            
            Text(
                uiState.answerText,
                style = typographySubtitle1,
                modifier = Modifier
                    .padding(vertical = SpaceSmall)
                    .align(Alignment.Center)
                    .qzdsGlitchEffect(
                        trigger = answerTextGlitchTrigger,
                        config = QzdsGlitchConfig(
                            slices = 10,
                            durationMillis = 500,
                            maxTranslation = 5f,
                            maxScale = 0.15f
                        )
                    ),
                textAlign = TextAlign.Center,
                color = White
            )
        }

        if (uiState.percentile != null && uiState.answerText.isNotEmpty()) {
            // Trigger glitch effect when percentile changes
            var glitchTrigger by remember { mutableIntStateOf(0) }
            LaunchedEffect(uiState.percentile) {
                glitchTrigger++
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(y = SpaceXS, x = -SpaceXS)
                    .wrapContentSize()
                    .clip(RoundedCornerShape(RadiusFull))
                    .background(
                        brush = Brush.horizontalGradient(listOf(Blue500, Mint500)),
                        shape = RoundedCornerShape(RadiusFull)
                    )
                    .border(
                        BorderStroke(
                            SpaceXXXS, White.copy(alpha = 0.1f)
                        ),
                        RoundedCornerShape(RadiusFull)
                    )
                    .padding(vertical = SpaceXS, horizontal = SpaceSmall)
                    .qzdsGlitchEffect(
                        trigger = glitchTrigger,
                        config = QzdsGlitchConfig(
                            slices = 15,
                            durationMillis = 400,
                            maxTranslation = 8f,
                            maxScale = 0.2f
                        )
                    )
            ) {
                QzDsAnimatedText(
                    text = "${uiState.percentile}%",
                    rollDurationMillis = 30L,
                    maxRollsPerChar = 8,
                    allowedChars = "0123456789%"
                ) { char ->
                    Text(
                        text = char.toString(),
                        style = typographySubtitle1,
                        textAlign = TextAlign.Center,
                        color = White
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun AnswerOptionPreview() {
    Box(Modifier.fillMaxSize()) {
        val hazeState = rememberHazeState()
        UniversalBackground(Modifier.fillMaxSize().hazeSource(hazeState))

        Column(
            Modifier.fillMaxWidth().wrapContentHeight().align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(SpaceXS),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnswerOption(
                modifier = Modifier.fillMaxWidth()
                    .wrapContentHeight(),
                uiState = AnswerOptionUiState(
                    answerLabel = "A",
                    answerText = "Answer Text Option"
                ), hazeState
            )
            AnswerOption(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                uiState = AnswerOptionUiState(
                    answerLabel = "A",
                    answerText = "Correct answer example",
                    state = AnswerState.CORRECT,
                ), hazeState
            )
            AnswerOption(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                uiState = AnswerOptionUiState(
                    answerLabel = "B",
                    answerText = "Wrong answer example",
                    state = AnswerState.INCORRECT,
                ), hazeState
            )
            AnswerOption(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                uiState = AnswerOptionUiState(
                    answerLabel = "B",
                    answerText = "Wrong answer example",
                    state = AnswerState.SELECTED,
                ), hazeState
            )
            AnswerOption(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                uiState = AnswerOptionUiState(
                    answerLabel = "B",
                    answerText = "Wrong answer example",
                    state = AnswerState.CORRECT,
                ), hazeState
            )
        }
    }
}

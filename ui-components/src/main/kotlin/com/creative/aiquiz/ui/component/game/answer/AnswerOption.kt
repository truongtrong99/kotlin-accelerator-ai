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
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay

@Composable
fun AnswerOption(
    modifier: Modifier = Modifier,
    uiState: AnswerOptionUiState,
    hazeState: HazeState,
    onClick: () -> Unit = {}
) {
    var backgroundColor by remember { mutableStateOf(QzdsPrimitiveColors.White) }
    var borderColor by remember { mutableStateOf(QzdsPrimitiveColors.White) }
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
                .padding(horizontal = QzdsPrimitiveSpacing.Md)
                .clip(QzdsPrimitiveShape.Full)
                .border(
                    width = QzdsPrimitiveSpacing.Xxxs,
                    color = borderColor,
                    shape = QzdsPrimitiveShape.Full
                )
                .hazeEffect(hazeState, defaultHazeStyle)
                .background(
                    color = backgroundColor,
                    shape = QzdsPrimitiveShape.Full
                )
                .clickable(uiState.answerLabel.isNotEmpty()) {
                    onClick.invoke()
                }
                .padding(vertical = QzdsPrimitiveSpacing.Sm, horizontal = QzdsPrimitiveSpacing.Lg)
        ) {
            Text(
                uiState.answerLabel,
                style = QzdsTheme.typography.subtitle1,
                modifier = Modifier.align(Alignment.CenterStart).padding(end = QzdsPrimitiveSpacing.Xs),
                textAlign = TextAlign.Center,
                color = QzdsPrimitiveColors.White
            )

            var answerTextGlitchTrigger by remember { mutableIntStateOf(0) }
            LaunchedEffect(uiState.answerText) {
                if (uiState.answerText.isNotEmpty()) {
                    answerTextGlitchTrigger++
                }
            }

            Text(
                uiState.answerText,
                style = QzdsTheme.typography.subtitle1,
                modifier = Modifier
                    .padding(vertical = QzdsPrimitiveSpacing.Sm)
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
                color = QzdsPrimitiveColors.White
            )
        }

        if (uiState.percentile != null && uiState.answerText.isNotEmpty()) {

            var glitchTrigger by remember { mutableIntStateOf(0) }
            LaunchedEffect(uiState.percentile) {
                glitchTrigger++
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(y = QzdsPrimitiveSpacing.Xs, x = -QzdsPrimitiveSpacing.Xs)
                    .wrapContentSize()
                    .clip(QzdsPrimitiveShape.Full)
                    .background(
                        brush = Brush.horizontalGradient(listOf(QzdsPrimitiveColors.Blue500, QzdsPrimitiveColors.Mint500)),
                        shape = QzdsPrimitiveShape.Full
                    )
                    .border(
                        BorderStroke(
                            QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.1f)
                        ),
                        QzdsPrimitiveShape.Full
                    )
                    .padding(vertical = QzdsPrimitiveSpacing.Xs, horizontal = QzdsPrimitiveSpacing.Sm)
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
                        style = QzdsTheme.typography.subtitle1,
                        textAlign = TextAlign.Center,
                        color = QzdsPrimitiveColors.White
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
            verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnswerOption(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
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
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                uiState = AnswerOptionUiState(
                    answerLabel = "B",
                    answerText = "Wrong answer example",
                    state = AnswerState.SELECTED,
                ), hazeState
            )
            AnswerOption(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                uiState = AnswerOptionUiState(
                    answerLabel = "B",
                    answerText = "Wrong answer example",
                    state = AnswerState.CORRECT,
                ), hazeState
            )
        }
    }
}

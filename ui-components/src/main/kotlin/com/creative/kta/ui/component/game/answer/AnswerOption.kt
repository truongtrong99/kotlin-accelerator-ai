package com.creative.kta.ui.component.game.answer

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.creative.kta.core.R
import com.creative.kta.ui.component.effect.QzdsGlitchConfig
import com.creative.kta.ui.component.effect.QzdsRippleConfig
import com.creative.kta.ui.component.effect.qzdsRipple
import com.creative.kta.ui.component.effect.qzdsGlitchEffect
import com.creative.kta.ui.component.text.QzDsAnimatedText
import com.creative.kta.ui.launcher.UniversalBackground
import com.creative.kta.ui.launcher.popup.defaultHazeStyle
import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveMotion
import com.creative.kta.theme.QzdsPrimitiveShape
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.theme.QzdsTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun AnswerOption(
    modifier: Modifier = Modifier,
    uiState: AnswerOptionUiState,
    hazeState: HazeState,
    onClick: () -> Unit = {}
) {
    val revealProgress = remember { Animatable(0f) }
    LaunchedEffect(uiState.state) {
        if (uiState.state == AnswerState.CORRECT) {
            revealProgress.snapTo(0.45f)
            repeat(2) {
                revealProgress.animateTo(1f, tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseDecelerate))
                revealProgress.animateTo(0.62f, tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseStandard))
            }
            revealProgress.animateTo(1f, tween(QzdsPrimitiveMotion.EMPHASIS, easing = QzdsPrimitiveMotion.EaseDecelerate))
        } else {
            revealProgress.snapTo(1f)
        }
    }

    val targetBg = uiState.state.toBackgroundColor()
    val targetBorder = uiState.state.toBorderColor()
    val idleBg = AnswerState.IDLE.toBackgroundColor()
    val idleBorder = AnswerState.IDLE.toBorderColor()

    val animatedBackgroundColor by animateColorAsState(
        targetValue = targetBg,
        animationSpec = tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseStandard),
        label = "answerBgColor"
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseStandard),
        label = "answerBorderColor"
    )
    val backgroundColor = if (uiState.state == AnswerState.CORRECT) {
        lerp(idleBg, targetBg, revealProgress.value)
    } else {
        animatedBackgroundColor
    }
    val borderColor = if (uiState.state == AnswerState.CORRECT) {
        lerp(idleBorder, targetBorder, revealProgress.value)
    } else {
        animatedBorderColor
    }

    val optionDescription = stringResource(R.string.answer_option_format, uiState.answerLabel, uiState.answerText)
    val stateDesc = when (uiState.state) {
        AnswerState.SELECTED -> stringResource(R.string.answer_state_selected)
        AnswerState.CORRECT -> stringResource(R.string.answer_state_correct)
        AnswerState.INCORRECT -> stringResource(R.string.answer_state_incorrect)
        AnswerState.IDLE -> null
    }
    val needsAnnouncement = uiState.state != AnswerState.IDLE

    Box(
        modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = optionDescription
                role = Role.Button
                if (stateDesc != null) {
                    stateDescription = stateDesc
                }
                if (needsAnnouncement) {
                    liveRegion = LiveRegionMode.Polite
                }
            }
    ) {
        var rippleTrigger by remember { mutableIntStateOf(0) }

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
                .qzdsRipple(
                    trigger = rippleTrigger,
                    config = QzdsRippleConfig(
                        color = QzdsPrimitiveColors.White.copy(alpha = 0.5f),
                        waveCount = 2,
                    )
                )
                .clickable(uiState.answerLabel.isNotEmpty()) {
                    rippleTrigger++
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

            var answerTextGlitchTrigger by remember(uiState.answerText) { mutableIntStateOf(0) }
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
                            slices = 6,
                            durationMillis = 650,
                            maxTranslation = 3f,
                            maxScale = 0.08f
                        )
                    ),
                textAlign = TextAlign.Center,
                color = QzdsPrimitiveColors.White
            )
        }

        if (uiState.percentile != null && uiState.answerText.isNotEmpty()) {

            var glitchTrigger by remember(uiState.percentile) { mutableIntStateOf(0) }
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
                            slices = 6,
                            durationMillis = 420,
                            maxTranslation = 4f,
                            maxScale = 0.08f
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

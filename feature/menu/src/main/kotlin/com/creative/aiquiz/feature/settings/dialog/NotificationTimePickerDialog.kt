package com.creative.aiquiz.feature.settings.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.core.R
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun NotificationTimePickerDialog(
    visible: Boolean,
    currentHour: Int,
    currentMinute: Int,
    hazeState: HazeState,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedHour by remember(currentHour) { mutableIntStateOf(currentHour) }
    var selectedMinute by remember(currentMinute) { mutableIntStateOf(currentMinute) }

    val onHourChanged: (Int) -> Unit = { selectedHour = it }
    val onMinuteChanged: (Int) -> Unit = { selectedMinute = it }

    val outerGradientBrush = remember {
        Brush.verticalGradient(listOf(QzdsPrimitiveColors.Purple600, QzdsPrimitiveColors.Purple50))
    }
    val outerBorderBrush = remember {
        Brush.verticalGradient(
            listOf(
                QzdsPrimitiveColors.White.copy(alpha = 0.3F),
                QzdsPrimitiveColors.White.copy(alpha = 0.1F)
            )
        )
    }

    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.fillMaxSize(),
        enter = fadeIn(tween(QzdsPrimitiveMotion.MEDIUM)),
        exit = fadeOut(tween(QzdsPrimitiveMotion.SHORT)),
        label = "notification_time_picker_dialog"
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .hazeEffect(hazeState, style = defaultHazeStyle),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(QzdsPrimitiveSpacing.Md)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .background(brush = outerGradientBrush, shape = QzdsPrimitiveShape.Lg)
                        .border(QzdsPrimitiveSpacing.Xxxs, brush = outerBorderBrush, QzdsPrimitiveShape.Lg)
                        .padding(QzdsPrimitiveSpacing.Md)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .background(
                                color = QzdsPrimitiveColors.White,
                                shape = QzdsPrimitiveShape.Lg
                            )
                            .border(
                                QzdsPrimitiveSpacing.Xxxs,
                                QzdsPrimitiveColors.White.copy(alpha = 0.2F),
                                QzdsPrimitiveShape.Lg
                            )
                    ) {
                        TimePickerHeader(Modifier.align(Alignment.TopCenter))

                        Column(
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .padding(top = QzdsPrimitiveSpacing.Xxl)
                                .padding(top = QzdsPrimitiveSpacing.Md)
                                .padding(horizontal = QzdsPrimitiveSpacing.Md)
                                .padding(bottom = QzdsPrimitiveSpacing.Sm),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            TimePickerWheels(
                                currentHour = currentHour,
                                currentMinute = currentMinute,
                                onHourChanged = onHourChanged,
                                onMinuteChanged = onMinuteChanged
                            )

                            Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm))

                            QzdsGameButton(
                                Modifier
                                    .fillMaxWidth()
                                    .height(QzdsPrimitiveIconSize.Xxl),
                                QzdsGameButtonUiState(text = stringResource(R.string.confirm), color = QzdsTheme.colors.primary, textGlow = true)
                            ) {
                                onConfirm(selectedHour, selectedMinute)
                            }
                            Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm))
                            QzdsGameButton(
                                Modifier
                                    .fillMaxWidth()
                                    .height(QzdsPrimitiveIconSize.Xxl),
                                QzdsGameButtonUiState(text = stringResource(R.string.cancel), color = QzdsPrimitiveColors.Red500)
                            ) {
                                onDismiss()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun NotificationTimePickerDialogPreview() {
    Box(
        Modifier
            .fillMaxSize()
            .background(QzdsPrimitiveColors.White)
    ) {
        val haze = rememberHazeState()
        Box(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        NotificationTimePickerDialog(
            visible = true,
            currentHour = 20,
            currentMinute = 30,
            hazeState = haze,
            onConfirm = { _, _ -> },
            onDismiss = {}
        )
    }
}

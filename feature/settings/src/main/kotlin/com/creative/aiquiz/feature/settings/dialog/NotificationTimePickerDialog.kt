package com.creative.aiquiz.feature.settings.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.feature.settings.screen.WheelPicker
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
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
import kotlinx.collections.immutable.toPersistentList

@Composable
fun NotificationTimePickerDialog(
    visible: Boolean,
    currentHour: Int,
    currentMinute: Int,
    hazeState: HazeState,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedHour by remember { mutableIntStateOf(currentHour) }
    var selectedMinute by remember { mutableIntStateOf(currentMinute) }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(easing = LinearEasing)),
        exit = fadeOut(animationSpec = tween(easing = LinearEasing))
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
                // Outer purple gradient container
                Box(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(QzdsPrimitiveColors.Purple600, QzdsPrimitiveColors.Purple50)
                            ),
                            shape = QzdsPrimitiveShape.Lg
                        )
                        .border(
                            QzdsPrimitiveSpacing.Xxxs,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    QzdsPrimitiveColors.White.copy(alpha = 0.3F),
                                    QzdsPrimitiveColors.White.copy(alpha = 0.1F)
                                )
                            ),
                            QzdsPrimitiveShape.Lg
                        )
                        .padding(QzdsPrimitiveSpacing.Md)
                ) {
                    // Inner white content container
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
                        // Yellow header strip
                        Row(
                            Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(QzdsPrimitiveSpacing.Xxl)
                                .background(
                                    QzdsPrimitiveColors.Yellow500,
                                    shape = QzdsTheme.bottomSheet.containerShape
                                )
                                .innerShadow(
                                    shape = QzdsTheme.bottomSheet.containerShape,
                                    shadow = Shadow(
                                        radius = QzdsPrimitiveSpacing.Sm2,
                                        color = QzdsPrimitiveColors.White.copy(alpha = 0.64F),
                                    )
                                )
                                .background(
                                    brush = object : ShaderBrush() {
                                        override fun createShader(size: Size): Shader {
                                            val biggerDimension =
                                                maxOf(size.height, size.width)
                                            return RadialGradientShader(
                                                colors = listOf(
                                                    QzdsPrimitiveColors.Yellow100.copy(alpha = 0.42F),
                                                    QzdsPrimitiveColors.Transparent
                                                ),
                                                center = size.center,
                                                radius = biggerDimension / 2.5f,
                                                colorStops = listOf(0f, 0.95f)
                                            )
                                        }
                                    },
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                stringResource(com.creative.aiquiz.feature.settings.R.string.notification_time),
                                color = QzdsPrimitiveColors.White,
                                style = QzdsTheme.typography.subtitle2.copy(
                                    shadow = androidx.compose.ui.graphics.Shadow(
                                        color = QzdsPrimitiveColors.White,
                                        blurRadius = 4f
                                    )
                                )
                            )
                            Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
                            AsyncImage(
                                model = R.drawable.ic_bell_notification,
                                contentDescription = null,
                                modifier = Modifier.size(QzdsPrimitiveIconSize.SmPlus)
                            )
                        }

                        // Content below header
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
                            // Time wheel pickers
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = QzdsPrimitiveSpacing.Sm),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                WheelPicker(
                                    items = remember { (0..23).map { "%02d".format(it) }.toPersistentList() },
                                    initialIndex = currentHour,
                                    onSelectedChanged = { selectedHour = it },
                                    modifier = Modifier.width(QzdsPrimitiveSpacing.Giant)
                                )

                                Text(
                                    ":",
                                    style = QzdsTheme.typography.h4,
                                    color = QzdsPrimitiveColors.Purple600,
                                    modifier = Modifier.padding(horizontal = QzdsPrimitiveSpacing.Sm)
                                )

                                WheelPicker(
                                    items = remember { (0..59).map { "%02d".format(it) }.toPersistentList() },
                                    initialIndex = currentMinute,
                                    onSelectedChanged = { selectedMinute = it },
                                    modifier = Modifier.width(QzdsPrimitiveSpacing.Giant)
                                )
                            }

                            Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm))

                            // Action buttons
                            Column(
                                Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
                            ) {
                                QzdsGameButton(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(QzdsPrimitiveIconSize.Xxl),
                                    QzdsGameButtonUiState(
                                        text = stringResource(com.creative.aiquiz.feature.settings.R.string.confirm),
                                        iconUrl = null,
                                        iconRes = null,
                                        color = QzdsTheme.colors.primary,
                                        textGlow = true
                                    )
                                ) {
                                    onConfirm(selectedHour, selectedMinute)
                                }

                                QzdsGameButton(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(QzdsPrimitiveIconSize.Xxl),
                                    QzdsGameButtonUiState(
                                        text = stringResource(com.creative.aiquiz.feature.settings.R.string.cancel),
                                        iconUrl = null,
                                        iconRes = null,
                                        color = QzdsPrimitiveColors.Red500,
                                        textGlow = false
                                    )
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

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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.feature.settings.screen.WheelPicker
import com.creative.aiquiz.theme.IconSizeSmallPlus
import com.creative.aiquiz.theme.IconSizeXXL
import com.creative.aiquiz.theme.Purple50
import com.creative.aiquiz.theme.Purple600
import com.creative.aiquiz.theme.Purple700
import com.creative.aiquiz.theme.RadiusLarge
import com.creative.aiquiz.theme.Red500
import com.creative.aiquiz.theme.SpaceMedium
import com.creative.aiquiz.theme.SpaceSmall
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.SpaceXXL
import com.creative.aiquiz.theme.SpaceXXXS
import com.creative.aiquiz.theme.Transparent
import com.creative.aiquiz.theme.White
import com.creative.aiquiz.theme.Yellow100
import com.creative.aiquiz.theme.Yellow500
import com.creative.aiquiz.theme.typographyH4
import com.creative.aiquiz.theme.typographySubtitle2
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
                    .padding(SpaceMedium)
            ) {
                // Outer purple gradient container
                Box(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Purple600, Purple50)
                            ),
                            shape = RoundedCornerShape(RadiusLarge)
                        )
                        .border(
                            SpaceXXXS,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    White.copy(alpha = 0.3F),
                                    White.copy(alpha = 0.1F)
                                )
                            ),
                            RoundedCornerShape(RadiusLarge)
                        )
                        .padding(SpaceMedium)
                ) {
                    // Inner white content container
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .background(
                                color = White,
                                shape = RoundedCornerShape(RadiusLarge)
                            )
                            .border(
                                SpaceXXXS,
                                White.copy(alpha = 0.2F),
                                RoundedCornerShape(RadiusLarge)
                            )
                    ) {
                        // Yellow header strip
                        Row(
                            Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(SpaceXXL)
                                .background(
                                    Yellow500,
                                    shape = RoundedCornerShape(
                                        RadiusLarge, RadiusLarge, 0.dp, 0.dp
                                    )
                                )
                                .innerShadow(
                                    shape = RoundedCornerShape(
                                        RadiusLarge, RadiusLarge, 0.dp, 0.dp
                                    ),
                                    shadow = Shadow(
                                        radius = 8.dp,
                                        color = White.copy(alpha = 0.64F),
                                    )
                                )
                                .background(
                                    brush = object : ShaderBrush() {
                                        override fun createShader(size: Size): Shader {
                                            val biggerDimension =
                                                maxOf(size.height, size.width)
                                            return RadialGradientShader(
                                                colors = listOf(
                                                    Yellow100.copy(alpha = 0.42F),
                                                    Transparent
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
                                color = White,
                                style = typographySubtitle2.copy(
                                    shadow = androidx.compose.ui.graphics.Shadow(
                                        color = White,
                                        blurRadius = 4f
                                    )
                                )
                            )
                            Spacer(Modifier.size(SpaceXS))
                            AsyncImage(
                                model = R.drawable.ic_bell_notification,
                                contentDescription = null,
                                modifier = Modifier.size(IconSizeSmallPlus)
                            )
                        }

                        // Content below header
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .padding(top = SpaceXXL)
                                .padding(top = SpaceMedium)
                                .padding(horizontal = SpaceMedium)
                                .padding(bottom = SpaceSmall),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Time wheel pickers
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = SpaceSmall),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                WheelPicker(
                                    items = remember { (0..23).map { "%02d".format(it) }.toPersistentList() },
                                    initialIndex = currentHour,
                                    onSelectedChanged = { selectedHour = it },
                                    modifier = Modifier.width(80.dp)
                                )

                                Text(
                                    ":",
                                    style = typographyH4,
                                    color = Purple600,
                                    modifier = Modifier.padding(horizontal = SpaceSmall)
                                )

                                WheelPicker(
                                    items = remember { (0..59).map { "%02d".format(it) }.toPersistentList() },
                                    initialIndex = currentMinute,
                                    onSelectedChanged = { selectedMinute = it },
                                    modifier = Modifier.width(80.dp)
                                )
                            }

                            Spacer(Modifier.height(SpaceSmall))

                            // Action buttons
                            Column(
                                Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(SpaceSmall)
                            ) {
                                QzdsGameButton(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(IconSizeXXL),
                                    QzdsGameButtonUiState(
                                        text = stringResource(com.creative.aiquiz.feature.settings.R.string.confirm),
                                        iconUrl = null,
                                        iconRes = null,
                                        color = Purple700,
                                        textGlow = true
                                    )
                                ) {
                                    onConfirm(selectedHour, selectedMinute)
                                }

                                QzdsGameButton(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(IconSizeXXL),
                                    QzdsGameButtonUiState(
                                        text = stringResource(com.creative.aiquiz.feature.settings.R.string.cancel),
                                        iconUrl = null,
                                        iconRes = null,
                                        color = Red500,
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
            .background(White)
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

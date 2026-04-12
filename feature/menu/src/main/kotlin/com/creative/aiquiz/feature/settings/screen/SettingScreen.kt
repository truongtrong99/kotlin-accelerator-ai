package com.creative.aiquiz.feature.settings.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.settings.SettingType
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import kotlinx.collections.immutable.persistentListOf

@Composable
internal fun SettingsCard(
    uiState: SettingScreenUiState,
    onSettingToggle: (SettingItem.SettingItemSwitchUiState) -> Unit = {},
    onTimePickerClick: (SettingItem.SettingItemTimePickerUiState) -> Unit = {},
    onActionClick: (SettingItem.SettingItemActionUiState) -> Unit = {},
    onSaveSettings: () -> Unit = {}
) {
    Box(Modifier.padding(QzdsPrimitiveSpacing.Sm)) {
        // Outer purple gradient container
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(colors = listOf(QzdsPrimitiveColors.Purple600, QzdsPrimitiveColors.Purple50)),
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
                    .background(color = QzdsPrimitiveColors.White, shape = QzdsPrimitiveShape.Lg)
                    .border(QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.2F), QzdsPrimitiveShape.Lg)
            ) {
                // Yellow header strip with title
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
                            brush = remember { object : ShaderBrush() {
                                override fun createShader(size: Size): Shader {
                                    val biggerDimension = maxOf(size.height, size.width)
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
                            } },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        stringResource(R.string.settings).uppercase(),
                        Modifier,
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
                        model = R.drawable.ic_setting,
                        contentDescription = stringResource(R.string.settings_icon),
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
                        .padding(bottom = QzdsPrimitiveSpacing.Sm)
                ) {
                    uiState.listSettingItems.forEach { item ->
                        when (item) {
                            is SettingItem.SettingItemSwitchUiState -> {
                                SettingItemSwitch(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = QzdsPrimitiveSpacing.Xs),
                                    item
                                ) { toggledItem ->
                                    onSettingToggle(toggledItem)
                                }
                            }

                            is SettingItem.SettingItemTimePickerUiState -> {
                                SettingItemTimePicker(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = QzdsPrimitiveSpacing.Xs),
                                    item
                                ) {
                                    onTimePickerClick(item)
                                }
                            }

                            is SettingItem.SettingItemActionUiState -> {
                                SettingItemAction(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = QzdsPrimitiveSpacing.Xs),
                                    item
                                ) { onActionClick(item) }
                            }
                        }
                    }

                    Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm))

                    QzdsGameButton(
                        Modifier
                            .fillMaxWidth()
                            .height(QzdsPrimitiveIconSize.Xxl),
                        QzdsGameButtonUiState(
                            text = stringResource(R.string.save_settings).uppercase(),
                            iconUrl = null,
                            iconRes = null,
                            color = QzdsTheme.colors.primary,
                            textGlow = true
                        )
                    ) {
                        onSaveSettings()
                    }

                    if (uiState.appVersion.isNotEmpty()) {
                        Spacer(Modifier.height(QzdsPrimitiveSpacing.Md))
                        Text(
                            text = "v${uiState.appVersion}",
                            style = QzdsTheme.typography.caption1,
                            color = QzdsPrimitiveColors.Black600.copy(alpha = 0.5f),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SettingsCardPreview() {
    SettingsCard(
        uiState = SettingScreenUiState(
            listSettingItems = persistentListOf(
                SettingItem.SettingItemSwitchUiState(R.drawable.ic_speaker, "Sound Effects", true, SettingType.SOUND),
                SettingItem.SettingItemSwitchUiState(R.drawable.ic_music, "Background Music", false, SettingType.MUSIC),
                SettingItem.SettingItemSwitchUiState(R.drawable.ic_vibration, "Haptic Feedback", true, SettingType.HAPTIC),
                SettingItem.SettingItemSwitchUiState(R.drawable.ic_bell_notification, "Notifications", true, SettingType.NOTIFICATIONS),
                SettingItem.SettingItemTimePickerUiState(R.drawable.ic_filter, "Notification Time", 20, 0, SettingType.NOTIFICATIONS),
            )
        )
    )
}

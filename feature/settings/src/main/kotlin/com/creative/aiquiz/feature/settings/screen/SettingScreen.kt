package com.creative.aiquiz.feature.settings.screen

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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.feature.settings.SettingType
import com.creative.aiquiz.theme.IconSizeSmallPlus
import com.creative.aiquiz.theme.IconSizeXXL
import com.creative.aiquiz.theme.Purple50
import com.creative.aiquiz.theme.Purple600
import com.creative.aiquiz.theme.Purple700
import com.creative.aiquiz.theme.RadiusLarge
import com.creative.aiquiz.theme.SpaceMedium
import com.creative.aiquiz.theme.SpaceSmall
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.SpaceXXL
import com.creative.aiquiz.theme.SpaceXXXS
import com.creative.aiquiz.theme.Transparent
import com.creative.aiquiz.theme.White
import com.creative.aiquiz.theme.Yellow100
import com.creative.aiquiz.theme.Yellow500
import com.creative.aiquiz.theme.typographySubtitle2
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import kotlinx.collections.immutable.persistentListOf

@Composable
fun SettingScreen(
    modifier: Modifier,
    uiState: SettingScreenUiState,
    onSettingToggle: (SettingItem.SettingItemSwitchUiState) -> Unit = {},
    onTimePickerClick: (SettingItem.SettingItemTimePickerUiState) -> Unit = {},
    onSaveSettings: () -> Unit = {}
) {
    Box(modifier) {
        UniversalBackground(Modifier.fillMaxSize())

        // Centered floating settings card
        Box(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(horizontal = SpaceMedium)
        ) {
            SettingsCard(
                uiState = uiState,
                onSettingToggle = onSettingToggle,
                onTimePickerClick = onTimePickerClick,
                onSaveSettings = onSaveSettings
            )
        }
    }
}

@Composable
private fun SettingsCard(
    uiState: SettingScreenUiState,
    onSettingToggle: (SettingItem.SettingItemSwitchUiState) -> Unit = {},
    onTimePickerClick: (SettingItem.SettingItemTimePickerUiState) -> Unit = {},
    onSaveSettings: () -> Unit = {}
) {
    Box(Modifier.padding(SpaceSmall)) {
        // Outer purple gradient container
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(colors = listOf(Purple600, Purple50)),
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
                    .background(color = White, shape = RoundedCornerShape(RadiusLarge))
                    .border(SpaceXXXS, White.copy(alpha = 0.2F), RoundedCornerShape(RadiusLarge))
            ) {
                // Yellow header strip with title
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(SpaceXXL)
                        .background(
                            Yellow500,
                            shape = RoundedCornerShape(RadiusLarge, RadiusLarge, 0.dp, 0.dp)
                        )
                        .innerShadow(
                            shape = RoundedCornerShape(RadiusLarge, RadiusLarge, 0.dp, 0.dp),
                            shadow = Shadow(
                                radius = 8.dp,
                                color = White.copy(alpha = 0.64F),
                            )
                        )
                        .background(
                            brush = remember { object : ShaderBrush() {
                                override fun createShader(size: Size): Shader {
                                    val biggerDimension = maxOf(size.height, size.width)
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
                            } },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        stringResource(R.string.settings).uppercase(),
                        Modifier,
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
                        model = R.drawable.ic_setting,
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
                        .padding(bottom = SpaceSmall)
                ) {
                    uiState.listSettingItems.forEach { item ->
                        when (item) {
                            is SettingItem.SettingItemSwitchUiState -> {
                                SettingItemSwitch(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = SpaceXS),
                                    item
                                ) { toggledItem ->
                                    onSettingToggle(toggledItem)
                                }
                            }

                            is SettingItem.SettingItemTimePickerUiState -> {
                                SettingItemTimePicker(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = SpaceXS),
                                    item
                                ) {
                                    onTimePickerClick(item)
                                }
                            }
                            else -> {}
                        }
                    }

                    Spacer(Modifier.height(SpaceSmall))

                    QzdsGameButton(
                        Modifier
                            .fillMaxWidth()
                            .height(IconSizeXXL),
                        QzdsGameButtonUiState(
                            text = stringResource(R.string.save_settings).uppercase(),
                            iconUrl = null,
                            iconRes = null,
                            color = Purple700,
                            textGlow = true
                        )
                    ) {
                        onSaveSettings()
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun SettingScreenPreview() {
    SettingScreen(Modifier.fillMaxSize(), SettingScreenUiState(
        listSettingItems = persistentListOf(
            SettingItem.SettingItemSwitchUiState(R.drawable.ic_speaker, "Sound Effects", true, SettingType.SOUND),
            SettingItem.SettingItemSwitchUiState(R.drawable.ic_music, "Background Music", false, SettingType.MUSIC),
            SettingItem.SettingItemSwitchUiState(R.drawable.ic_bell_notification, "Notifications", true, SettingType.NOTIFICATIONS),
            SettingItem.SettingItemTimePickerUiState(R.drawable.ic_filter, "Notification Time", 20, 0, SettingType.NOTIFICATIONS),
        )
    ))
}

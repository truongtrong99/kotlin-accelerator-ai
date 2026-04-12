package com.creative.aiquiz.feature.settings.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.settings.SettingType
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

@Composable
fun SettingItemSwitch(
    modifier: Modifier,
    uiState: SettingItem.SettingItemSwitchUiState,
    onClick: (SettingItem.SettingItemSwitchUiState) -> Unit = {}
) {
    Row(
        modifier
            .background(
                color = QzdsPrimitiveColors.Grey100.copy(alpha = 0.5f),
                shape = QzdsPrimitiveShape.Md
            )
            .border(
                QzdsPrimitiveSpacing.Xxxs,
                color = QzdsPrimitiveColors.Purple100.copy(alpha = 0.3f),
                shape = QzdsPrimitiveShape.Md
            )
            .padding(horizontal = QzdsPrimitiveSpacing.Sm, vertical = QzdsPrimitiveSpacing.Xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
    ) {
        // Premium icon with gradient background
        val gradientStart by animateColorAsState(
            targetValue = if (uiState.isEnabled) QzdsPrimitiveColors.Purple500 else QzdsPrimitiveColors.Grey100,
            animationSpec = tween(durationMillis = QzdsPrimitiveMotion.LONG),
            label = "gradientStart"
        )
        val gradientEnd by animateColorAsState(
            targetValue = if (uiState.isEnabled) QzdsPrimitiveColors.Purple600 else QzdsPrimitiveColors.Grey100.copy(alpha = 0.8f),
            animationSpec = tween(durationMillis = QzdsPrimitiveMotion.LONG),
            label = "gradientEnd"
        )

        Box(
            Modifier
                .size(QzdsPrimitiveIconSize.Xl)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(gradientStart, gradientEnd)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = uiState.iconRes,
                contentDescription = uiState.text,
                modifier = Modifier.size(QzdsPrimitiveIconSize.SmPlus)
            )
        }

        Text(
            uiState.text,
            Modifier.weight(1F),
            style = QzdsTheme.typography.body1,
            color = QzdsPrimitiveColors.Black600
        )

        Switch(
            checked = uiState.isEnabled,
            onCheckedChange = { onClick(uiState) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = QzdsPrimitiveColors.White,
                uncheckedThumbColor = QzdsPrimitiveColors.White,
                checkedTrackColor = QzdsPrimitiveColors.Yellow500,
                uncheckedTrackColor = QzdsPrimitiveColors.Grey100,
                checkedBorderColor = QzdsPrimitiveColors.Yellow600,
                uncheckedBorderColor = QzdsPrimitiveColors.Grey100,
            )
        )
    }
}

@Preview
@Composable
fun SettingItemSwitchPreview() {
    Column(
        Modifier
            .background(QzdsPrimitiveColors.White)
            .padding(QzdsPrimitiveSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
    ) {
        SettingItemSwitch(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            SettingItem.SettingItemSwitchUiState(R.drawable.ic_speaker, "Sound Effects", true, SettingType.SOUND)
        )

        SettingItemSwitch(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            SettingItem.SettingItemSwitchUiState(R.drawable.ic_music, "Background Music", false, SettingType.MUSIC)
        )

        SettingItemSwitch(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            SettingItem.SettingItemSwitchUiState(R.drawable.ic_bell_notification, "Notifications", true, SettingType.NOTIFICATIONS)
        )
    }
}

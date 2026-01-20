package com.creative.aiquiz.ui.launcher.setting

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.theme.Black600
import com.creative.aiquiz.ui.theme.Grey100
import com.creative.aiquiz.ui.theme.Purple100
import com.creative.aiquiz.ui.theme.Purple500
import com.creative.aiquiz.ui.theme.Purple600
import com.creative.aiquiz.ui.theme.RadiusMedium
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.Yellow500
import com.creative.aiquiz.ui.theme.Yellow600
import com.creative.aiquiz.ui.theme.typographyBody1
import com.creative.aiquiz.ui.viewmodel.SettingType

/**
 * Premium setting item switch with sleek design.
 * Features gradient icon background and refined styling.
 *
 * Created by dan on 28/9/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
fun SettingItemSwitch(
    modifier: Modifier,
    uiState: SettingItem.SettingItemSwitchUiState,
    onClick: (SettingItem.SettingItemSwitchUiState) -> Unit = {}
) {
    Row(
        modifier
            .background(
                color = Grey100.copy(alpha = 0.5f),
                shape = RoundedCornerShape(RadiusMedium)
            )
            .border(
                SpaceXXXS,
                color = Purple100.copy(alpha = 0.3f),
                shape = RoundedCornerShape(RadiusMedium)
            )
            .padding(horizontal = SpaceSmall, vertical = SpaceXS),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpaceSmall)
    ) {
        // Premium icon with gradient background
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (uiState.isEnabled) {
                            listOf(Purple500, Purple600)
                        } else {
                            listOf(Grey100, Grey100.copy(alpha = 0.8f))
                        }
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = uiState.iconRes,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }

        // Setting label
        Text(
            uiState.text,
            Modifier.weight(1F),
            style = typographyBody1,
            color = Black600
        )

        // Premium switch
        Switch(
            checked = uiState.isEnabled,
            onCheckedChange = { onClick(uiState) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = White,
                uncheckedThumbColor = White,
                checkedTrackColor = Yellow500,
                uncheckedTrackColor = Grey100,
                checkedBorderColor = Yellow600,
                uncheckedBorderColor = Grey100,
            )
        )
    }
}

@Preview
@Composable
fun SettingItemSwitchPreview() {
    Column(
        Modifier
            .background(White)
            .padding(SpaceMedium),
        verticalArrangement = Arrangement.spacedBy(SpaceSmall)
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

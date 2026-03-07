package com.creative.aiquiz.feature.settings.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.creative.aiquiz.feature.settings.SettingType
import com.creative.aiquiz.theme.Black600
import com.creative.aiquiz.theme.Grey100
import com.creative.aiquiz.theme.Purple100
import com.creative.aiquiz.theme.Purple500
import com.creative.aiquiz.theme.Purple600
import com.creative.aiquiz.theme.RadiusMedium
import com.creative.aiquiz.theme.SpaceMedium
import com.creative.aiquiz.theme.SpaceSmall
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.SpaceXXXS
import com.creative.aiquiz.theme.White
import com.creative.aiquiz.theme.Yellow500
import com.creative.aiquiz.theme.typographyBody1
import com.creative.aiquiz.theme.typographySubtitle2

@Composable
fun SettingItemTimePicker(
    modifier: Modifier,
    uiState: SettingItem.SettingItemTimePickerUiState,
    onClick: () -> Unit = {}
) {
    Row(
        modifier
            .clickable { onClick() }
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
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Purple500, Purple600)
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

        Text(
            uiState.text,
            Modifier.weight(1F),
            style = typographyBody1,
            color = Black600
        )

        Box(
            Modifier
                .background(
                    color = Yellow500,
                    shape = RoundedCornerShape(RadiusMedium)
                )
                .padding(horizontal = SpaceSmall, vertical = SpaceXS),
            contentAlignment = Alignment.Center
        ) {
            Text(
                uiState.formattedTime,
                style = typographySubtitle2,
                color = White
            )
        }
    }
}

@Preview
@Composable
fun SettingItemTimePickerPreview() {
    Column(
        Modifier
            .background(White)
            .padding(SpaceMedium),
        verticalArrangement = Arrangement.spacedBy(SpaceSmall)
    ) {
        SettingItemTimePicker(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            SettingItem.SettingItemTimePickerUiState(
                R.drawable.ic_bell_notification, "Notification Time", 20, 0, SettingType.NOTIFICATIONS
            )
        )
    }
}

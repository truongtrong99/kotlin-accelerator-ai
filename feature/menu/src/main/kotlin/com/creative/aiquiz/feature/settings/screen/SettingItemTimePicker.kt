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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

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
        Box(
            Modifier
                .size(QzdsPrimitiveIconSize.Xl)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(QzdsPrimitiveColors.Purple500, QzdsPrimitiveColors.Purple600)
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

        Box(
            Modifier
                .background(
                    color = QzdsPrimitiveColors.Yellow500,
                    shape = QzdsPrimitiveShape.Md
                )
                .padding(horizontal = QzdsPrimitiveSpacing.Sm, vertical = QzdsPrimitiveSpacing.Xs),
            contentAlignment = Alignment.Center
        ) {
            Text(
                uiState.formattedTime,
                style = QzdsTheme.typography.subtitle2,
                color = QzdsPrimitiveColors.White
            )
        }
    }
}

@Preview
@Composable
fun SettingItemTimePickerPreview() {
    Column(
        Modifier
            .background(QzdsPrimitiveColors.White)
            .padding(QzdsPrimitiveSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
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

package com.creative.aiquiz.ui.component.avatar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.core.R
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.theme.UiComponentsTheme

@Composable
fun QzdsAvatarLevel(
    modifier: Modifier,
    uiState: UserProfileUiState
) {
    Row(
        modifier
            .background(
                Brush.linearGradient(
                    listOf(QzdsPrimitiveColors.Mint200.copy(alpha = 0.6F), QzdsPrimitiveColors.Blue100.copy(alpha = 0.2F))
                ), QzdsPrimitiveShape.Full
            )
            .border(
                QzdsPrimitiveSpacing.Xxs, Brush.linearGradient(
                    listOf(QzdsPrimitiveColors.Blue100.copy(alpha = 0.6F), QzdsPrimitiveColors.Mint200.copy(alpha = 0.2F))
                ), QzdsPrimitiveShape.Full
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        AsyncImage(R.drawable.ic_level, contentDescription = stringResource(R.string.player_level), modifier = Modifier.size(QzdsPrimitiveIconSize.SmPlus))
        Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
        Text(stringResource(R.string.lv, uiState.level.toInt()), style = QzdsTheme.typography.body2Bold, color = QzdsPrimitiveColors.White)
    }
}

@Preview
@Composable
fun AvatarLevelPreview() {
    UiComponentsTheme {
        QzdsAvatarLevel(
            Modifier
                .padding(QzdsPrimitiveSpacing.Sm)
                .width(200.dp)
                .height(35.dp),
            UserProfileUiState(
                name = "Username",
                level = 12L,
                avatarUrl = null,
                tier = UserProfileTier.MY_PROFILE,
                percentile = 0.5F, totalMoney = ""
            )
        )
    }
}

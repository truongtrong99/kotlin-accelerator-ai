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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import com.creative.aiquiz.theme.Blue100
import com.creative.aiquiz.theme.IconSizeSmallPlus
import com.creative.aiquiz.theme.UiComponentsTheme
import com.creative.aiquiz.theme.Mint200
import com.creative.aiquiz.theme.RadiusFull
import com.creative.aiquiz.theme.SpaceSmall
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.SpaceXXS
import com.creative.aiquiz.theme.White
import com.creative.aiquiz.theme.typographyBody2Bold

@Composable
fun QzdsAvatarLevel(
    modifier: Modifier,
    uiState: UserProfileUiState
) {
    Row(
        modifier
            .background(
                Brush.linearGradient(
                    listOf(Mint200.copy(alpha = 0.6F), Blue100.copy(alpha = 0.2F))
                ), RoundedCornerShape(RadiusFull)
            )
            .border(
                SpaceXXS, Brush.linearGradient(
                    listOf(Blue100.copy(alpha = 0.6F), Mint200.copy(alpha = 0.2F))
                ), RoundedCornerShape(RadiusFull)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        AsyncImage(R.drawable.ic_level, null, modifier = Modifier.size(IconSizeSmallPlus))
        Spacer(Modifier.size(SpaceXS))
        Text(uiState.level, style = typographyBody2Bold, color = White)
    }
}

@Preview
@Composable
fun AvatarLevelPreview() {
    UiComponentsTheme {
        QzdsAvatarLevel(
            Modifier
                .padding(SpaceSmall)
                .width(200.dp)
                .height(35.dp),
            UserProfileUiState(
                name = "Username",
                level = "LEVEL 12",
                avatarUrl = null,
                tier = UserProfileTier.MY_PROFILE.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
    }
}
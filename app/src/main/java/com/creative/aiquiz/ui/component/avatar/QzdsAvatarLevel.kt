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
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import com.creative.aiquiz.ui.theme.Blue100
import com.creative.aiquiz.ui.theme.IconSizeSmallPlus
import com.creative.aiquiz.ui.theme.AppTheme
import com.creative.aiquiz.ui.theme.Mint200
import com.creative.aiquiz.ui.theme.RadiusFull
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.typographyBody2Bold

/**
 * Created by dan on 27/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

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
    AppTheme {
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
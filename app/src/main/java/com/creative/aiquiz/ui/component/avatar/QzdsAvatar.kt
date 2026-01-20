package com.creative.aiquiz.ui.component.avatar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import com.creative.aiquiz.ui.theme.Blue500
import com.creative.aiquiz.ui.theme.Grey200
import com.creative.aiquiz.ui.theme.IconSizeHuge
import com.creative.aiquiz.ui.theme.Mint500
import com.creative.aiquiz.ui.theme.Purple50
import com.creative.aiquiz.ui.theme.Purple700
import com.creative.aiquiz.ui.theme.RadiusFull
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.White300
import com.creative.aiquiz.ui.theme.Yellow200
import com.creative.aiquiz.ui.theme.Yellow600
import com.creative.aiquiz.ui.theme.Yellow900
import com.creative.aiquiz.utils.progressBorder
import com.creative.aiquiz.utils.pxToDp

/**
 * Created by dan on 27/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
fun QzdsAvatar(
    modifier: Modifier,
    uiState: UserProfileUiState
) {
    var fullAvatarSize by remember { mutableFloatStateOf(1F) }
    var gradientBorder by remember { mutableFloatStateOf(1F) }
    val density = LocalDensity.current

    // Animated progress value (survives configuration changes)
    val animatedProgress = rememberSaveable(
        saver = Saver<Animatable<Float, *>, Float>(
            save = { it.value },
            restore = { Animatable(it) }
        )
    ) { Animatable(0f) }

    // Animate progress when percentile changes
    LaunchedEffect(uiState.percentile) {
        animatedProgress.animateTo(
            targetValue = uiState.percentile,
            animationSpec = tween(durationMillis = 500, delayMillis = 100)
        )
    }

    val tierColors = when (uiState.tier) {
        UserProfileTier.MY_PROFILE.displayName -> listOf(Mint500, Blue500)
        UserProfileTier.GOLD.displayName -> listOf(Yellow600, Yellow200, Yellow900)
        UserProfileTier.SILVER.displayName -> listOf(Grey200, White300)
        UserProfileTier.BRONZE.displayName -> listOf(Color(0xFFFDA13F), Color(0xFFFF6A01))
        else -> listOf(White.copy(alpha = 0.2F), White.copy(alpha = 0.1F))
    }

    Box(
        modifier
            .onGloballyPositioned {
                fullAvatarSize = it.size.width * 1F
                gradientBorder = (fullAvatarSize * 0.08F).coerceAtLeast(5F).coerceAtMost(12F)
            }
            // Background track border (unfilled portion)
            .border(
                BorderStroke(gradientBorder.pxToDp(density.density), Brush.verticalGradient(tierColors.map { it.copy(alpha = 0.25F) })),
                CircleShape
            )
            // Progress border (fills based on animated percentile)
            .progressBorder(
                progress = animatedProgress.value,
                colors = tierColors,
                strokeWidth = gradientBorder.pxToDp(density.density),
                cornerRadius = RadiusFull
            )
            .padding((gradientBorder * 1.8F).pxToDp(density.density))
    ) {
        Box(
            Modifier.fillMaxSize().background(
                brush = Brush.linearGradient(listOf(Purple700, Purple50)), shape = CircleShape
            ).clip(CircleShape)
        )

        val context = LocalContext.current
        if (uiState.avatarUrl?.isNotEmpty() == true) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(uiState.avatarUrl)
                    .size(fullAvatarSize.toInt())
                    .build(),
                null,
                Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Inside
            )
        } else {
            AsyncImage(
                R.drawable.ic_smile,
                null,
                Modifier.align(Alignment.Center)
                    .size((fullAvatarSize * 0.42F).pxToDp(density.density))
                    .clip(CircleShape),
                contentScale = ContentScale.Inside
            )
        }
    }
}

@Preview
@Composable
fun QzdsAvatarPreview() {
    Column(
        modifier = Modifier.padding(SpaceXS),
        verticalArrangement = Arrangement.spacedBy(SpaceXS)
    ) {
        QzdsAvatar(
            Modifier.size(IconSizeHuge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan",
                level = "CẤP 100",
                tier = UserProfileTier.MY_PROFILE.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
        QzdsAvatar(
            Modifier.size(IconSizeHuge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan", level = "CẤP 100", tier = UserProfileTier.GOLD.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
        QzdsAvatar(
            Modifier.size(IconSizeHuge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan", level = "CẤP 100", tier = UserProfileTier.SILVER.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
        QzdsAvatar(
            Modifier.size(IconSizeHuge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan", level = "CẤP 100", tier = UserProfileTier.BRONZE.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
        QzdsAvatar(
            Modifier.size(IconSizeHuge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan", level = "CẤP 100", tier = UserProfileTier.NORMAL.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
    }
}
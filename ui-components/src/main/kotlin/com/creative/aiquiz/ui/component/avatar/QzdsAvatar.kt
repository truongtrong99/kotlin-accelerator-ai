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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.ui.util.progressBorder
import com.creative.aiquiz.ui.util.pxToDp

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
            animationSpec = tween(durationMillis = QzdsPrimitiveMotion.Slow, delayMillis = 100)
        )
    }

    val tierColors = when (uiState.tier) {
        UserProfileTier.MY_PROFILE.displayName -> listOf(QzdsPrimitiveColors.Mint500, QzdsPrimitiveColors.Blue500)
        UserProfileTier.GOLD.displayName -> listOf(QzdsPrimitiveColors.Yellow600, QzdsPrimitiveColors.Yellow200, QzdsPrimitiveColors.Yellow900)
        UserProfileTier.SILVER.displayName -> listOf(QzdsPrimitiveColors.Grey200, QzdsPrimitiveColors.White300)
        UserProfileTier.BRONZE.displayName -> listOf(QzdsPrimitiveColors.Bronze, QzdsPrimitiveColors.BronzeDark)
        else -> listOf(QzdsPrimitiveColors.White.copy(alpha = 0.2F), QzdsPrimitiveColors.White.copy(alpha = 0.1F))
    }

    Box(
        modifier
            .onGloballyPositioned {
                fullAvatarSize = it.size.width * 1F
                gradientBorder = (fullAvatarSize * 0.08F).coerceAtLeast(5F).coerceAtMost(12F)
            }
            .border(
                BorderStroke(gradientBorder.pxToDp(density.density), Brush.verticalGradient(tierColors.map { it.copy(alpha = 0.25F) })),
                CircleShape
            )
            .progressBorder(
                progress = animatedProgress.value,
                colors = tierColors,
                strokeWidth = gradientBorder.pxToDp(density.density),
                cornerRadius = 999.dp
            )
            .padding((gradientBorder * 1.8F).pxToDp(density.density))
    ) {
        Box(
            Modifier.fillMaxSize().background(
                brush = Brush.linearGradient(listOf(QzdsPrimitiveColors.Purple700, QzdsPrimitiveColors.Purple50)), shape = CircleShape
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
        modifier = Modifier.padding(QzdsPrimitiveSpacing.Xs),
        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs)
    ) {
        QzdsAvatar(
            Modifier.size(QzdsPrimitiveIconSize.Huge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan",
                level = "CẤP 100",
                tier = UserProfileTier.MY_PROFILE.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
        QzdsAvatar(
            Modifier.size(QzdsPrimitiveIconSize.Huge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan", level = "CẤP 100", tier = UserProfileTier.GOLD.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
        QzdsAvatar(
            Modifier.size(QzdsPrimitiveIconSize.Huge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan", level = "CẤP 100", tier = UserProfileTier.SILVER.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
        QzdsAvatar(
            Modifier.size(QzdsPrimitiveIconSize.Huge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan", level = "CẤP 100", tier = UserProfileTier.BRONZE.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
        QzdsAvatar(
            Modifier.size(QzdsPrimitiveIconSize.Huge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan", level = "CẤP 100", tier = UserProfileTier.NORMAL.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
    }
}

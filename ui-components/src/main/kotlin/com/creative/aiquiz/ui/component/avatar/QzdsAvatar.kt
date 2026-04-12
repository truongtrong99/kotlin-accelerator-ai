package com.creative.aiquiz.ui.component.avatar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.creative.aiquiz.core.R
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import com.creative.aiquiz.ui.util.progressBorder
import com.creative.aiquiz.ui.util.pxToDp

private const val BORDER_WIDTH_RATIO = 0.08F
private const val BORDER_MIN_PX = 5F
private const val BORDER_MAX_PX = 12F
private const val BORDER_TRACK_ALPHA = 0.25F
private const val BORDER_PADDING_MULTIPLIER = 1.8F
private val FULL_CIRCLE_RADIUS = 999.dp
private val AVATAR_BACKGROUND = listOf(QzdsPrimitiveColors.Purple700, QzdsPrimitiveColors.Purple50)

@Composable
fun QzdsAvatar(
    modifier: Modifier,
    uiState: UserProfileUiState
) {
    var fullAvatarSize by remember { mutableFloatStateOf(1F) }
    var gradientBorder by remember { mutableFloatStateOf(1F) }
    val density = LocalDensity.current

    val animatedProgress = rememberSaveable(
        saver = Saver<Animatable<Float, *>, Float>(
            save = { it.value },
            restore = { Animatable(it) }
        )
    ) { Animatable(0f) }

    LaunchedEffect(uiState) {
        animatedProgress.animateTo(
            targetValue = uiState.percentile,
            animationSpec = tween(durationMillis = QzdsPrimitiveMotion.SLOW, delayMillis = QzdsPrimitiveMotion.SHORT)
        )
    }

    Box(
        modifier
            .onGloballyPositioned {
                fullAvatarSize = it.size.width * 1F
                gradientBorder = (fullAvatarSize * BORDER_WIDTH_RATIO).coerceIn(BORDER_MIN_PX, BORDER_MAX_PX)
            }
            .border(
                BorderStroke(
                    gradientBorder.pxToDp(density.density),
                    Brush.verticalGradient(uiState.tier.borderColors.map { it.copy(alpha = BORDER_TRACK_ALPHA) })
                ),
                CircleShape
            )
            .progressBorder(
                progress = animatedProgress.value,
                colors = uiState.tier.borderColors,
                strokeWidth = gradientBorder.pxToDp(density.density),
                cornerRadius = FULL_CIRCLE_RADIUS
            )
            .padding((gradientBorder * BORDER_PADDING_MULTIPLIER).pxToDp(density.density))
    ) {
        Box(
            Modifier.fillMaxSize().background(
                brush = Brush.linearGradient(AVATAR_BACKGROUND), shape = CircleShape
            ).clip(CircleShape)
        )

        val context = LocalContext.current
        AsyncImage(
            model = if (uiState.avatarUrl?.isNotEmpty() == true) {
                ImageRequest.Builder(context)
                    .data(uiState.avatarUrl)
                    .size(fullAvatarSize.toInt())
                    .build()
            } else {
                R.drawable.ic_smile
            },
            contentDescription = uiState.avatarUrl?.let { "${uiState.name} avatar" }
                ?: stringResource(R.string.default_avatar),
            Modifier.fillMaxSize().clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Preview
@Composable
fun QzdsAvatarPreview() {
    Row (
        modifier = Modifier.padding(QzdsPrimitiveSpacing.Xs),
        horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs)
    ) {
        QzdsAvatar(
            Modifier.size(QzdsPrimitiveIconSize.Huge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan",
                level = 100L,
                tier = UserProfileTier.MY_PROFILE,
                percentile = 0.5F, totalMoney = ""
            )
        )
        QzdsAvatar(
            Modifier.size(QzdsPrimitiveIconSize.Huge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan", level = 100L, tier = UserProfileTier.GOLD,
                percentile = 0.5F, totalMoney = ""
            )
        )
        QzdsAvatar(
            Modifier.size(QzdsPrimitiveIconSize.Huge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan", level = 100L, tier = UserProfileTier.SILVER,
                percentile = 0.5F, totalMoney = ""
            )
        )
    }
}

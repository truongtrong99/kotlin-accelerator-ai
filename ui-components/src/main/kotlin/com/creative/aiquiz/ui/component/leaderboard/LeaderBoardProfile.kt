package com.creative.aiquiz.ui.component.leaderboard

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.ui.component.avatar.QzdsAvatar
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import com.creative.aiquiz.theme.Green
import com.creative.aiquiz.theme.IconSizeMedium
import com.creative.aiquiz.theme.IconSizeXL
import com.creative.aiquiz.theme.IconSizeXXL
import com.creative.aiquiz.theme.Purple100
import com.creative.aiquiz.theme.RadiusLarge
import com.creative.aiquiz.theme.SpaceMedium
import com.creative.aiquiz.theme.SpaceSmall
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.SpaceXXS
import com.creative.aiquiz.theme.Transparent
import com.creative.aiquiz.theme.White
import com.creative.aiquiz.theme.Yellow400
import com.creative.aiquiz.theme.Yellow700
import com.creative.aiquiz.theme.typographySubtitle2
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@Composable
fun LeaderBoardProfile(modifier: Modifier, uiState: UserProfileUiState?, hazeState: HazeState? = null) {
    val tierName = uiState?.tier ?: UserProfileTier.NORMAL.displayName

    Box(
        modifier
            .border(
                SpaceXS, Brush.linearGradient(
                    colors = listOf(White.copy(alpha = 0.1F), Purple100.copy(alpha = 0.1F))
                ),
                shape = RoundedCornerShape(RadiusLarge)
            )
            .background(
                brush = Brush.linearGradient(
                    colors = when (tierName) {
                        UserProfileTier.GOLD.displayName -> listOf(
                            Color(0xFFEA0600), Yellow700.copy(alpha = 0.3f), Transparent
                        )

                        UserProfileTier.SILVER.displayName -> listOf(
                            Color(0xFF0036F9), Color(0xFF00E0FF).copy(alpha = 0.42F), Transparent
                        )

                        UserProfileTier.BRONZE.displayName -> listOf(
                            Color(0xFF745CFF), Color(0xFFD506FF).copy(alpha = 0.42F), Transparent
                        )

                        UserProfileTier.MY_PROFILE.displayName -> listOf(
                            Green,
                            Color(0xFF6CE360).copy(alpha = 0.5F),
                            Transparent
                        )

                        else -> listOf(Purple100.copy(alpha = 0.1F), Transparent)
                    }
                ), shape = RoundedCornerShape(RadiusLarge)
            )
            .background(brush = object : ShaderBrush() {
                override fun createShader(size: Size): Shader {
                    val biggerDimension = maxOf(size.height, size.width)
                    return RadialGradientShader(
                        colors = listOf(White.copy(alpha = 0.25F), Transparent),
                        center = size.center,
                        radius = biggerDimension / 2f,
                        colorStops = listOf(0f, 0.95f)
                    )
                }
            }, shape = RoundedCornerShape(RadiusLarge))
            .innerShadow(
                shape = RoundedCornerShape(RadiusLarge),
                shadow = Shadow(
                    radius = 42.dp,
                    color = White.copy(alpha = 0.42F),
                )
            )
            .clip(RoundedCornerShape(RadiusLarge))
            .let {
                if (hazeState == null) {
                    it
                } else {
                    it.hazeEffect(
                        state = hazeState, style = HazeStyle(
                            blurRadius = 5.dp,
                            tint = HazeTint(Color(0xFF6CE360).copy(alpha = 0.2f)),
                        )
                    )
                }
            }
    ) {
        Crossfade(
            targetState = uiState,
            animationSpec = tween(durationMillis = 300),
            label = "profile_crossfade"
        ) { state ->
            if (state == null) {
                QzdsSkeletonRow(Modifier.fillMaxWidth())
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .wrapContentWidth()
                        .padding(SpaceSmall),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    AsyncImage(
                        model = when (state.tier) {
                            UserProfileTier.GOLD.displayName -> R.drawable.ic_medal_gold
                            UserProfileTier.SILVER.displayName -> R.drawable.ic_medal_silver
                            UserProfileTier.BRONZE.displayName -> R.drawable.ic_medal_bron
                            UserProfileTier.NORMAL.displayName -> R.drawable.ic_medal_normal
                            UserProfileTier.MY_PROFILE.displayName -> R.drawable.ic_medal_normal
                            else -> R.drawable.ic_medal_normal
                        },
                        null,
                        modifier = Modifier.size(IconSizeXL),
                        contentScale = ContentScale.Fit
                    )
                    QzdsAvatar(
                        Modifier.size(IconSizeXXL), state
                    )
                    Spacer(Modifier.padding(SpaceXS))
                    Column(
                        Modifier.wrapContentSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            state.name, Modifier,
                            style = typographySubtitle2,
                            color = White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(SpaceXXS))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            AsyncImage(
                                model = R.drawable.ic_money,
                                null,
                                modifier = Modifier.size(IconSizeMedium)
                            )
                            Spacer(Modifier.width(SpaceXXS))
                            Text(
                                state.totalMoney, Modifier.wrapContentSize(),
                                style = typographySubtitle2.copy(
                                    shadow = androidx.compose.ui.graphics.Shadow(
                                        blurRadius = 2F, color = Yellow400
                                    )
                                ), color = Yellow400,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun LeaderBoardProfilePreview() {
    Column(
        Modifier.fillMaxWidth().wrapContentSize().padding(SpaceMedium),
        verticalArrangement = Arrangement.spacedBy(SpaceSmall)
    ) {
        // Skeleton preview
        LeaderBoardProfile(
            Modifier
                .fillMaxWidth()
                .height(72.dp),
            uiState = null
        )

        LeaderBoardProfile(
            Modifier
                .fillMaxWidth()
                .height(72.dp),
            UserProfileUiState(
                "Dan Tech",
                "12",
                avatarUrl = null, tier = UserProfileTier.GOLD.displayName, totalMoney = "9,000,000,000",
                percentile = 0.5F,
            )
        )

        LeaderBoardProfile(
            Modifier
                .fillMaxWidth()
                .height(72.dp),
            UserProfileUiState(
                "Sơn Tùng M-TP",
                "12",
                avatarUrl = null,
                tier = UserProfileTier.SILVER.displayName,
                totalMoney = "5,000,000,000",
                percentile = 0.5F,
            )
        )

        LeaderBoardProfile(
            Modifier
                .fillMaxWidth()
                .height(72.dp),
            UserProfileUiState(
                "J97",
                "12",
                avatarUrl = null,
                tier = UserProfileTier.BRONZE.displayName,
                totalMoney = "3,000,000,000", percentile = 0F
            )
        )

        LeaderBoardProfile(
            Modifier
                .fillMaxWidth()
                .height(72.dp),
            UserProfileUiState(
                "Youtuber 0xFF",
                "12",
                avatarUrl = null,
                tier = UserProfileTier.NORMAL.displayName,
                totalMoney = "3,000,000,000",
                percentile = 0F
            )
        )

        LeaderBoardProfile(
            Modifier
                .fillMaxWidth()
                .height(72.dp),
            UserProfileUiState(
                "MY PROFILE 0xFF",
                "12",
                avatarUrl = null, tier = UserProfileTier.MY_PROFILE.displayName, totalMoney = "3,000,000,000",
                percentile = 0F
            )
        )
    }
}

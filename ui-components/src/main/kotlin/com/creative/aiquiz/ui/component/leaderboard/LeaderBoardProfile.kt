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
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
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
                QzdsPrimitiveSpacing.Xs, Brush.linearGradient(
                    colors = listOf(QzdsPrimitiveColors.White.copy(alpha = 0.1F), QzdsPrimitiveColors.Purple100.copy(alpha = 0.1F))
                ),
                shape = QzdsPrimitiveShape.Lg
            )
            .background(
                brush = Brush.linearGradient(
                    colors = when (tierName) {
                        UserProfileTier.GOLD.displayName -> listOf(
                            QzdsPrimitiveColors.Scarlet, QzdsPrimitiveColors.Yellow700.copy(alpha = 0.3f), QzdsPrimitiveColors.Transparent
                        )

                        UserProfileTier.SILVER.displayName -> listOf(
                            QzdsPrimitiveColors.Blue, QzdsPrimitiveColors.Mint500.copy(alpha = 0.42F), QzdsPrimitiveColors.Transparent
                        )

                        UserProfileTier.BRONZE.displayName -> listOf(
                            QzdsPrimitiveColors.Purple, QzdsPrimitiveColors.Fuchsia.copy(alpha = 0.42F), QzdsPrimitiveColors.Transparent
                        )

                        UserProfileTier.MY_PROFILE.displayName -> listOf(
                            QzdsPrimitiveColors.Green,
                            QzdsPrimitiveColors.LimeGreen.copy(alpha = 0.5F),
                            QzdsPrimitiveColors.Transparent
                        )

                        else -> listOf(QzdsPrimitiveColors.Purple100.copy(alpha = 0.1F), QzdsPrimitiveColors.Transparent)
                    }
                ), shape = QzdsPrimitiveShape.Lg
            )
            .background(brush = object : ShaderBrush() {
                override fun createShader(size: Size): Shader {
                    val biggerDimension = maxOf(size.height, size.width)
                    return RadialGradientShader(
                        colors = listOf(QzdsPrimitiveColors.White.copy(alpha = 0.25F), QzdsPrimitiveColors.Transparent),
                        center = size.center,
                        radius = biggerDimension / 2f,
                        colorStops = listOf(0f, 0.95f)
                    )
                }
            }, shape = QzdsPrimitiveShape.Lg)
            .innerShadow(
                shape = QzdsPrimitiveShape.Lg,
                shadow = Shadow(
                    radius = 42.dp,
                    color = QzdsPrimitiveColors.White.copy(alpha = 0.42F),
                )
            )
            .clip(QzdsPrimitiveShape.Lg)
            .let {
                if (hazeState == null) {
                    it
                } else {
                    it.hazeEffect(
                        state = hazeState, style = HazeStyle(
                            blurRadius = 5.dp,
                            tint = HazeTint(QzdsPrimitiveColors.LimeGreen.copy(alpha = 0.2f)),
                        )
                    )
                }
            }
    ) {
        Crossfade(
            targetState = uiState,
            animationSpec = tween(durationMillis = QzdsPrimitiveMotion.Long),
            label = "profile_crossfade"
        ) { state ->
            if (state == null) {
                QzdsSkeletonRow(Modifier.fillMaxWidth())
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .wrapContentWidth()
                        .padding(QzdsPrimitiveSpacing.Sm),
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
                        modifier = Modifier.size(QzdsPrimitiveIconSize.Xl),
                        contentScale = ContentScale.Fit
                    )
                    QzdsAvatar(
                        Modifier.size(QzdsPrimitiveIconSize.Xxl), state
                    )
                    Spacer(Modifier.padding(QzdsPrimitiveSpacing.Xs))
                    Column(
                        Modifier.wrapContentSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            state.name, Modifier,
                            style = QzdsTheme.typography.subtitle2,
                            color = QzdsPrimitiveColors.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(QzdsPrimitiveSpacing.Xxs))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            AsyncImage(
                                model = R.drawable.ic_money,
                                null,
                                modifier = Modifier.size(QzdsPrimitiveIconSize.Md)
                            )
                            Spacer(Modifier.width(QzdsPrimitiveSpacing.Xxs))
                            Text(
                                state.totalMoney, Modifier.wrapContentSize(),
                                style = QzdsTheme.typography.subtitle2.copy(
                                    shadow = androidx.compose.ui.graphics.Shadow(
                                        blurRadius = 2F, color = QzdsPrimitiveColors.Yellow400
                                    )
                                ), color = QzdsPrimitiveColors.Yellow400,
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
        Modifier.fillMaxWidth().wrapContentSize().padding(QzdsPrimitiveSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
    ) {
        LeaderBoardProfile(
            Modifier.fillMaxWidth().height(QzdsPrimitiveSpacing.HugePlus),
            uiState = null
        )
        LeaderBoardProfile(
            Modifier.fillMaxWidth().height(QzdsPrimitiveSpacing.HugePlus),
            UserProfileUiState(
                "Dan Tech", "12",
                avatarUrl = null, tier = UserProfileTier.GOLD.displayName, totalMoney = "9,000,000,000",
                percentile = 0.5F,
            )
        )
        LeaderBoardProfile(
            Modifier.fillMaxWidth().height(QzdsPrimitiveSpacing.HugePlus),
            UserProfileUiState(
                "Sơn Tùng M-TP", "12",
                avatarUrl = null, tier = UserProfileTier.SILVER.displayName, totalMoney = "5,000,000,000",
                percentile = 0.5F,
            )
        )
        LeaderBoardProfile(
            Modifier.fillMaxWidth().height(QzdsPrimitiveSpacing.HugePlus),
            UserProfileUiState(
                "J97", "12",
                avatarUrl = null, tier = UserProfileTier.BRONZE.displayName, totalMoney = "3,000,000,000",
                percentile = 0F
            )
        )
        LeaderBoardProfile(
            Modifier.fillMaxWidth().height(QzdsPrimitiveSpacing.HugePlus),
            UserProfileUiState(
                "Youtuber 0xFF", "12",
                avatarUrl = null, tier = UserProfileTier.NORMAL.displayName, totalMoney = "3,000,000,000",
                percentile = 0F
            )
        )
        LeaderBoardProfile(
            Modifier.fillMaxWidth().height(QzdsPrimitiveSpacing.HugePlus),
            UserProfileUiState(
                "MY PROFILE 0xFF", "12",
                avatarUrl = null, tier = UserProfileTier.MY_PROFILE.displayName, totalMoney = "3,000,000,000",
                percentile = 0F
            )
        )
    }
}

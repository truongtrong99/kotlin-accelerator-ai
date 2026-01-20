package com.creative.aiquiz.ui.launcher.popup.game_ended

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.launcher.game.dialog.content.GameEndedContent
import com.creative.aiquiz.ui.launcher.popup.DialogScaffold
import com.creative.aiquiz.ui.theme.Black
import com.creative.aiquiz.ui.theme.Black600
import com.creative.aiquiz.ui.theme.Green500
import com.creative.aiquiz.ui.theme.IconSizeLarge
import com.creative.aiquiz.ui.theme.IconSizeSmallPlus
import com.creative.aiquiz.ui.theme.IconSizeXXL
import com.creative.aiquiz.ui.theme.Purple50
import com.creative.aiquiz.ui.theme.Purple500
import com.creative.aiquiz.ui.theme.Purple600
import com.creative.aiquiz.ui.theme.RadiusFull
import com.creative.aiquiz.ui.theme.RadiusLarge
import com.creative.aiquiz.ui.theme.Red100
import com.creative.aiquiz.ui.theme.Red500
import com.creative.aiquiz.ui.theme.SpaceLarge
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXL
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.Transparent
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.Yellow300
import com.creative.aiquiz.ui.theme.Yellow600
import com.creative.aiquiz.ui.theme.typographyH3
import com.creative.aiquiz.ui.theme.typographySubtitle2
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
internal fun GameEndedDialog(
    content: GameEndedContent?,
    hazeState: HazeState,
    onPlayAgain: () -> Unit,
    onBackToMenu: () -> Unit
) {
    DialogScaffold(content = content, hazeState = hazeState) { safeContent ->
        GameEndedPopupContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(SpaceMedium),
            content = safeContent,
            onPlayAgain = onPlayAgain,
            onBackToMenu = onBackToMenu
        )
    }
}

@Composable
internal fun GameEndedPopupContent(
    modifier: Modifier,
    content: GameEndedContent,
    onPlayAgain: () -> Unit = {},
    onBackToMenu: () -> Unit = {}
) {
    Box(modifier.padding(SpaceSmall)) {
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(colors = listOf(Purple600, Purple50)),
                    shape = RoundedCornerShape(RadiusLarge)
                )
                .border(
                    SpaceXXXS, brush = Brush.verticalGradient(colors = listOf(White.copy(alpha = 0.3F), White.copy(alpha = 0.1F))),
                    RoundedCornerShape(RadiusLarge)
                )
                .padding(SpaceMedium)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(color = White, shape = RoundedCornerShape(RadiusLarge))
                    .border(SpaceXXXS, White.copy(alpha = 0.2F), RoundedCornerShape(RadiusLarge))
            ) {
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(SpaceXXL)
                        .background(
                            Red500,
                            shape = RoundedCornerShape(RadiusLarge, RadiusLarge, 0.dp, 0.dp)
                        )
                        .innerShadow(
                            shape = RoundedCornerShape(RadiusLarge, RadiusLarge, 0.dp, 0.dp),
                            shadow = Shadow(
                                radius = 8.dp,
                                color = White.copy(alpha = 0.64F),
                            )
                        )
                        .background(
                            brush = object : ShaderBrush() {
                                override fun createShader(size: Size): Shader {
                                    val biggerDimension = maxOf(size.height, size.width)
                                    return RadialGradientShader(
                                        colors = listOf(
                                            Red100.copy(alpha = 0.42F),
                                            Transparent
                                        ),
                                        center = size.center,
                                        radius = biggerDimension / 2.5f,
                                        colorStops = listOf(0f, 0.95f)
                                    )
                                }
                            },
                        ), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        content.title.uppercase(),
                        Modifier,
                        color = White,
                        style = typographySubtitle2.copy(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = White,
                                blurRadius = 4f
                            )
                        )
                    )
                    Spacer(Modifier.size(SpaceXS))
                    AsyncImage(
                        model = R.drawable.ic_lose,
                        null,
                        Modifier.size(IconSizeSmallPlus)
                    )
                }

                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(top = SpaceLarge)
                        .padding(vertical = SpaceMedium)
                        .padding(horizontal = SpaceMedium)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = SpaceSmall),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .weight(0.3F)
                                .height(1.dp)
                                .background(color = Black.copy(alpha = 0.2F), shape = RoundedCornerShape(RadiusFull))
                        )
                        Text(
                            content.subtitle,
                            Modifier
                                .wrapContentWidth()
                                .padding(horizontal = SpaceXS),
                            color = Black600,
                            style = typographySubtitle2,
                            textAlign = TextAlign.Center,
                        )
                        Box(
                            Modifier
                                .weight(0.3F)
                                .height(1.dp)
                                .background(color = Black.copy(alpha = 0.35F), shape = RoundedCornerShape(RadiusFull))
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = SpaceXS).padding(bottom = SpaceSmall),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_money,
                            null,
                            modifier = Modifier.size(IconSizeLarge)
                        )
                        Spacer(Modifier.size(SpaceXS))
                        Text(
                            content.earnedAmount,
                            style = typographyH3.copy(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    blurRadius = 6F, color = Yellow300
                                )
                            ), color = Yellow600,
                            modifier = Modifier.wrapContentWidth().wrapContentHeight(),
                            textAlign = TextAlign.Center
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SpaceSmall)
                    ) {
                        QzdsGameButton(
                            Modifier
                                .weight(1f)
                                .height(IconSizeXXL),
                            QzdsGameButtonUiState(
                                text = content.backToMenuButtonText.uppercase(),
                                iconUrl = null,
                                iconRes = null,
                                color = Purple500.copy(alpha = 0.7f),
                                textGlow = false
                            )
                        ) {
                            onBackToMenu.invoke()
                        }
                        QzdsGameButton(
                            Modifier
                                .weight(1f)
                                .height(IconSizeXXL),
                            QzdsGameButtonUiState(
                                text = content.playAgainButtonText.uppercase(),
                                iconUrl = null,
                                iconRes = null,
                                color = Green500,
                                textGlow = true
                            )
                        ) {
                            onPlayAgain.invoke()
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun GameEndedDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(Modifier.fillMaxSize().hazeSource(haze))
        GameEndedDialog(
            content = GameEndedContent.sample,
            hazeState = haze,
            onPlayAgain = {},
            onBackToMenu = {}
        )
    }
}
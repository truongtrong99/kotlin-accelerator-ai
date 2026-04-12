package com.creative.aiquiz.feature.game.popup.game_ended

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.game.R as GameR
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.feature.game.dialog.content.GameEndedContent
import com.creative.aiquiz.ui.launcher.popup.DialogScaffold
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
internal fun GameEndedDialog(
    content: GameEndedContent?,
    hazeState: HazeState,
    onPlayAgain: () -> Unit,
    onBackToMenu: () -> Unit,
    onShareResult: (String) -> Unit = {},
    onUpgradeClick: () -> Unit = {}
) {
    DialogScaffold(content = content, hazeState = hazeState) { safeContent ->
        GameEndedPopupContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(QzdsPrimitiveSpacing.Md),
            content = safeContent,
            onPlayAgain = onPlayAgain,
            onBackToMenu = onBackToMenu,
            onShareResult = onShareResult,
            onUpgradeClick = onUpgradeClick
        )
    }
}

@Composable
internal fun GameEndedPopupContent(
    modifier: Modifier,
    content: GameEndedContent,
    onPlayAgain: () -> Unit = {},
    onBackToMenu: () -> Unit = {},
    onShareResult: (String) -> Unit = {},
    onUpgradeClick: () -> Unit = {}
) {
    val headerGlowBrush = remember {
        object : ShaderBrush() {
            override fun createShader(size: Size): Shader {
                val biggerDimension = maxOf(size.height, size.width)
                return RadialGradientShader(
                    colors = listOf(
                        QzdsPrimitiveColors.Red100.copy(alpha = 0.42F),
                        QzdsPrimitiveColors.Transparent
                    ),
                    center = size.center,
                    radius = biggerDimension / 2.5f,
                    colorStops = listOf(0f, 0.95f)
                )
            }
        }
    }

    Box(modifier.padding(QzdsPrimitiveSpacing.Sm)) {
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(colors = listOf(QzdsPrimitiveColors.Purple600, QzdsPrimitiveColors.Purple50)),
                    shape = QzdsPrimitiveShape.Lg
                )
                .border(
                    QzdsPrimitiveSpacing.Xxxs, brush = Brush.verticalGradient(colors = listOf(QzdsPrimitiveColors.White.copy(alpha = 0.3F), QzdsPrimitiveColors.White.copy(alpha = 0.1F))),
                    QzdsPrimitiveShape.Lg
                )
                .padding(QzdsPrimitiveSpacing.Md)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(color = QzdsPrimitiveColors.White, shape = QzdsPrimitiveShape.Lg)
                    .border(QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.2F), QzdsPrimitiveShape.Lg)
            ) {
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(QzdsPrimitiveSpacing.Xxl)
                        .background(
                            QzdsPrimitiveColors.Red500,
                            shape = QzdsTheme.bottomSheet.containerShape
                        )
                        .innerShadow(
                            shape = QzdsTheme.bottomSheet.containerShape,
                            shadow = Shadow(
                                radius = QzdsPrimitiveSpacing.Sm2,
                                color = QzdsPrimitiveColors.White.copy(alpha = 0.64F),
                            )
                        )
                        .background(brush = headerGlowBrush),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        content.title.uppercase(),
                        Modifier,
                        color = QzdsPrimitiveColors.White,
                        style = QzdsTheme.typography.subtitle2.copy(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = QzdsPrimitiveColors.White,
                                blurRadius = 4f
                            )
                        )
                    )
                    Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
                    AsyncImage(
                        model = R.drawable.ic_lose,
                        "Game over icon",
                        Modifier.size(QzdsPrimitiveIconSize.SmPlus)
                    )
                }

                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(top = QzdsPrimitiveSpacing.Lg)
                        .padding(vertical = QzdsPrimitiveSpacing.Md)
                        .padding(horizontal = QzdsPrimitiveSpacing.Md)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = QzdsPrimitiveSpacing.Sm),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .weight(0.3F)
                                .height(1.dp)
                                .background(color = QzdsPrimitiveColors.Black.copy(alpha = 0.2F), shape = QzdsPrimitiveShape.Full)
                        )
                        Text(
                            content.subtitle,
                            Modifier
                                .wrapContentWidth()
                                .padding(horizontal = QzdsPrimitiveSpacing.Xs),
                            color = QzdsPrimitiveColors.Black600,
                            style = QzdsTheme.typography.subtitle2,
                            textAlign = TextAlign.Center,
                        )
                        Box(
                            Modifier
                                .weight(0.3F)
                                .height(1.dp)
                                .background(color = QzdsPrimitiveColors.Black.copy(alpha = 0.35F), shape = QzdsPrimitiveShape.Full)
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = QzdsPrimitiveSpacing.Xs).padding(bottom = QzdsPrimitiveSpacing.Sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_money,
                            "Money icon",
                            modifier = Modifier.size(QzdsPrimitiveIconSize.Lg)
                        )
                        Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
                        Text(
                            content.earnedAmount,
                            style = QzdsTheme.typography.h3.copy(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    blurRadius = 6F, color = QzdsPrimitiveColors.Yellow300
                                )
                            ), color = QzdsPrimitiveColors.Yellow600,
                            modifier = Modifier.wrapContentWidth().wrapContentHeight(),
                            textAlign = TextAlign.Center
                        )
                    }
                    val shareText = stringResource(GameR.string.share_game_over, content.earnedAmount)
                    QzdsGameButton(
                        Modifier
                            .fillMaxWidth()
                            .height(QzdsPrimitiveIconSize.Xxl),
                        QzdsGameButtonUiState(
                            text = stringResource(R.string.share_result).uppercase(),
                            iconUrl = null,
                            iconRes = null,
                            color = QzdsPrimitiveColors.Blue500,
                            textGlow = false
                        )
                    ) {
                        onShareResult(shareText)
                    }
                    Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm2))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
                    ) {
                        QzdsGameButton(
                            Modifier
                                .weight(1f)
                                .height(QzdsPrimitiveIconSize.Xxl),
                            QzdsGameButtonUiState(
                                text = content.backToMenuButtonText.uppercase(),
                                iconUrl = null,
                                iconRes = null,
                                color = QzdsPrimitiveColors.Purple500.copy(alpha = 0.7f),
                                textGlow = false
                            )
                        ) {
                            onBackToMenu.invoke()
                        }
                        QzdsGameButton(
                            Modifier
                                .weight(1f)
                                .height(QzdsPrimitiveIconSize.Xxl),
                            QzdsGameButtonUiState(
                                text = content.playAgainButtonText.uppercase(),
                                iconUrl = null,
                                iconRes = null,
                                color = QzdsPrimitiveColors.Green500,
                                textGlow = true
                            )
                        ) {
                            onPlayAgain.invoke()
                        }
                    }
                    if (content.showUpsell) {
                        Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm2))
                        QzdsGameButton(
                            Modifier
                                .fillMaxWidth()
                                .height(QzdsPrimitiveIconSize.Xxl),
                            QzdsGameButtonUiState(
                                text = stringResource(GameR.string.unlock_premium).uppercase(),
                                iconRes = R.drawable.ic_sparkle,
                                color = QzdsPrimitiveColors.Yellow600,
                                textGlow = true
                            ),
                            onClick = onUpgradeClick
                        )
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

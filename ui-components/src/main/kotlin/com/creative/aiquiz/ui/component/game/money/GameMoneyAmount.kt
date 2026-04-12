package com.creative.aiquiz.ui.component.game.money

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.core.R
import com.creative.aiquiz.ui.component.effect.QzdsGlitchConfig
import com.creative.aiquiz.ui.component.effect.qzdsGlitchEffect
import com.creative.aiquiz.ui.component.text.QzDsAnimatedText
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

@Composable
fun GameMoneyAmount(
    modifier: Modifier,
    uiState: GameMoneyAmountUiState,
    onClick: () -> Unit = {}
) {
    var glitchTrigger by remember { mutableIntStateOf(0) }
    LaunchedEffect(uiState.amount) {
        glitchTrigger++
    }

    val radialGlowBrush = remember {
        object : ShaderBrush() {
            override fun createShader(size: Size): Shader {
                val biggerDimension = maxOf(size.height, size.width)
                return RadialGradientShader(
                    colors = listOf(QzdsPrimitiveColors.White.copy(alpha = 0.42F), QzdsPrimitiveColors.Transparent),
                    center = size.center,
                    radius = biggerDimension / 2.5f,
                    colorStops = listOf(0f, 0.95f)
                )
            }
        }
    }

    Box(modifier
        .clickable { onClick() }
        .padding(bottom = QzdsPrimitiveSpacing.Lg)
        .padding(QzdsPrimitiveSpacing.Md).wrapContentSize()) {
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = QzdsPrimitiveIconSize.Xl * 0.8F)
                .dropShadow(
                    shape = QzdsPrimitiveShape.Full,
                    shadow = Shadow(
                        radius = QzdsPrimitiveSpacing.Xs,
                        color = QzdsPrimitiveColors.White.copy(alpha = 0.5F),
                    )
                )
                .background(
                    color = QzdsPrimitiveColors.Yellow500,
                    shape = QzdsPrimitiveShape.Full
                ).wrapContentSize()
                .background(
                    brush = radialGlowBrush, shape = QzdsPrimitiveShape.Full
                ).innerShadow(
                    shape = QzdsPrimitiveShape.Full,
                    shadow = Shadow(
                        radius = QzdsPrimitiveSpacing.Md,
                        spread = QzdsPrimitiveSpacing.Xs,
                        color = QzdsPrimitiveColors.White.copy(alpha = 0.68F),
                    )
                )
                .qzdsGlitchEffect(
                    trigger = glitchTrigger,
                    config = QzdsGlitchConfig(
                        slices = 20,
                        durationMillis = 500,
                        maxTranslation = 12f,
                        maxScale = 0.25f
                    )
                )
                .padding(horizontal = QzdsPrimitiveSpacing.Lg, vertical = QzdsPrimitiveSpacing.Xs * 2)
        ) {
            QzDsAnimatedText(
                text = uiState.amount,
                rollDurationMillis = 40L,
                maxRollsPerChar = 10,
                allowedChars = "$0123456789,.₫"
            ) { char ->
                Text(
                    text = char.toString(),
                    modifier = Modifier.wrapContentHeight(),
                    style = QzdsTheme.typography.h3.copy(
                        brush = Brush.verticalGradient(
                            colors = listOf(QzdsPrimitiveColors.Yellow900, QzdsPrimitiveColors.Yellow800)
                        ),
                        fontWeight = FontWeight.Black
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        AsyncImage(
            model = uiState.iconRes, contentDescription = stringResource(R.string.prize_amount),
            modifier = Modifier.align(Alignment.TopCenter).size(QzdsPrimitiveIconSize.Xl)
        )

        AnimatedVisibility(
            visible = uiState.guaranteedAmount != null,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 }
        ) {
            uiState.guaranteedAmount?.let { guaranteed ->
                Text(
                    stringResource(R.string.guaranteed_format, guaranteed),
                    modifier = Modifier
                        .clip(QzdsPrimitiveShape.Full)
                        .background(QzdsPrimitiveColors.Green700.copy(alpha = 0.85f), QzdsPrimitiveShape.Full)
                        .padding(horizontal = QzdsPrimitiveSpacing.Sm, vertical = QzdsPrimitiveSpacing.Xxs),
                    style = QzdsTheme.typography.caption1,
                    color = QzdsPrimitiveColors.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview
@Composable
fun GameMoneyAmountPreview() {
    GameMoneyAmount(
        modifier = Modifier.wrapContentSize(),
        uiState = GameMoneyAmountUiState(
            amount = "$ 1.000"
        ),
        onClick = {}
    )
}

@Preview(name = "With Guaranteed")
@Composable
fun GameMoneyAmountGuaranteedPreview() {
    GameMoneyAmount(
        modifier = Modifier.wrapContentSize(),
        uiState = GameMoneyAmountUiState(
            amount = "$ 32.000",
            guaranteedAmount = "$ 1.000"
        ),
        onClick = {}
    )
}

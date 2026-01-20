package com.creative.aiquiz.ui.component.game.money

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.component.effect.QzdsGlitchConfig
import com.creative.aiquiz.ui.component.effect.qzdsGlitchEffect
import com.creative.aiquiz.ui.component.text.QzDsAnimatedText
import com.creative.aiquiz.ui.theme.IconSizeXL
import com.creative.aiquiz.ui.theme.RadiusFull
import com.creative.aiquiz.ui.theme.SpaceLarge
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.Transparent
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.Yellow500
import com.creative.aiquiz.ui.theme.Yellow800
import com.creative.aiquiz.ui.theme.Yellow900
import com.creative.aiquiz.ui.theme.typographyH3

/**
 * Created by dan on 5/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
fun GameMoneyAmount(
    modifier: Modifier,
    uiState: GameMoneyAmountUiState,
    onClick: () -> Unit = {}
) {
    // Trigger glitch effect when amount changes
    var glitchTrigger by remember { mutableIntStateOf(0) }
    LaunchedEffect(uiState.amount) {
        glitchTrigger++
    }

    Box(modifier
        .clickable { onClick() }
        .padding(bottom = SpaceLarge)
        .padding(SpaceMedium).wrapContentSize()) {
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset(
                    y = IconSizeXL * 0.8F
                )
                .dropShadow(
                    shape = RoundedCornerShape(RadiusFull),
                    shadow = Shadow(
                        radius = SpaceXS,
                        color = White.copy(alpha = 0.5F),
                    )
                )
                .background(
                    color = Yellow500,
                    shape = RoundedCornerShape(RadiusFull)
                ).wrapContentSize()
                .background(
                    brush = object : ShaderBrush() {
                        override fun createShader(size: Size): Shader {
                            val biggerDimension = maxOf(size.height, size.width)
                            return RadialGradientShader(
                                colors = listOf(White.copy(alpha = 0.42F), Transparent),
                                center = size.center,
                                radius = biggerDimension / 2.5f,
                                colorStops = listOf(0f, 0.95f)
                            )
                        }
                    }, shape = RoundedCornerShape(RadiusFull)
                ).innerShadow(
                    shape = RoundedCornerShape(RadiusFull),
                    shadow = Shadow(
                        radius = 16.dp,
                        spread = 4.dp,
                        color = White.copy(alpha = 0.68F),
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
                .padding(horizontal = SpaceLarge, vertical = SpaceXS * 2)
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
                    style = typographyH3.copy(
                        brush = Brush.verticalGradient(
                            colors = listOf(Yellow900, Yellow800)
                        ),
                        fontWeight = FontWeight.Black
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        AsyncImage(
            model = uiState.iconRes, null,
            modifier = Modifier.align(Alignment.TopCenter).size(IconSizeXL)
        )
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
        onClick = { /* Preview click */ }
    )
}
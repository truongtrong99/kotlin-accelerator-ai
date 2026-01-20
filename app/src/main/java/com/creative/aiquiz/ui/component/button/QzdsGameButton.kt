package com.creative.aiquiz.ui.component.button

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.theme.Black
import com.creative.aiquiz.ui.theme.IconSizeMedium
import com.creative.aiquiz.ui.theme.Purple100
import com.creative.aiquiz.ui.theme.Purple700
import com.creative.aiquiz.ui.theme.RadiusFull
import com.creative.aiquiz.ui.theme.SpaceXXS
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.Transparent
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.typographySubtitle2

/**
 * Created by dan on 27/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

data class QzdsGameButtonUiState(
    val text: String,
    val iconUrl: String? = null,
    val iconRes: Int? = null,
    val color: Color,
    val textGlow: Boolean = false,
    val isEnable: Boolean = true,
)

@Composable
fun QzdsGameButton(
    modifier: Modifier,
    uiState: QzdsGameButtonUiState,
    onClick: () -> Unit = {}
) {
    Box(
        modifier
            .dropShadow(
                shape = RoundedCornerShape(RadiusFull),
                shadow = Shadow(
                    radius = RadiusFull,
                    spread = SpaceXXS,
                    color = uiState.color.copy(alpha = 0.42F),
                )
            )
            .background(uiState.color, RoundedCornerShape(RadiusFull))
            .innerShadow(
                shape = RoundedCornerShape(RadiusFull),
                shadow = Shadow(
                    radius = 12.dp,
                    color = Purple100.copy(alpha = 0.64F),
                )
            )
            .border(
                SpaceXXXS, White.copy(alpha = 0.24F), RoundedCornerShape(RadiusFull)
            )
            .clip(RoundedCornerShape(RadiusFull))
            .clickable(uiState.isEnable) {
                onClick()
            }
    ) {
        Box(
            Modifier.fillMaxWidth().wrapContentHeight()
                .background(
                    brush = object : ShaderBrush() {
                        override fun createShader(size: Size): Shader {
                            val biggerDimension = maxOf(size.height, size.width)
                            return RadialGradientShader(
                                colors = listOf(White.copy(alpha = 0.32F), Transparent),
                                center = size.center,
                                radius = biggerDimension / 2.5f,
                                colorStops = listOf(0f, 0.95f)
                            )
                        }
                    },
                )
        ) {
            Row(
                modifier = Modifier.align(Alignment.Center).fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (uiState.text.isNotEmpty()) {
                    Text(uiState.text, style = typographySubtitle2.copy(
                        shadow = if (uiState.textGlow) {
                            androidx.compose.ui.graphics.Shadow(
                                blurRadius = 8F, color = White
                            )
                        } else null
                    ), color = White)
                }
                if (uiState.iconUrl?.isNotEmpty() == true) {
                    AsyncImage(uiState.iconUrl, null, Modifier.size(IconSizeMedium))
                } else if (uiState.iconRes != null) {
                    AsyncImage(uiState.iconRes, null, Modifier.size(IconSizeMedium))
                }
            }
        }
    }
}

@Preview
@Composable
fun QzdsGameButtonPreview() {
    Box(Modifier.background(Black).fillMaxSize())
    {
        QzdsGameButton(
            Modifier.align(Alignment.Center)
                .width(300.dp).height(45.dp),
            QzdsGameButtonUiState(
                text = "CHƠI NGAY",
                iconUrl = null,
                iconRes = null,
                color = Purple700,
                isEnable = true,
                textGlow = true
            )
        )
    }
}
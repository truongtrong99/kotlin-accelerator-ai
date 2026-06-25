package com.creative.kta.ui.component.button

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveIconSize
import com.creative.kta.theme.QzdsPrimitiveShape
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.theme.QzdsTheme
import com.creative.kta.ui.component.effect.QzdsRippleConfig
import com.creative.kta.ui.component.effect.qzdsBounceClick
import com.creative.kta.ui.component.effect.qzdsRipple

@Immutable @Stable data class QzdsGameButtonUiState(
    val text: String,
    val iconUrl: String? = null,
    val iconRes: Int? = null,
    val color: Color,
    val textGlow: Boolean = false,
    val isEnable: Boolean = true,
    val animateIcon: Boolean = false,
)

private val qzdsGameButtonRippleConfig =
    QzdsRippleConfig(color = QzdsPrimitiveColors.White.copy(alpha = 0.4f), waveCount = 2, strokeWidth = 2f)

private fun qzdsGameButtonGlowBrush(): ShaderBrush = object : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val biggerDimension = maxOf(size.height, size.width)
        return RadialGradientShader(
            colors = listOf(QzdsPrimitiveColors.White.copy(alpha = 0.32F), QzdsPrimitiveColors.Transparent),
            center = size.center,
            radius = biggerDimension / 2.5f,
            colorStops = listOf(0f, 0.95f)
        )
    }
}

@Composable
fun QzdsGameButton(
    modifier: Modifier,
    uiState: QzdsGameButtonUiState,
    onClick: () -> Unit = {},
) = QzdsGameButton(modifier = modifier, uiState = uiState, useEmphasisEffects = true, onClick = onClick)

@Composable
fun QzdsGameButton(
    modifier: Modifier,
    uiState: QzdsGameButtonUiState,
    useEmphasisEffects: Boolean,
    onClick: () -> Unit = {},
) {
    var rippleTrigger by remember { mutableIntStateOf(0) }
    val glowBrush = if (useEmphasisEffects) remember { qzdsGameButtonGlowBrush() } else null

    Row(
        modifier = modifier
            .then(
                if (useEmphasisEffects) {
                    Modifier.dropShadow(
                        shape = QzdsPrimitiveShape.Full,
                        shadow = Shadow(
                            radius = 999.dp,
                            spread = QzdsPrimitiveSpacing.Xxs,
                            color = uiState.color.copy(alpha = 0.42F),
                        )
                    )
                } else {
                    Modifier
                }
            )
            .background(uiState.color, QzdsPrimitiveShape.Full)
            .then(
                if (useEmphasisEffects) {
                    Modifier.innerShadow(
                        shape = QzdsPrimitiveShape.Full,
                        shadow = Shadow(
                            radius = QzdsPrimitiveSpacing.Md2,
                            color = QzdsPrimitiveColors.Purple100.copy(alpha = 0.64F),
                        )
                    )
                } else {
                    Modifier
                }
            )
            .border(
                QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.24F), QzdsPrimitiveShape.Full
            )
            .clip(QzdsPrimitiveShape.Full)
            .then(
                if (useEmphasisEffects) {
                    Modifier.qzdsRipple(
                        trigger = rippleTrigger,
                        config = qzdsGameButtonRippleConfig
                    )
                } else {
                    Modifier
                }
            )
            .qzdsBounceClick(enabled = uiState.isEnable) {
                if (useEmphasisEffects) {
                    rippleTrigger++
                }
                onClick()
            }
            .then(
                if (glowBrush != null) {
                    Modifier.background(
                        brush = glowBrush,
                    )
                } else {
                    Modifier
                }
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (uiState.text.isNotEmpty()) {
            val shadow = if (uiState.textGlow) {
                androidx.compose.ui.graphics.Shadow(blurRadius = 8F, color = QzdsPrimitiveColors.White)
            } else {
                null
            }
            Text(uiState.text, style = QzdsTheme.typography.subtitle2.copy(shadow = shadow), color = QzdsPrimitiveColors.White)
        }
        val iconModifier = if (uiState.animateIcon) {
            val infiniteTransition = rememberInfiniteTransition(label = "iconSpin")
            val rotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
                label = "iconRotation",
            )
            Modifier.size(QzdsPrimitiveIconSize.Md).graphicsLayer { rotationZ = rotation }
        } else {
            Modifier.size(QzdsPrimitiveIconSize.Md)
        }
        if (uiState.iconUrl?.isNotEmpty() == true) {
            AsyncImage(uiState.iconUrl, null, iconModifier)
        } else if (uiState.iconRes != null) {
            AsyncImage(uiState.iconRes, null, iconModifier)
        }
    }
}

@Preview
@Composable
fun QzdsGameButtonPreview() {
    Box(Modifier.background(QzdsPrimitiveColors.Black).fillMaxSize()) {
        QzdsGameButton(
            Modifier.align(Alignment.Center)
                .width(300.dp).height(45.dp),
            QzdsGameButtonUiState(
                text = "CHƠI NGAY",
                iconUrl = null,
                iconRes = null,
                color = QzdsPrimitiveColors.Purple700,
                isEnable = true,
                textGlow = true
            )
        )
    }
}

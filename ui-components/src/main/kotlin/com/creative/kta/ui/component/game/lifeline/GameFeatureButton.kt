package com.creative.kta.ui.component.game.lifeline

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.kta.ui.components.R
import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveIconSize
import com.creative.kta.theme.QzdsPrimitiveMotion
import com.creative.kta.ui.component.effect.QzdsRippleConfig
import com.creative.kta.ui.component.effect.qzdsRipple
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameFeatureButton(
    modifier: Modifier = Modifier,
    uiState: GameFeatureButtonUiState,
    onClick: () -> Unit = {}
) {
    val animatedAlpha by animateFloatAsState(
        targetValue = if (uiState.isEnable) 1f else 0.38f,
        animationSpec = tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseStandard),
        label = "featureButtonAlpha"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (uiState.isEnable) 1f else 0.94f,
        animationSpec = tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseDecelerate),
        label = "featureButtonScale"
    )
    val gradientRotation = if (uiState.isEnable && uiState.gradientColors != null) {
        val infiniteTransition = rememberInfiniteTransition(label = "gradient_rotation")
        val rotation by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rotation"
        )
        rotation
    } else 0f

    var rippleTrigger by remember { mutableIntStateOf(0) }

    Box(
        modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                alpha = animatedAlpha
                scaleX = animatedScale
                scaleY = animatedScale
            }
            .clip(CircleShape)
            .let {
                when {
                    uiState.gradientColors != null -> {
                        it.drawBehind {
                            val angleInRadians = Math.toRadians(gradientRotation.toDouble())
                            val startOffset = Offset(
                                x = size.width / 2 + (size.width / 2 * cos(angleInRadians)).toFloat(),
                                y = size.height / 2 + (size.height / 2 * sin(angleInRadians)).toFloat()
                            )
                            val endOffset = Offset(
                                x = size.width / 2 - (size.width / 2 * cos(angleInRadians)).toFloat(),
                                y = size.height / 2 - (size.height / 2 * sin(angleInRadians)).toFloat()
                            )
                            val brush = Brush.linearGradient(colors = uiState.gradientColors, start = startOffset, end = endOffset)
                            drawCircle(brush = brush)
                        }
                    }
                    else -> it
                }
            }
            .qzdsRipple(
                trigger = rippleTrigger,
                config = QzdsRippleConfig(
                    color = QzdsPrimitiveColors.White.copy(alpha = 0.5f),
                    waveCount = 2,
                    strokeWidth = 2f,
                )
            )
            .clickable(enabled = uiState.isEnable) {
                rippleTrigger++
                onClick()
            }
    ) {
        when {
            uiState.iconUrl != null -> {
                AsyncImage(
                    model = uiState.iconUrl,
                    contentDescription = uiState.contentDescription,
                    modifier = Modifier.size(QzdsPrimitiveIconSize.Md).align(Alignment.Center)
                )
            }

            uiState.iconRes != null -> {
                AsyncImage(
                    model = uiState.iconRes,
                    contentDescription = uiState.contentDescription,
                    modifier = Modifier.size(QzdsPrimitiveIconSize.Md).align(Alignment.Center)
                )
            }
        }
    }
}

@Preview
@Composable
fun GameFeatureButtonPreview() {
    GameFeatureButton(
        modifier = Modifier.size(QzdsPrimitiveIconSize.Xxl),
        uiState = GameFeatureButtonUiState(
            iconRes = R.drawable.ic_bell_notification,
            gradientColors = persistentListOf(QzdsPrimitiveColors.Mint500, QzdsPrimitiveColors.Blue400),
            isEnable = true
        )
    )
}

@Preview
@Composable
fun GameFeatureButtonDisabledPreview() {
    GameFeatureButton(
        modifier = Modifier.size(QzdsPrimitiveIconSize.Xxl),
        uiState = GameFeatureButtonUiState(
            iconRes = R.drawable.ic_bell_notification,
            gradientColors = persistentListOf(QzdsPrimitiveColors.Mint500, QzdsPrimitiveColors.Blue400),
            isEnable = false
        )
    )
}

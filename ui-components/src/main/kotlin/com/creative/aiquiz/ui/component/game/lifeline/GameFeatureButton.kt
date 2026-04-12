package com.creative.aiquiz.ui.component.game.lifeline

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.ui.component.effect.QzdsRippleConfig
import com.creative.aiquiz.ui.component.effect.qzdsRipple
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameFeatureButton(
    modifier: Modifier = Modifier,
    uiState: GameFeatureButtonUiState,
    onClick: () -> Unit = {}
) {
    // Animate the gradient rotation when enabled and gradient colors are provided
    val infiniteTransition = rememberInfiniteTransition(label = "gradient_rotation")
    val gradientRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    var rippleTrigger by remember { mutableIntStateOf(0) }

    Box(
        modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .alpha(if (uiState.isEnable) 1f else 0.38f)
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

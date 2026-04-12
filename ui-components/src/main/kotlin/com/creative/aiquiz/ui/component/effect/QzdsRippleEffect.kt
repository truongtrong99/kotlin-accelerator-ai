package com.creative.aiquiz.ui.component.effect

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin

@Immutable
data class QzdsRippleConfig(
    val waveCount: Int = 3,
    val color: Color = QzdsPrimitiveColors.White,
    val maxAlpha: Float = 0.6f,
    val strokeWidth: Float = 3f,
    val durationMs: Int = QzdsPrimitiveMotion.VERY_SLOW,
    val decayRate: Float = 2.0f,
)

@Composable
fun Modifier.qzdsRipple(
    trigger: Int,
    origin: Offset = Offset.Unspecified,
    config: QzdsRippleConfig = QzdsRippleConfig(),
): Modifier {
    if (trigger <= 0) return this

    val progress = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = config.durationMs,
                    easing = QzdsPrimitiveMotion.EaseDecelerate,
                )
            )
        }
    }

    return this.drawWithContent {
        drawContent()

        val p = progress.value
        if (p <= 0f || p >= 1f) return@drawWithContent

        val center = if (origin == Offset.Unspecified) {
            Offset(size.width / 2f, size.height / 2f)
        } else {
            origin
        }

        val maxRadius = hypot(size.width.toDouble(), size.height.toDouble()).toFloat()
        val currentRadius = p * maxRadius
        val fadeOut = 1f - p

        for (i in 0 until config.waveCount) {
            val ringRadius = currentRadius - i * (maxRadius / config.waveCount * 0.5f)
            if (ringRadius <= 0f) continue

            val normalizedDistance = ringRadius / maxRadius
            val wave = sin(normalizedDistance * PI * config.waveCount).absoluteValue.toFloat()
            val decay = exp(-config.decayRate * normalizedDistance)
            val alpha = (config.maxAlpha * wave * decay * fadeOut).coerceIn(0f, 1f)

            if (alpha > 0.01f) {
                drawCircle(
                    color = config.color.copy(alpha = alpha),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = config.strokeWidth)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun QzdsRippleEffectPreview() {
    var trigger by remember { mutableIntStateOf(0) }
    Column(
        Modifier.padding(QzdsPrimitiveSpacing.Lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(200.dp)
                .qzdsRipple(
                    trigger = trigger,
                    config = QzdsRippleConfig(
                        color = QzdsPrimitiveColors.Cyan,
                        waveCount = 4,
                        maxAlpha = 0.8f,
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("Tap below to trigger", color = QzdsPrimitiveColors.White)
        }
        Spacer(Modifier.height(QzdsPrimitiveSpacing.Md))
        Button(onClick = { trigger++ }) {
            Text("Trigger Ripple")
        }
    }
}

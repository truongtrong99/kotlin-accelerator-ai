package com.creative.aiquiz.ui.component.effect

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import kotlinx.coroutines.isActive
import kotlin.random.Random

@Composable
fun QzdsConfettiOverlay(
    trigger: Int,
    modifier: Modifier = Modifier,
    config: QzdsConfettiConfig = QzdsConfettiConfig(),
) {
    var frameTicket by remember { mutableStateOf(0) }
    val particles = remember { mutableListOf<Particle>() }

    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect

        val startTime = System.nanoTime()
        val durationNs = config.durationMs * 1_000_000L
        val gravity = 0.0004f

        particles.clear()
        repeat(config.particleCount) {
            particles.add(
                Particle(
                    x = Random.nextFloat(),
                    y = randomFloat(-0.2f, 0.3f),
                    velocityX = randomFloat(-0.0008f, 0.0008f),
                    velocityY = randomFloat(0.0003f, 0.001f),
                    color = config.colors[Random.nextInt(config.colors.size)],
                    rotation = Random.nextFloat() * 360f,
                    rotationSpeed = randomFloat(-3f, 3f),
                    size = randomFloat(6f, 14f),
                )
            )
        }

        var lastFrameNs = System.nanoTime()

        while (isActive && System.nanoTime() - startTime < durationNs) {
            val frameNs = System.nanoTime()
            val deltaMs = (frameNs - lastFrameNs) / 1_000_000f
            lastFrameNs = frameNs

            particles.forEach { p ->
                p.x += p.velocityX * deltaMs
                p.y += p.velocityY * deltaMs + gravity * deltaMs * deltaMs * 0.5f
                p.rotation += p.rotationSpeed * deltaMs
                p.alive = p.y < 1.2f
            }
            particles.removeAll { !it.alive }
            frameTicket++ // trigger recomposition

            kotlinx.coroutines.delay(16L)
        }

        particles.clear()
        frameTicket++
    }

    // Read frameTicket to trigger Canvas recomposition on particle updates
    val currentFrame = frameTicket
    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_EXPRESSION") currentFrame
        particles.forEach { p ->
            val px = p.x * size.width
            val py = p.y * size.height
            rotate(degrees = p.rotation, pivot = Offset(px, py)) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(px - p.size / 2f, py - p.size / 2f),
                    size = Size(p.size, p.size * 0.6f),
                )
            }
        }
    }
}

@Immutable
data class QzdsConfettiConfig(
    val particleCount: Int = 50,
    val colors: List<Color> = listOf(
        QzdsPrimitiveColors.Red400,     // Pink/Red confetti
        QzdsPrimitiveColors.Blue300,    // Blue confetti
        QzdsPrimitiveColors.Green,      // Green confetti
        QzdsPrimitiveColors.Orange,     // Orange confetti
        QzdsPrimitiveColors.Purple400,  // Purple confetti
        QzdsPrimitiveColors.Yellow300,  // Yellow confetti
    ),
    val durationMs: Int = QzdsPrimitiveMotion.VERY_SLOW,
)

private class Particle(
    var x: Float,
    var y: Float,
    val velocityX: Float,
    val velocityY: Float,
    val color: Color,
    var rotation: Float,
    val rotationSpeed: Float,
    val size: Float,
    var alive: Boolean = true,
)

private fun randomFloat(min: Float, max: Float) = Random.nextFloat() * (max - min) + min

package com.creative.aiquiz.ui.component.effect

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutBounce
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Created by dan on 9/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

/**
 * Configuration for glitch effect appearance and behavior
 *
 * @param slices Number of horizontal slices to divide the content into
 * @param durationMillis Total duration of the glitch animation
 * @param glitchColors Colors used for random overlay effects
 * @param maxTranslation Maximum horizontal translation in pixels
 * @param maxScale Maximum scale factor for x-axis distortion
 */
data class QzdsGlitchConfig(
    val slices: Int = 20,
    val durationMillis: Int = 500,
    val glitchColors: List<Color> = listOf(
        Color.Cyan.copy(alpha = 0.5f),
        Color.Magenta.copy(alpha = 0.5f),
        Color.Yellow.copy(alpha = 0.5f),
        Color.Red.copy(alpha = 0.3f),
        Color.Green.copy(alpha = 0.3f),
        Color.Blue.copy(alpha = 0.3f)
    ),
    val maxTranslation: Float = 20f,
    val maxScale: Float = 0.3f
)

/**
 * Applies a glitch effect to any composable content.
 *
 * The effect creates a sci-fi/cyberpunk visual by:
 * - Slicing content into horizontal strips
 * - Randomly translating and scaling each slice
 * - Overlaying random color tints
 * - Animating from chaotic to calm over the duration
 *
 * Usage:
 * ```
 * var triggerGlitch by remember { mutableStateOf(0) }
 *
 * Text(
 *     text = "GLITCH ME!",
 *     modifier = Modifier.qzdsGlitchEffect(
 *         trigger = triggerGlitch,
 *         config = QzdsGlitchConfig(slices = 30)
 *     )
 * )
 *
 * Button(onClick = { triggerGlitch++ }) { Text("Trigger") }
 * ```
 *
 * @param trigger Change this value to restart the glitch animation
 * @param config Configuration for the glitch effect appearance
 */
@Composable
fun Modifier.qzdsGlitchEffect(
    trigger: Int,
    config: QzdsGlitchConfig = QzdsGlitchConfig()
): Modifier {
    // Animation state: 10 -> 0 (chaotic to calm)
    var step by remember { mutableIntStateOf(0) }

    // Create graphics layer for efficient rendering
    val graphicsLayer = rememberGraphicsLayer()

    // Animate step when trigger changes
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            Animatable(10f).animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = config.durationMillis,
                    easing = EaseInOutBounce
                )
            ) {
                step = this.value.roundToInt()
            }
        }
    }

    // Calculate intensity based on current step (1.0 -> 0.0)
    val intensity = step / 10f

    return this.drawWithContent {
        // Record content once to graphics layer
        graphicsLayer.record {
            this@drawWithContent.drawContent()
        }

        if (step > 0 && intensity > 0f) {
            // Apply glitch effect with slicing
            for (i in 0 until config.slices) {
                // Calculate slice boundaries
                val sliceTop = (i / config.slices.toFloat()) * size.height
                val sliceBottom = ((i + 1) / config.slices.toFloat()) * size.height + 1f

                // Random translation on x-axis
                val translateX = if (Random.nextInt(5) < step) {
                    Random.nextInt(-config.maxTranslation.toInt(), config.maxTranslation.toInt()).toFloat() * intensity
                } else {
                    0f
                }

                // Random scale on x-axis
                val scaleX = if (Random.nextInt(10) < step) {
                    1f + (config.maxScale * Random.nextFloat() * intensity)
                } else {
                    1f
                }

                // Apply mutations: translate -> scale -> clip -> draw
                translate(left = translateX) {
                    scale(scaleX = scaleX, scaleY = 1f) {
                        clipRect(
                            top = sliceTop,
                            bottom = sliceBottom
                        ) {
                            drawLayer(graphicsLayer)
                        }
                    }
                }

                // Random color overlay
                if (config.glitchColors.isNotEmpty() && Random.nextInt(5, 30) < step) {
                    clipRect(
                        top = sliceTop,
                        bottom = sliceBottom
                    ) {
                        translate(left = translateX) {
                            drawRect(
                                color = config.glitchColors.random(),
                                topLeft = Offset(0f, sliceTop),
                                size = Size(size.width, sliceBottom - sliceTop),
                                blendMode = BlendMode.SrcAtop
                            )
                        }
                    }
                }
            }
        } else {
            // No glitch effect, draw normally
            drawLayer(graphicsLayer)
        }
    }
}

// ============================================================================
// Previews
// ============================================================================

@Preview(showBackground = true)
@Composable
private fun QzdsGlitchEffectPreview() {
    var glitchTrigger by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Preview with default config
        Text(
            text = "GLITCH EFFECT",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.qzdsGlitchEffect(
                trigger = glitchTrigger,
                config = QzdsGlitchConfig()
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Preview with custom config (more intense)
        Text(
            text = "INTENSE GLITCH",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.Cyan,
            modifier = Modifier.qzdsGlitchEffect(
                trigger = glitchTrigger,
                config = QzdsGlitchConfig(
                    slices = 40,
                    durationMillis = 800,
                    maxTranslation = 30f,
                    maxScale = 0.5f
                )
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Preview with box (complex content)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .qzdsGlitchEffect(
                    trigger = glitchTrigger,
                    config = QzdsGlitchConfig(slices = 25)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "MULTI-LINE",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "GLITCH TEST",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Trigger button
        Button(onClick = { glitchTrigger++ }) {
            Text("TRIGGER GLITCH ($glitchTrigger)")
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun QzdsGlitchEffectDarkPreview() {
    var glitchTrigger by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CYBERPUNK GLITCH",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.Cyan,
            modifier = Modifier.qzdsGlitchEffect(
                trigger = glitchTrigger,
                config = QzdsGlitchConfig(
                    slices = 30,
                    durationMillis = 600,
                    glitchColors = listOf(
                        Color.Cyan.copy(alpha = 0.7f),
                        Color.Magenta.copy(alpha = 0.7f),
                        Color(0xFFFF00FF).copy(alpha = 0.6f)
                    )
                )
            )
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(onClick = { glitchTrigger++ }) {
            Text("ACTIVATE")
        }
    }
}

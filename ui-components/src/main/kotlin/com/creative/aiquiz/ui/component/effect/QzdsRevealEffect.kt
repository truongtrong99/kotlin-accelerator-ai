package com.creative.aiquiz.ui.component.effect

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Text
import com.creative.aiquiz.theme.QzdsPrimitiveMotion

@Composable
fun QzdsTextReveal(
    text: String,
    trigger: Int,
    style: TextStyle,
    delayPerChar: Int = 30,
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(trigger, text) {
        progress.snapTo(0f)
        if (trigger > 0 && text.isNotEmpty()) {
            val totalDuration = (text.length * delayPerChar).coerceAtLeast(QzdsPrimitiveMotion.Medium)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = totalDuration,
                    easing = QzdsPrimitiveMotion.EaseStandard,
                ),
            )
        }
    }

    val visibleText by remember(text) {
        derivedStateOf {
            val count = (progress.value * text.length).toInt()
            text.take(count)
        }
    }

    Text(
        text = visibleText,
        style = style,
        maxLines = Int.MAX_VALUE,
        overflow = TextOverflow.Clip,
    )
}

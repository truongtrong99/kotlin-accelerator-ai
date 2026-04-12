package com.creative.aiquiz.ui.component.text

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import kotlin.math.abs

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun QzDsAnimatedTextCounter(
    modifier: Modifier = Modifier,
    count: Long,
    animationDurationMillis: Int = 500,
    textContent: @Composable (Char) -> Unit
) {
    val isNegative = count < 0
    val absCount = abs(count)
    val digits = remember(absCount) { absCount.toString() }
    val slideUp = remember(count) { count >= 0 }

    Row(
        modifier = modifier.animateContentSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isNegative) {
            textContent('-')
        }

        for (place in digits.indices) {
            key(place) {
                QzDsAnimatedDigitSlot(
                    digitChar = digits[place],
                    slideUp = slideUp,
                    animationDurationMillis = animationDurationMillis,
                    textContent = textContent
                )
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun QzDsAnimatedDigitSlot(
    digitChar: Char,
    slideUp: Boolean,
    animationDurationMillis: Int,
    textContent: @Composable (Char) -> Unit
) {
    AnimatedContent(
        targetState = digitChar,
        transitionSpec = {
            val tweenSpec = tween<IntOffset>(durationMillis = animationDurationMillis, easing = LinearEasing)
            if (slideUp) {
                slideInVertically(animationSpec = tweenSpec) { -it }
                    .togetherWith(slideOutVertically(animationSpec = tweenSpec) { it })
            } else {
                slideInVertically(animationSpec = tweenSpec) { it }
                    .togetherWith(slideOutVertically(animationSpec = tweenSpec) { -it })
            }
        },
        label = "counter_digit_animation"
    ) { char ->
        textContent(char)
    }
}

@Preview
@Composable
fun QzDsAnimatedTextCounterPreview() {
    var number by remember { mutableLongStateOf(0L) }
    Row(
        Modifier.wrapContentSize().padding(QzdsPrimitiveSpacing.Md),
        horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(onClick = { number += 3 }) {
            Text("+")
        }
        Button(onClick = { number -= 3 }) {
            Text("-")
        }
        QzDsAnimatedTextCounter(Modifier, number) {
            Text(
                it.toString(),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
    }
}

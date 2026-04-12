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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val AllowedChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 !?.,;:-_"

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun QzDsAnimatedText(
    modifier: Modifier = Modifier,
    text: String,
    rollDurationMillis: Long = 50L,
    maxRollsPerChar: Int = 10,
    allowedChars: String = AllowedChars,
    textContent: @Composable (Char) -> Unit
) {
    val animationDuration = remember(rollDurationMillis) { (rollDurationMillis * 0.9).toInt() }

    Row(
        modifier = modifier.animateContentSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (position in text.indices) {
            key(position) {
                QzDsAnimatedCharSlot(
                    targetChar = text[position],
                    rollDurationMillis = rollDurationMillis,
                    maxRollsPerChar = maxRollsPerChar,
                    allowedChars = allowedChars,
                    animationDuration = animationDuration,
                    textContent = textContent
                )
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun QzDsAnimatedCharSlot(
    targetChar: Char,
    rollDurationMillis: Long,
    maxRollsPerChar: Int,
    allowedChars: String,
    animationDuration: Int,
    textContent: @Composable (Char) -> Unit
) {
    var displayedChar by remember { mutableStateOf(' ') }

    LaunchedEffect(targetChar) {
        if (displayedChar == targetChar) return@LaunchedEffect

        if (targetChar == ' ') {
            displayedChar = ' '
            return@LaunchedEffect
        }

        val rolls = Random.nextInt(maxRollsPerChar / 2, maxRollsPerChar + 1)
        repeat(rolls) {
            displayedChar = allowedChars.random()
            delay(rollDurationMillis)
        }
        displayedChar = targetChar
    }

    AnimatedContent(
        targetState = displayedChar,
        transitionSpec = {
            val tweenSpec = tween<IntOffset>(durationMillis = animationDuration, easing = LinearEasing)
            if (targetState > initialState) {
                slideInVertically(animationSpec = tweenSpec) { -it }
                    .togetherWith(slideOutVertically(animationSpec = tweenSpec) { it })
            } else {
                slideInVertically(animationSpec = tweenSpec) { it }
                    .togetherWith(slideOutVertically(animationSpec = tweenSpec) { -it })
            }
        },
        label = "char_animation"
    ) { char ->
        textContent(char)
    }
}

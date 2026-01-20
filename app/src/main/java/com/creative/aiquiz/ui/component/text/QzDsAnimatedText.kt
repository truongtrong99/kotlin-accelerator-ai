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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.delay
import timber.log.Timber
import kotlin.random.Random

/**
 * Created by dan on 9/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

private const val AllowedChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 !?.,;:-_"

private data class QzCharacterItem(
    val char: Char,
    val position: Int,
    val textHash: Int
) : Comparable<QzCharacterItem> {
    override fun compareTo(other: QzCharacterItem): Int {
        return char.compareTo(other.char)
    }
}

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
    // Current displayed text with rolling animation
    var currentText by remember { mutableStateOf("") }

    // Animate text changes character by character
    LaunchedEffect(text) {
        Timber.d("Animating text change to: $currentText | $text")
        if (text == currentText) return@LaunchedEffect

        // Ensure currentText has same length as target
        if (currentText.length != text.length) {
            currentText = " ".repeat(text.length)
        }

        val targetLength = text.length
        val charArray = currentText.toCharArray()

        // Calculate how many rolls each character needs
        val rollsPerChar = List(targetLength) { index ->
            if (charArray[index] == text[index]) {
                0 // Already correct, no rolling needed
            } else {
                Random.nextInt(maxRollsPerChar / 2, maxRollsPerChar + 1)
            }
        }

        // Animate each character position
        val maxRolls = rollsPerChar.maxOrNull() ?: 0
        var currentRoll = 0

        while (currentRoll < maxRolls) {
            for (index in charArray.indices) {
                if (charArray[index] != text[index]) {
                    if (currentRoll >= rollsPerChar[index]) {
                        // Time to reveal the correct character
                        charArray[index] = text[index]
                    } else {
                        // Roll to random character
                        charArray[index] = if (text[index] == ' ') {
                            ' ' // Don't roll spaces
                        } else {
                            allowedChars.random()
                        }
                    }
                }
            }

            currentText = String(charArray)
            currentRoll++

            if (currentRoll < maxRolls) {
                delay(rollDurationMillis)
            }
        }

        // Ensure final text is correct
        currentText = text
    }

    // Derive character list (derivedStateOf auto-tracks currentText and text)
    val charactersList by remember {
        derivedStateOf {
            currentText.mapIndexed { index, c ->
                QzCharacterItem(c, index, text.hashCode())
            }
        }
    }

    // Pre-compute animation duration to avoid recreation in transitionSpec
    val animationDuration = remember(rollDurationMillis) { (rollDurationMillis * 0.9).toInt() }

    Row(
        modifier = modifier.animateContentSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Animate each character
        charactersList.forEach { characterItem ->
            key(characterItem.position) {
                AnimatedContent(
                    targetState = characterItem,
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
                    label = "character_animation"
                ) { animatedChar ->
                    textContent(animatedChar.char)
                }
            }
        }
    }
}

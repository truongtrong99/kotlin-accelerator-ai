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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Created by dan on 9/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
 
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
    
    // Derive digits list (only recalculates when count changes)
    val digitsList by remember(absCount) {
        derivedStateOf {
            absCount.toString()
                .mapIndexed { index, c -> Digit(c, absCount, index) }
        }
    }
    
    Row(
        modifier = modifier.animateContentSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Show minus sign for negative numbers
        if (isNegative) {
            textContent('-')
        }
        
        // Animate each digit with stable key
        digitsList.forEach { digit ->
            key(digit.place) {
                AnimatedContent(
                    targetState = digit,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInVertically(
                                animationSpec = tween(
                                    durationMillis = animationDurationMillis,
                                    easing = LinearEasing
                                )
                            ) { -it }.togetherWith(
                                slideOutVertically(
                                    animationSpec = tween(
                                        durationMillis = animationDurationMillis,
                                        easing = LinearEasing
                                    )
                                ) { it }
                            )
                        } else {
                            slideInVertically(
                                animationSpec = tween(
                                    durationMillis = animationDurationMillis,
                                    easing = LinearEasing
                                )
                            ) { it }.togetherWith(
                                slideOutVertically(
                                    animationSpec = tween(
                                        durationMillis = animationDurationMillis,
                                        easing = LinearEasing
                                    )
                                ) { -it }
                            )
                        }
                    },
                    label = "counter_digit_animation_${digit.place}"
                ) { animatedDigit ->
                    textContent(animatedDigit.digitChar)
                }
            }
        }
    }
}

@Preview
@Composable
fun QzDsAnimatedTextCounterPreview() {
    var number by remember { mutableLongStateOf(0L) }
    Row(
        Modifier.wrapContentSize().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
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

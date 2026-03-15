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

        if (isNegative) {
            textContent('-')
        }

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

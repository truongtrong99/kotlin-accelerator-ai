package com.creative.aiquiz.ui.component.text

import timber.log.Timber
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random
import androidx.compose.ui.unit.IntOffset

/**
 * Created by dan on 9/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun QzDsAnimatedMoneyCounter(
    modifier: Modifier = Modifier,
    amount: Long,
    currencySymbol: String = "$",
    thousandSeparator: Char = '.',
    showCurrencyAtEnd: Boolean = true,
    stepDelayMillis: Long = 150L,
    textContent: @Composable (Char) -> Unit
) {
    // Animated current amount with step delay
    var currentAmount by remember { mutableLongStateOf(0) }
    
    // Animate amount changes with delay
    LaunchedEffect(amount) {
        Timber.d("Animating amount change from $currentAmount | $amount")
        val diff = amount - currentAmount
        if (diff == 0L) return@LaunchedEffect

        val step = if (diff > 0) {
            // Calculate step size (at least 1, scale based on difference)
            maxOf(1L, diff / 6)
        } else {
            // For negative, scale down
            minOf(-1L, diff / 6)
        }

        while (currentAmount != amount) {
            val remaining = amount - currentAmount
            currentAmount = if (abs(remaining) <= abs(step)) {
                // Last step - jump to final value
                amount
            } else {
                // Increment/decrement by step with small random jitter for visual effect
                val jitterMagnitude = abs(step) / 10
                val jitter = if (jitterMagnitude > 0) {
                    Random.nextLong(-jitterMagnitude, jitterMagnitude + 1)
                } else {
                    0L
                }
                currentAmount + step + jitter
            }
            // Clamp to target if overshot (positive) or undershot (negative)
            if ((step > 0 && currentAmount > amount) || (step < 0 && currentAmount < amount)) {
                currentAmount = amount
            }
            delay(stepDelayMillis)
        }
    }
    
    // Remember formatter to avoid recreation on every recomposition
    val formatter = remember(thousandSeparator) {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = thousandSeparator
        }
        DecimalFormat("#,###", symbols)
    }
    
    // Derive formatted digits list (derivedStateOf auto-tracks currentAmount and formatter)
    val digitsList by remember {
        derivedStateOf {
            val absAmount = abs(currentAmount)
            val formattedAmount = formatter.format(absAmount)
            formattedAmount.mapIndexed { index, c -> Digit(c, absAmount, index) }
        }
    }

    // Pre-compute animation duration to avoid recreation in transitionSpec
    val animationDuration = remember(stepDelayMillis) { (stepDelayMillis * 0.9).toInt() }
    
    val isNegative = currentAmount < 0
    
    Row(
        modifier = modifier.animateContentSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Show minus sign for negative numbers
        if (isNegative) {
            textContent('-')
        }
        
        // Show currency symbol at the beginning if not at end
        if (!showCurrencyAtEnd) {
            currencySymbol.forEach { char ->
                textContent(char)
            }
            textContent(' ')
        }
        
        // Animate each character (digits and separators)
        digitsList.forEach { digit ->
            key(digit.place) {
                AnimatedContent(
                    targetState = digit,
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
                    label = "money_digit_animation"
                ) { animatedDigit ->
                    textContent(animatedDigit.digitChar)
                }
            }
        }
        
        // Show currency symbol at the end if specified
        if (showCurrencyAtEnd) {
            textContent(' ')
            currencySymbol.forEach { char ->
                textContent(char)
            }
        }
    }
}

// region Previews

@Preview(showBackground = true)
@Composable
private fun QzDsAnimatedMoneyCounterDefaultPreview() {
    QzDsAnimatedMoneyCounter(
        amount = 1000000L,
        currencySymbol = "$",
        showCurrencyAtEnd = true
    ) { char ->
        Text(char.toString(), style = MaterialTheme.typography.headlineMedium)
    }
}

@Preview(showBackground = true)
@Composable
private fun QzDsAnimatedMoneyCounterCurrencyAtStartPreview() {
    QzDsAnimatedMoneyCounter(
        amount = 50000L,
        currencySymbol = "$",
        showCurrencyAtEnd = false
    ) { char ->
        Text(char.toString(), style = MaterialTheme.typography.headlineMedium)
    }
}

@Preview(showBackground = true)
@Composable
private fun QzDsAnimatedMoneyCounterZeroPreview() {
    QzDsAnimatedMoneyCounter(
        amount = 0L,
        currencySymbol = "$"
    ) { char ->
        Text(char.toString(), style = MaterialTheme.typography.headlineMedium)
    }
}

@Preview(showBackground = true)
@Composable
private fun QzDsAnimatedMoneyCounterLargeAmountPreview() {
    QzDsAnimatedMoneyCounter(
        amount = 999_999_999L,
        currencySymbol = "$",
        thousandSeparator = ','
    ) { char ->
        Text(char.toString(), style = MaterialTheme.typography.titleLarge)
    }
}

@Preview(showBackground = true, name = "VND Currency")
@Composable
private fun QzDsAnimatedMoneyCounterVndPreview() {
    QzDsAnimatedMoneyCounter(
        amount = 15_000_000L,
        currencySymbol = "VND",
        thousandSeparator = '.',
        showCurrencyAtEnd = true
    ) { char ->
        Text(char.toString(), style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun QzDsAnimatedMoneyCounterInteractivePreview() {
    var amount by remember { mutableLongStateOf(1000000L) }
    Row(
        Modifier.wrapContentSize().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(onClick = { amount += 500000 }) { Text("+500K") }
        Button(onClick = { amount -= 500000 }) { Text("-500K") }
        QzDsAnimatedMoneyCounter(
            amount = amount,
            currencySymbol = "$",
            showCurrencyAtEnd = true
        ) { char ->
            Text(char.toString(), style = MaterialTheme.typography.headlineMedium)
        }
    }
}

// endregion

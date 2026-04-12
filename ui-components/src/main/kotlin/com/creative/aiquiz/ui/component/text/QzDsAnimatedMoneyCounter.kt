package com.creative.aiquiz.ui.component.text

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.delay
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun QzDsAnimatedMoneyCounter(
    modifier: Modifier = Modifier,
    amount: Long,
    currencySymbol: String = "$",
    thousandSeparator: Char = '.',
    showCurrencyAtEnd: Boolean = true,
    stepDelayMillis: Long = 200L,
    animateFromZero: Boolean = true,
    textContent: @Composable (Char) -> Unit
) {
    var currentAmount by remember { mutableLongStateOf(if (animateFromZero) 0L else amount) }
    var isCountingUp by remember { mutableStateOf(true) }

    val formatter = remember(thousandSeparator) {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = thousandSeparator
        }
        DecimalFormat("#,###", symbols)
    }

    val digitsList : ImmutableList<Digit> by remember(formatter) {
        derivedStateOf<ImmutableList<Digit>> {
            val absAmount = abs(currentAmount)
            formatter.format(absAmount).mapIndexed { index, c ->
                Digit(c, absAmount, index)
            }.toPersistentList()
        }
    }

    val animationDuration = remember(stepDelayMillis) { (stepDelayMillis * 0.9).toInt() }

    val isNegative by remember { derivedStateOf { currentAmount < 0 } }

    LaunchedEffect(amount) {
        val diff = amount - currentAmount
        if (diff == 0L) return@LaunchedEffect

        isCountingUp = diff > 0

        val step = if (diff > 0) maxOf(1L, diff / 6) else minOf(-1L, diff / 6)

        while (currentAmount != amount) {
            val remaining = amount - currentAmount
            currentAmount = if (abs(remaining) <= abs(step)) {
                amount
            } else {
                val jitterMagnitude = abs(step) / 10
                val jitter = if (jitterMagnitude > 0) {
                    Random.nextLong(-jitterMagnitude, jitterMagnitude + 1)
                } else {
                    0L
                }
                (currentAmount + step + jitter).let { next ->
                    if (step > 0) next.coerceAtMost(amount) else next.coerceAtLeast(amount)
                }
            }
            delay(stepDelayMillis)
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isNegative) {
            textContent('-')
        }

        if (!showCurrencyAtEnd) {
            currencySymbol.forEach { textContent(it) }
            textContent(' ')
        }

        digitsList.forEach { digit ->
            key(digit.place) {
                SlideDigitChar(
                    targetDigit = digit,
                    slideUp = isCountingUp,
                    durationMillis = animationDuration,
                    digitCount = digitsList.size,
                    textContent = textContent
                )
            }
        }

        if (showCurrencyAtEnd) {
            textContent(' ')
            currencySymbol.forEach { textContent(it) }
        }
    }
}

/**
 * Animates a single digit character using graphicsLayer (draw-phase only).
 * Two composables (entering + exiting) are always composed but clipped —
 * animation runs entirely in the draw phase without triggering recomposition or re-layout.
 */
@Composable
private fun SlideDigitChar(
    targetDigit: Digit,
    slideUp: Boolean,
    durationMillis: Int,
    digitCount: Int,
    textContent: @Composable (Char) -> Unit
) {
    var enteringChar by remember { mutableStateOf(targetDigit.digitChar) }
    var exitingChar by remember { mutableStateOf(targetDigit.digitChar) }
    val progress = remember { Animatable(1f) }

    // Stagger: rightmost digits (higher place) animate first, leftmost last
    // Plus small random jitter for organic feel
    val staggerDelay = remember(targetDigit.place, digitCount) {
        val positionFromRight = digitCount - 1 - targetDigit.place
        val baseDelay = positionFromRight * 25L
        val jitter = Random.nextLong(0, 30)
        baseDelay + jitter
    }

    val variedDuration = remember(durationMillis) {
        durationMillis + Random.nextInt(-20, 30)
    }

    LaunchedEffect(targetDigit.digitChar) {
        if (targetDigit.digitChar != enteringChar) {
            exitingChar = enteringChar
            enteringChar = targetDigit.digitChar
            delay(staggerDelay)
            progress.snapTo(0f)
            progress.animateTo(1f, tween(variedDuration, easing = LinearEasing))
        }
    }

    Box(Modifier.clipToBounds()) {
        // Exiting char: center → off-screen
        Box(
            Modifier.graphicsLayer {
                val dir = if (slideUp) 1f else -1f
                translationY = progress.value * dir * size.height
            }
        ) {
            textContent(exitingChar)
        }
        // Entering char: off-screen → center
        Box(
            Modifier.graphicsLayer {
                val dir = if (slideUp) 1f else -1f
                translationY = (progress.value - 1f) * dir * size.height
            }
        ) {
            textContent(enteringChar)
        }
    }
}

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
        Modifier.wrapContentSize().padding(QzdsPrimitiveSpacing.Md),
        horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm2),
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

package com.creative.aiquiz.biz.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Formats a Long value as a money display string.
 * Uses US currency format with dot separators for thousands.
 * Example: 1000000 -> "$ 1.000.000"
 */
fun Long.toMoneyDisplay(): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    format.maximumFractionDigits = 0 // No decimal places for whole numbers
    // US format uses comma for grouping, replace with dot for game display
    return format.format(this)
        .replace(",", ".")
        .replace("$", "$ ") // Add space after currency symbol
}

package com.creative.aiquiz.core.util

import java.text.NumberFormat
import java.util.Locale

fun Long.toMoneyDisplay(): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    format.maximumFractionDigits = 0
    return format.format(this)
        .replace(",", ".")
        .replace("$", "$ ")
}

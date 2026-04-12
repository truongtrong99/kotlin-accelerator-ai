package com.creative.aiquiz.ui.component.text

import androidx.compose.runtime.Stable

@Stable
data class Digit(val digitChar: Char, val fullNumber: Long, val place: Int) {
    override fun equals(other: Any?): Boolean {
        return when (other) {
            is Digit -> digitChar == other.digitChar
            else -> super.equals(other)
        }
    }

    override fun hashCode(): Int {

        return digitChar.hashCode()
    }

}

operator fun Digit.compareTo(other: Digit): Int {
    return fullNumber.compareTo(other.fullNumber)
}
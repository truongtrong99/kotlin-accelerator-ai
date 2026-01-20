package com.creative.aiquiz.ui.component.text

/**
 * Created by dan on 9/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

data class Digit(val digitChar: Char, val fullNumber: Long, val place: Int) {
    override fun equals(other: Any?): Boolean {
        return when (other) {
            is Digit -> digitChar == other.digitChar
            else -> super.equals(other)
        }
    }

    override fun hashCode(): Int {
        // Only use digitChar to match equals() contract
        return digitChar.hashCode()
    }

}

operator fun Digit.compareTo(other: Digit): Int {
    return fullNumber.compareTo(other.fullNumber)
}
package com.creative.kta.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class CompactScreenFontScaleTest {
    @Test
    fun compactScreenFontScale_reducesDefaultScaleOnVeryCompactWidth() {
        assertEquals(0.92f, compactScreenFontScale(screenWidthDp = 320, systemFontScale = 1f), 0.001f)
    }

    @Test
    fun compactScreenFontScale_reducesDefaultScaleOnCompactWidth() {
        assertEquals(0.95f, compactScreenFontScale(screenWidthDp = 360, systemFontScale = 1f), 0.001f)
    }

    @Test
    fun compactScreenFontScale_reducesDefaultScaleSlightlyOnMediumCompactWidth() {
        assertEquals(0.98f, compactScreenFontScale(screenWidthDp = 400, systemFontScale = 1f), 0.001f)
    }

    @Test
    fun compactScreenFontScale_keepsDefaultScaleOnLargerWidths() {
        assertEquals(1f, compactScreenFontScale(screenWidthDp = 411, systemFontScale = 1f), 0.001f)
    }

    @Test
    fun compactScreenFontScale_preservesUserReducedFontScale() {
        assertEquals(0.85f, compactScreenFontScale(screenWidthDp = 320, systemFontScale = 0.85f), 0.001f)
    }

    @Test
    fun compactScreenFontScale_keepsLargeFontScaleAtLeastDefault() {
        assertEquals(1f, compactScreenFontScale(screenWidthDp = 320, systemFontScale = 1.05f), 0.001f)
    }
}

package com.creative.kta.ui.launcher.popup

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HazeUtilsTest {
    @Test
    fun shouldUseHaze_returnsFalseForSdkBelowTiramisu() {
        assertFalse(shouldUseHaze(sdkInt = 32))
    }

    @Test
    fun shouldUseHaze_returnsTrueForSdkTiramisuAndAbove() {
        assertTrue(shouldUseHaze(sdkInt = 33))
    }
}

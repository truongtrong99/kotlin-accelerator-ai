package com.creative.aiquiz.biz.manage.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for AnswerRevealState enum.
 * Tests state values, transitions, and enum behavior.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class AnswerRevealStateTest {

    // ========== Enum Value Tests ==========

    @Test
    fun `AnswerRevealState has exactly 2 values`() {
        val values = AnswerRevealState.entries

        assertEquals("Should have 2 states", 2, values.size)
    }

    @Test
    fun `AnswerRevealState contains PENDING`() {
        assertTrue("Should contain PENDING", AnswerRevealState.entries.contains(AnswerRevealState.PENDING))
    }

    @Test
    fun `AnswerRevealState contains REVEALED`() {
        assertTrue("Should contain REVEALED", AnswerRevealState.entries.contains(AnswerRevealState.REVEALED))
    }

    // ========== Ordinal Tests ==========

    @Test
    fun `PENDING ordinal is 0`() {
        assertEquals("PENDING should be first", 0, AnswerRevealState.PENDING.ordinal)
    }

    @Test
    fun `REVEALED ordinal is 1`() {
        assertEquals("REVEALED should be second", 1, AnswerRevealState.REVEALED.ordinal)
    }

    // ========== Name Tests ==========

    @Test
    fun `PENDING name is correct`() {
        assertEquals("PENDING", AnswerRevealState.PENDING.name)
    }

    @Test
    fun `REVEALED name is correct`() {
        assertEquals("REVEALED", AnswerRevealState.REVEALED.name)
    }

    // ========== valueOf Tests ==========

    @Test
    fun `valueOf PENDING returns correct enum`() {
        assertEquals(AnswerRevealState.PENDING, AnswerRevealState.valueOf("PENDING"))
    }

    @Test
    fun `valueOf REVEALED returns correct enum`() {
        assertEquals(AnswerRevealState.REVEALED, AnswerRevealState.valueOf("REVEALED"))
    }

    @Test
    fun `valueOf invalid throws exception`() {
        var threw = false
        try {
            AnswerRevealState.valueOf("INVALID")
        } catch (e: IllegalArgumentException) {
            threw = true
        }
        assertTrue("Should throw for invalid value", threw)
    }

    // ========== State Transition Semantics ==========

    @Test
    fun `PENDING represents waiting state`() {
        // Semantic test - PENDING means answer selected but not yet revealed
        val state = AnswerRevealState.PENDING

        assertEquals("PENDING is initial reveal state", AnswerRevealState.PENDING, state)
    }

    @Test
    fun `REVEALED represents final state`() {
        // Semantic test - REVEALED means correct/wrong feedback shown
        val state = AnswerRevealState.REVEALED

        assertEquals("REVEALED is final reveal state", AnswerRevealState.REVEALED, state)
    }

    @Test
    fun `states represent a progression`() {
        // PENDING comes before REVEALED in ordinal order
        assertTrue(
            "PENDING should come before REVEALED",
            AnswerRevealState.PENDING.ordinal < AnswerRevealState.REVEALED.ordinal
        )
    }

    // ========== Equality Tests ==========

    @Test
    fun `same enum values are equal`() {
        val pending1 = AnswerRevealState.PENDING
        val pending2 = AnswerRevealState.PENDING

        assertEquals("Same values should be equal", pending1, pending2)
        assertTrue("Should be same instance", pending1 === pending2)
    }

    @Test
    fun `different enum values are not equal`() {
        assertNotEquals("PENDING should not equal REVEALED", AnswerRevealState.PENDING, AnswerRevealState.REVEALED)
    }

    // ========== when Expression Tests ==========

    @Test
    fun `when expression is exhaustive`() {
        val states = AnswerRevealState.entries

        states.forEach { state ->
            val result = when (state) {
                AnswerRevealState.PENDING -> "pending"
                AnswerRevealState.REVEALED -> "revealed"
            }
            assertTrue("Result should not be empty", result.isNotEmpty())
        }
    }

    @Test
    fun `when expression handles PENDING`() {
        val state = AnswerRevealState.PENDING

        val result = when (state) {
            AnswerRevealState.PENDING -> "waiting"
            AnswerRevealState.REVEALED -> "done"
        }

        assertEquals("Should match PENDING", "waiting", result)
    }

    @Test
    fun `when expression handles REVEALED`() {
        val state = AnswerRevealState.REVEALED

        val result = when (state) {
            AnswerRevealState.PENDING -> "waiting"
            AnswerRevealState.REVEALED -> "done"
        }

        assertEquals("Should match REVEALED", "done", result)
    }

    // ========== Iteration Tests ==========

    @Test
    fun `entries returns all values`() {
        val entries = AnswerRevealState.entries

        assertTrue("Should contain PENDING", entries.contains(AnswerRevealState.PENDING))
        assertTrue("Should contain REVEALED", entries.contains(AnswerRevealState.REVEALED))
    }

    @Test
    fun `values returns all values`() {
        @Suppress("DEPRECATION")
        val values = AnswerRevealState.values()

        assertEquals("Should have 2 values", 2, values.size)
    }

    // ========== HashCode Tests ==========

    @Test
    fun `hashCode is consistent for same value`() {
        val hash1 = AnswerRevealState.PENDING.hashCode()
        val hash2 = AnswerRevealState.PENDING.hashCode()

        assertEquals("HashCode should be stable", hash1, hash2)
    }

    @Test
    fun `hashCode differs for different values`() {
        val pendingHash = AnswerRevealState.PENDING.hashCode()
        val revealedHash = AnswerRevealState.REVEALED.hashCode()

        assertNotEquals("Different values should have different hashCodes", pendingHash, revealedHash)
    }

    // ========== toString Tests ==========

    @Test
    fun `toString returns name for PENDING`() {
        assertEquals("PENDING", AnswerRevealState.PENDING.toString())
    }

    @Test
    fun `toString returns name for REVEALED`() {
        assertEquals("REVEALED", AnswerRevealState.REVEALED.toString())
    }

    // ========== Integration with GamePhase ==========

    @Test
    fun `AnswerRevealState can be used in GamePhase Answered`() {
        val pendingPhase = GamePhase.Answered("Paris", true, AnswerRevealState.PENDING)
        val revealedPhase = GamePhase.Answered("Paris", true, AnswerRevealState.REVEALED)

        assertEquals("PENDING state should be stored", AnswerRevealState.PENDING, pendingPhase.revealState)
        assertEquals("REVEALED state should be stored", AnswerRevealState.REVEALED, revealedPhase.revealState)
    }
}

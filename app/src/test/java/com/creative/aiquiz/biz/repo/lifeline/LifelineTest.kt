package com.creative.aiquiz.biz.repo.lifeline

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for LifelineType enum and LifelineState data class.
 * Tests lifeline state management and usage tracking.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class LifelineTest {

    // ========== LifelineType Enum Tests ==========

    @Test
    fun `LifelineType has three types`() {
        // When
        val types = LifelineType.entries

        // Then
        assertEquals("Should have 3 lifeline types", 3, types.size)
    }

    @Test
    fun `LifelineType contains FIFTY_FIFTY`() {
        // Then
        assertTrue("Should contain FIFTY_FIFTY", LifelineType.entries.contains(LifelineType.FIFTY_FIFTY))
    }

    @Test
    fun `LifelineType contains AUDIENCE_POLL`() {
        // Then
        assertTrue("Should contain AUDIENCE_POLL", LifelineType.entries.contains(LifelineType.AUDIENCE_POLL))
    }

    @Test
    fun `LifelineType contains AI_ASSISTANT`() {
        // Then
        assertTrue("Should contain AI_ASSISTANT", LifelineType.entries.contains(LifelineType.AI_ASSISTANT))
    }

    @Test
    fun `LifelineType ordinal values are consistent`() {
        // Then
        assertEquals("FIFTY_FIFTY should be first", 0, LifelineType.FIFTY_FIFTY.ordinal)
        assertEquals("AUDIENCE_POLL should be second", 1, LifelineType.AUDIENCE_POLL.ordinal)
        assertEquals("AI_ASSISTANT should be third", 2, LifelineType.AI_ASSISTANT.ordinal)
    }

    @Test
    fun `LifelineType name values are correct`() {
        // Then
        assertEquals("FIFTY_FIFTY", LifelineType.FIFTY_FIFTY.name)
        assertEquals("AUDIENCE_POLL", LifelineType.AUDIENCE_POLL.name)
        assertEquals("AI_ASSISTANT", LifelineType.AI_ASSISTANT.name)
    }

    @Test
    fun `LifelineType valueOf works correctly`() {
        // Then
        assertEquals(LifelineType.FIFTY_FIFTY, LifelineType.valueOf("FIFTY_FIFTY"))
        assertEquals(LifelineType.AUDIENCE_POLL, LifelineType.valueOf("AUDIENCE_POLL"))
        assertEquals(LifelineType.AI_ASSISTANT, LifelineType.valueOf("AI_ASSISTANT"))
    }

    // ========== LifelineState Constructor Tests ==========

    @Test
    fun `LifelineState default values`() {
        // When
        val state = LifelineState(LifelineType.FIFTY_FIFTY)

        // Then
        assertEquals("Type should be FIFTY_FIFTY", LifelineType.FIFTY_FIFTY, state.type)
        assertFalse("Default isUsed should be false", state.isUsed)
        assertTrue("Default isAvailable should be true", state.isAvailable)
    }

    @Test
    fun `LifelineState with custom values`() {
        // When
        val state = LifelineState(
            type = LifelineType.AUDIENCE_POLL,
            isUsed = true,
            isAvailable = false
        )

        // Then
        assertEquals("Type should be AUDIENCE_POLL", LifelineType.AUDIENCE_POLL, state.type)
        assertTrue("isUsed should be true", state.isUsed)
        assertFalse("isAvailable should be false", state.isAvailable)
    }

    // ========== canBeUsed Tests ==========

    @Test
    fun `canBeUsed returns true when available and not used`() {
        // Given
        val state = LifelineState(
            type = LifelineType.FIFTY_FIFTY,
            isUsed = false,
            isAvailable = true
        )

        // Then
        assertTrue("Should be usable", state.canBeUsed())
    }

    @Test
    fun `canBeUsed returns false when already used`() {
        // Given
        val state = LifelineState(
            type = LifelineType.FIFTY_FIFTY,
            isUsed = true,
            isAvailable = true
        )

        // Then
        assertFalse("Should not be usable when used", state.canBeUsed())
    }

    @Test
    fun `canBeUsed returns false when not available`() {
        // Given
        val state = LifelineState(
            type = LifelineType.FIFTY_FIFTY,
            isUsed = false,
            isAvailable = false
        )

        // Then
        assertFalse("Should not be usable when unavailable", state.canBeUsed())
    }

    @Test
    fun `canBeUsed returns false when both used and unavailable`() {
        // Given
        val state = LifelineState(
            type = LifelineType.FIFTY_FIFTY,
            isUsed = true,
            isAvailable = false
        )

        // Then
        assertFalse("Should not be usable", state.canBeUsed())
    }

    // ========== markAsUsed Tests ==========

    @Test
    fun `markAsUsed returns state with isUsed true`() {
        // Given
        val state = LifelineState(
            type = LifelineType.AI_ASSISTANT,
            isUsed = false,
            isAvailable = true
        )

        // When
        val used = state.markAsUsed()

        // Then
        assertTrue("isUsed should be true after marking", used.isUsed)
    }

    @Test
    fun `markAsUsed preserves type and availability`() {
        // Given
        val state = LifelineState(
            type = LifelineType.AI_ASSISTANT,
            isUsed = false,
            isAvailable = true
        )

        // When
        val used = state.markAsUsed()

        // Then
        assertEquals("Type should be preserved", LifelineType.AI_ASSISTANT, used.type)
        assertTrue("isAvailable should be preserved", used.isAvailable)
    }

    @Test
    fun `markAsUsed returns new instance`() {
        // Given
        val state = LifelineState(LifelineType.FIFTY_FIFTY)

        // When
        val used = state.markAsUsed()

        // Then
        assertNotEquals("Should return different instance", state, used)
        assertFalse("Original should remain unchanged", state.isUsed)
    }

    @Test
    fun `markAsUsed on already used state keeps isUsed true`() {
        // Given
        val state = LifelineState(
            type = LifelineType.FIFTY_FIFTY,
            isUsed = true
        )

        // When
        val used = state.markAsUsed()

        // Then
        assertTrue("isUsed should still be true", used.isUsed)
    }

    // ========== Data Class Behavior Tests ==========

    @Test
    fun `LifelineState equality compares all fields`() {
        // Given
        val state1 = LifelineState(LifelineType.FIFTY_FIFTY, false, true)
        val state2 = LifelineState(LifelineType.FIFTY_FIFTY, false, true)
        val state3 = LifelineState(LifelineType.AUDIENCE_POLL, false, true)
        val state4 = LifelineState(LifelineType.FIFTY_FIFTY, true, true)
        val state5 = LifelineState(LifelineType.FIFTY_FIFTY, false, false)

        // Then
        assertEquals("Same values should be equal", state1, state2)
        assertNotEquals("Different type should not be equal", state1, state3)
        assertNotEquals("Different isUsed should not be equal", state1, state4)
        assertNotEquals("Different isAvailable should not be equal", state1, state5)
    }

    @Test
    fun `LifelineState hashCode is consistent with equals`() {
        // Given
        val state1 = LifelineState(LifelineType.AI_ASSISTANT, false, true)
        val state2 = LifelineState(LifelineType.AI_ASSISTANT, false, true)

        // Then
        assertEquals("Equal objects should have same hashCode", state1.hashCode(), state2.hashCode())
    }

    @Test
    fun `LifelineState copy preserves unmodified fields`() {
        // Given
        val original = LifelineState(LifelineType.AUDIENCE_POLL, false, true)

        // When
        val copied = original.copy(isUsed = true)

        // Then
        assertEquals("Type should be preserved", LifelineType.AUDIENCE_POLL, copied.type)
        assertTrue("isUsed should be updated", copied.isUsed)
        assertTrue("isAvailable should be preserved", copied.isAvailable)
    }

    // ========== All Lifeline Types Tests ==========

    @Test
    fun `all lifeline types have unique identity`() {
        // Given
        val types = LifelineType.entries

        // Then
        assertEquals("All types should be unique", types.size, types.toSet().size)
    }

    @Test
    fun `create states for all lifeline types`() {
        // When
        val states = LifelineType.entries.map { LifelineState(it) }

        // Then
        assertEquals("Should create 3 states", 3, states.size)
        states.forEach { state ->
            assertFalse("Default isUsed should be false", state.isUsed)
            assertTrue("Default isAvailable should be true", state.isAvailable)
            assertTrue("Should be usable by default", state.canBeUsed())
        }
    }

    @Test
    fun `mark all lifeline types as used`() {
        // Given
        val states = LifelineType.entries.map { LifelineState(it) }

        // When
        val usedStates = states.map { it.markAsUsed() }

        // Then
        usedStates.forEach { state ->
            assertTrue("All should be marked as used", state.isUsed)
            assertFalse("None should be usable after use", state.canBeUsed())
        }
    }

    // ========== Integration Scenarios ==========

    @Test
    fun `typical lifeline usage flow`() {
        // Start with fresh lifeline
        var state = LifelineState(LifelineType.FIFTY_FIFTY)
        assertTrue("Should be usable initially", state.canBeUsed())

        // Use the lifeline
        state = state.markAsUsed()
        assertFalse("Should not be usable after use", state.canBeUsed())
        assertTrue("Should be marked as used", state.isUsed)
    }

    @Test
    fun `managing multiple lifelines`() {
        // Given - Start with all lifelines available
        val lifelines = LifelineType.entries.map { LifelineState(it) }.toMutableList()

        // Verify all usable
        assertTrue("All should be usable initially", lifelines.all { it.canBeUsed() })

        // Use FIFTY_FIFTY
        lifelines[0] = lifelines[0].markAsUsed()
        assertFalse("FIFTY_FIFTY should not be usable", lifelines[0].canBeUsed())
        assertTrue("AUDIENCE_POLL should still be usable", lifelines[1].canBeUsed())
        assertTrue("AI_ASSISTANT should still be usable", lifelines[2].canBeUsed())

        // Use all remaining
        lifelines[1] = lifelines[1].markAsUsed()
        lifelines[2] = lifelines[2].markAsUsed()

        // Verify none usable
        assertFalse("None should be usable after all used", lifelines.any { it.canBeUsed() })
    }

    @Test
    fun `lifeline with restricted availability`() {
        // Given - Lifeline that is not available (e.g., premium feature)
        val restricted = LifelineState(
            type = LifelineType.AI_ASSISTANT,
            isUsed = false,
            isAvailable = false
        )

        // Then
        assertFalse("Restricted lifeline should not be usable", restricted.canBeUsed())

        // Even marking as used doesn't make it usable
        val afterMark = restricted.markAsUsed()
        assertFalse("Still should not be usable", afterMark.canBeUsed())
    }
}

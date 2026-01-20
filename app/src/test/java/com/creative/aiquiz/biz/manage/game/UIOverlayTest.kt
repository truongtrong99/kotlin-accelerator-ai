package com.creative.aiquiz.biz.manage.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for UIOverlay sealed class hierarchy.
 * Tests all overlay types and their properties.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class UIOverlayTest {

    // ========== None Tests ==========

    @Test
    fun `None is singleton object`() {
        // Given/When
        val none1 = UIOverlay.None
        val none2 = UIOverlay.None

        // Then
        assertTrue("None should be same instance", none1 === none2)
    }

    @Test
    fun `None is a UIOverlay subtype`() {
        // Given
        val overlay: UIOverlay = UIOverlay.None

        // Then
        assertTrue("None should be UIOverlay", overlay is UIOverlay)
        assertTrue("None should be UIOverlay.None", overlay is UIOverlay.None)
    }

    // ========== MoneyLadder Tests ==========

    @Test
    fun `MoneyLadder is singleton object`() {
        // Given/When
        val ladder1 = UIOverlay.MoneyLadder
        val ladder2 = UIOverlay.MoneyLadder

        // Then
        assertTrue("MoneyLadder should be same instance", ladder1 === ladder2)
    }

    @Test
    fun `MoneyLadder is a UIOverlay subtype`() {
        // Given
        val overlay: UIOverlay = UIOverlay.MoneyLadder

        // Then
        assertTrue("MoneyLadder should be UIOverlay", overlay is UIOverlay)
    }

    // ========== ConfirmWalkAway Tests ==========

    @Test
    fun `ConfirmWalkAway stores amount correctly`() {
        // Given
        val amount = 50000L

        // When
        val overlay = UIOverlay.ConfirmWalkAway(amount)

        // Then
        assertEquals("Amount should be stored", 50000L, overlay.amount)
    }

    @Test
    fun `ConfirmWalkAway handles zero amount`() {
        // When
        val overlay = UIOverlay.ConfirmWalkAway(0L)

        // Then
        assertEquals("Zero amount should be preserved", 0L, overlay.amount)
    }

    @Test
    fun `ConfirmWalkAway handles max amount`() {
        // When
        val overlay = UIOverlay.ConfirmWalkAway(1_000_000L)

        // Then
        assertEquals("Million amount should be preserved", 1_000_000L, overlay.amount)
    }

    @Test
    fun `ConfirmWalkAway equality is by value`() {
        // Given
        val overlay1 = UIOverlay.ConfirmWalkAway(50000L)
        val overlay2 = UIOverlay.ConfirmWalkAway(50000L)
        val overlay3 = UIOverlay.ConfirmWalkAway(100000L)

        // Then
        assertEquals("Same amount should be equal", overlay1, overlay2)
        assertNotEquals("Different amounts should not be equal", overlay1, overlay3)
    }

    // ========== ConfirmExitGame Tests ==========

    @Test
    fun `ConfirmExitGame stores guaranteed amount`() {
        // Given
        val amount = 32000L

        // When
        val overlay = UIOverlay.ConfirmExitGame(amount)

        // Then
        assertEquals("Guaranteed amount should be stored", 32000L, overlay.guaranteedAmount)
    }

    @Test
    fun `ConfirmExitGame handles zero guaranteed`() {
        // When
        val overlay = UIOverlay.ConfirmExitGame(0L)

        // Then
        assertEquals("Zero should be valid", 0L, overlay.guaranteedAmount)
    }

    @Test
    fun `ConfirmExitGame and ConfirmWalkAway are distinct`() {
        // Given
        val exitGame = UIOverlay.ConfirmExitGame(50000L)
        val walkAway = UIOverlay.ConfirmWalkAway(50000L)

        // Then
        assertNotEquals("Different types should not be equal", exitGame, walkAway)
        assertTrue("Should be ExitGame type", exitGame is UIOverlay.ConfirmExitGame)
        assertTrue("Should be WalkAway type", walkAway is UIOverlay.ConfirmWalkAway)
    }

    // ========== WatchAdPrompt Tests ==========

    @Test
    fun `WatchAdPrompt is singleton object`() {
        // Given/When
        val prompt1 = UIOverlay.WatchAdPrompt
        val prompt2 = UIOverlay.WatchAdPrompt

        // Then
        assertTrue("WatchAdPrompt should be same instance", prompt1 === prompt2)
    }

    @Test
    fun `WatchAdPrompt is distinct from None`() {
        // Given
        val prompt = UIOverlay.WatchAdPrompt
        val none = UIOverlay.None

        // Then
        assertNotEquals("WatchAdPrompt should not equal None", prompt, none)
    }

    // ========== Explanation Tests ==========

    @Test
    fun `Explanation stores isCorrect true`() {
        // When
        val overlay = UIOverlay.Explanation(isCorrect = true)

        // Then
        assertTrue("isCorrect should be true", overlay.isCorrect)
        assertNull("wrongAnswer should be null for correct", overlay.wrongAnswer)
    }

    @Test
    fun `Explanation stores isCorrect false with wrong answer`() {
        // When
        val overlay = UIOverlay.Explanation(
            isCorrect = false,
            wrongAnswer = "Paris"
        )

        // Then
        assertFalse("isCorrect should be false", overlay.isCorrect)
        assertEquals("Wrong answer should be stored", "Paris", overlay.wrongAnswer)
    }

    @Test
    fun `Explanation default wrongAnswer is null`() {
        // When
        val overlay = UIOverlay.Explanation(isCorrect = true)

        // Then
        assertNull("Default wrongAnswer should be null", overlay.wrongAnswer)
    }

    @Test
    fun `Explanation equality compares both fields`() {
        // Given
        val overlay1 = UIOverlay.Explanation(false, "A")
        val overlay2 = UIOverlay.Explanation(false, "A")
        val overlay3 = UIOverlay.Explanation(false, "B")
        val overlay4 = UIOverlay.Explanation(true, "A")

        // Then
        assertEquals("Same values should be equal", overlay1, overlay2)
        assertNotEquals("Different wrongAnswer should not be equal", overlay1, overlay3)
        assertNotEquals("Different isCorrect should not be equal", overlay1, overlay4)
    }

    // ========== AudiencePollResults Tests ==========

    @Test
    fun `AudiencePollResults stores results map`() {
        // Given
        val results = mapOf(
            "Paris" to 0.45f,
            "London" to 0.25f,
            "Berlin" to 0.20f,
            "Madrid" to 0.10f
        )

        // When
        val overlay = UIOverlay.AudiencePollResults(results)

        // Then
        assertEquals("Results should be stored", results, overlay.results)
        assertEquals("Paris should have 45%", 0.45f, overlay.results["Paris"])
    }

    @Test
    fun `AudiencePollResults handles empty map`() {
        // When
        val overlay = UIOverlay.AudiencePollResults(emptyMap())

        // Then
        assertTrue("Empty map should be preserved", overlay.results.isEmpty())
    }

    @Test
    fun `AudiencePollResults percentages can total to 1`() {
        // Given
        val results = mapOf(
            "A" to 0.25f,
            "B" to 0.25f,
            "C" to 0.25f,
            "D" to 0.25f
        )

        // When
        val overlay = UIOverlay.AudiencePollResults(results)
        val total = overlay.results.values.sum()

        // Then
        assertEquals("Total should be 1.0", 1.0f, total, 0.01f)
    }

    @Test
    fun `AudiencePollResults equality compares map contents`() {
        // Given
        val results1 = mapOf("A" to 0.5f, "B" to 0.5f)
        val results2 = mapOf("A" to 0.5f, "B" to 0.5f)
        val results3 = mapOf("A" to 0.6f, "B" to 0.4f)

        val overlay1 = UIOverlay.AudiencePollResults(results1)
        val overlay2 = UIOverlay.AudiencePollResults(results2)
        val overlay3 = UIOverlay.AudiencePollResults(results3)

        // Then
        assertEquals("Same results should be equal", overlay1, overlay2)
        assertNotEquals("Different results should not be equal", overlay1, overlay3)
    }

    // ========== AIAssistantHint Tests ==========

    @Test
    fun `AIAssistantHint stores all properties`() {
        // When
        val overlay = UIOverlay.AIAssistantHint(
            selectedAnswer = "Paris",
            hint = "Paris is the capital of France",
            confidence = 85
        )

        // Then
        assertEquals("Selected answer should be stored", "Paris", overlay.selectedAnswer)
        assertEquals("Hint should be stored", "Paris is the capital of France", overlay.hint)
        assertEquals("Confidence should be stored", 85, overlay.confidence)
    }

    @Test
    fun `AIAssistantHint handles low confidence`() {
        // When
        val overlay = UIOverlay.AIAssistantHint(
            selectedAnswer = "Maybe A",
            hint = "I'm not sure but...",
            confidence = 10
        )

        // Then
        assertEquals("Low confidence should be stored", 10, overlay.confidence)
    }

    @Test
    fun `AIAssistantHint handles high confidence`() {
        // When
        val overlay = UIOverlay.AIAssistantHint(
            selectedAnswer = "Definitely B",
            hint = "This is certain because...",
            confidence = 100
        )

        // Then
        assertEquals("Max confidence should be stored", 100, overlay.confidence)
    }

    @Test
    fun `AIAssistantHint handles empty hint`() {
        // When
        val overlay = UIOverlay.AIAssistantHint(
            selectedAnswer = "A",
            hint = "",
            confidence = 50
        )

        // Then
        assertEquals("Empty hint should be preserved", "", overlay.hint)
    }

    @Test
    fun `AIAssistantHint equality compares all fields`() {
        // Given
        val overlay1 = UIOverlay.AIAssistantHint("A", "hint", 50)
        val overlay2 = UIOverlay.AIAssistantHint("A", "hint", 50)
        val overlay3 = UIOverlay.AIAssistantHint("B", "hint", 50)
        val overlay4 = UIOverlay.AIAssistantHint("A", "different", 50)
        val overlay5 = UIOverlay.AIAssistantHint("A", "hint", 75)

        // Then
        assertEquals("Same values should be equal", overlay1, overlay2)
        assertNotEquals("Different answer should not be equal", overlay1, overlay3)
        assertNotEquals("Different hint should not be equal", overlay1, overlay4)
        assertNotEquals("Different confidence should not be equal", overlay1, overlay5)
    }

    // ========== Sealed Class Exhaustiveness Tests ==========

    @Test
    fun `when expression covers all UIOverlay types`() {
        // Given
        val overlays = listOf(
            UIOverlay.None,
            UIOverlay.MoneyLadder,
            UIOverlay.ConfirmWalkAway(1000L),
            UIOverlay.ConfirmExitGame(1000L),
            UIOverlay.WatchAdPrompt,
            UIOverlay.Explanation(true),
            UIOverlay.AudiencePollResults(emptyMap()),
            UIOverlay.AIAssistantHint("A", "hint", 50)
        )

        // When/Then - This compiles only if all cases are covered
        overlays.forEach { overlay ->
            val name = when (overlay) {
                is UIOverlay.None -> "none"
                is UIOverlay.MoneyLadder -> "ladder"
                is UIOverlay.ConfirmWalkAway -> "walk_away"
                is UIOverlay.ConfirmExitGame -> "exit"
                is UIOverlay.WatchAdPrompt -> "ad"
                is UIOverlay.Explanation -> "explanation"
                is UIOverlay.AudiencePollResults -> "poll"
                is UIOverlay.AIAssistantHint -> "ai"
            }
            assertTrue("Name should not be empty", name.isNotEmpty())
        }
    }

    @Test
    fun `all overlay types can be assigned to UIOverlay`() {
        // Given - Polymorphism test
        val overlays: List<UIOverlay> = listOf(
            UIOverlay.None,
            UIOverlay.MoneyLadder,
            UIOverlay.ConfirmWalkAway(1000L),
            UIOverlay.ConfirmExitGame(1000L),
            UIOverlay.WatchAdPrompt,
            UIOverlay.Explanation(true),
            UIOverlay.AudiencePollResults(emptyMap()),
            UIOverlay.AIAssistantHint("A", "hint", 50)
        )

        // Then
        assertEquals("Should have 8 overlay types", 8, overlays.size)
        overlays.forEach { overlay ->
            assertTrue("$overlay should be UIOverlay", overlay is UIOverlay)
        }
    }

    // ========== Hash Code Tests ==========

    @Test
    fun `data class overlays have consistent hashCode`() {
        // Given
        val overlay1 = UIOverlay.ConfirmWalkAway(50000L)
        val overlay2 = UIOverlay.ConfirmWalkAway(50000L)

        // Then
        assertEquals("Equal overlays should have same hashCode", overlay1.hashCode(), overlay2.hashCode())
    }

    @Test
    fun `object overlays have stable hashCode`() {
        // Given
        val hash1 = UIOverlay.None.hashCode()
        val hash2 = UIOverlay.None.hashCode()
        val hash3 = UIOverlay.MoneyLadder.hashCode()

        // Then
        assertEquals("Same object should have consistent hash", hash1, hash2)
        assertNotEquals("Different objects should likely have different hash", hash1, hash3)
    }
}

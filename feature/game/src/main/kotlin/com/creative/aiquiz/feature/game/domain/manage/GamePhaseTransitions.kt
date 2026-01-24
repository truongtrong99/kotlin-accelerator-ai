package com.creative.aiquiz.feature.game.domain.manage

import timber.log.Timber
import kotlin.reflect.KClass

object GamePhaseTransitions {

    private val validTransitions: Map<KClass<out GamePhase>, Set<KClass<out GamePhase>>> = mapOf(
        GamePhase.NotStarted::class to setOf(
            GamePhase.Loaded::class
        ),
        GamePhase.Loaded::class to setOf(
            GamePhase.Playing::class,
            GamePhase.NotStarted::class  // Reset/cancel
        ),
        GamePhase.Playing::class to setOf(
            GamePhase.Answered::class,
            GamePhase.Victory::class     // Walk away
        ),
        GamePhase.Answered::class to setOf(
            GamePhase.Answered::class,   // PENDING -> REVEALED reveal state change
            GamePhase.Playing::class,    // Next question
            GamePhase.GameOver::class,   // Wrong answer, no ads
            GamePhase.Victory::class     // Won or walked away
        ),
        GamePhase.GameOver::class to setOf(
            GamePhase.NotStarted::class  // Restart
        ),
        GamePhase.Victory::class to setOf(
            GamePhase.NotStarted::class
        )
    )

    fun isValid(from: GamePhase, to: GamePhase): Boolean {
        val allowed = validTransitions[from::class]?.contains(to::class) == true
        if (!allowed) {
            Timber.e(
                "Invalid GamePhase transition: %s -> %s",
                from::class.simpleName,
                to::class.simpleName
            )
        }
        return allowed
    }

    fun validate(from: GamePhase, to: GamePhase) {
        require(isValid(from, to)) {
            "Invalid transition: ${from::class.simpleName} -> ${to::class.simpleName}"
        }
    }
}

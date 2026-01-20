package com.creative.aiquiz.biz.manage.game

import timber.log.Timber
import kotlin.reflect.KClass

/**
 * Validates state machine transitions for [GamePhase].
 * Prevents invalid state jumps by enforcing the allowed transition graph.
 *
 * ## Transition Graph
 * ```
 * NotStarted ──[load]──► Loaded ──[start]──► Playing
 *      ▲                    │                   │ \
 *      │                [reset]            [answer] [walkAway]
 *      │                    │                   ▼      \
 *      │                    ▼               Answered    ▼
 *      │              NotStarted           /   │   \ Victory
 *      │                                 /     │     \  │
 *      └──────────────────────────────┘       │      └──│
 *                                        [next]  [wrong] │
 *                                           │       ▼    │
 *                                       Playing  GameOver │
 *                                           ▲───────────┘ [reset]
 * ```
 *
 * ## Performance Note
 * Uses Kotlin reflection (::class) for type-based validation.
 * The transition map is initialized once at class load and lookups are O(1).
 * For high-frequency calls, consider caching or direct type checks.
 */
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
            GamePhase.NotStarted::class  // Restart
        )
    )

    /**
     * Validates if transition from [from] to [to] is allowed.
     * @return true if transition is valid, false otherwise
     */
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

    /**
     * Validates transition and throws [IllegalArgumentException] if invalid.
     * Use for require() patterns to fail fast on invalid transitions.
     * @throws IllegalArgumentException if transition is not allowed
     */
    fun validate(from: GamePhase, to: GamePhase) {
        require(isValid(from, to)) {
            "Invalid transition: ${from::class.simpleName} -> ${to::class.simpleName}"
        }
    }
}

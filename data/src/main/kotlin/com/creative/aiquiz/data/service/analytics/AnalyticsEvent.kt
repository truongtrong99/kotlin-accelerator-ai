package com.creative.aiquiz.data.service.analytics

object AnalyticsEvent {
    // Game events
    const val GAME_STARTED = "game_started"
    const val GAME_COMPLETED = "game_completed"
    const val ANSWER_SUBMITTED = "answer_submitted"
    const val QUESTION_TIMEOUT = "question_timeout"

    // Lifeline events
    const val LIFELINE_USED = "lifeline_used"

    // User events
    const val SIGN_IN = "sign_in"
    const val SIGN_UP = "sign_up"
    const val SIGN_OUT = "sign_out"

    // Param keys
    object Param {
        const val QUESTION_INDEX = "question_index"
        const val IS_CORRECT = "is_correct"
        const val MONEY_EARNED = "money_earned"
        const val LIFELINE_TYPE = "lifeline_type"
        const val DIFFICULTY = "difficulty"
        const val TIME_REMAINING_MS = "time_remaining_ms"
        const val TOTAL_QUESTIONS = "total_questions"
        const val AUTH_PROVIDER = "auth_provider"
    }

    // User properties
    object UserProperty {
        const val PLAYER_LEVEL = "player_level"
        const val PLAYER_RANK = "player_rank"
    }
}

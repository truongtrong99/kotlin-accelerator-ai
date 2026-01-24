package com.creative.aiquiz.data.local

import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

data class UserProfileLocal(
    val name: String,
    val level: Long,
    val currentExp: Long,
    val totalGamesPlayed: Long,
    val totalQuestionCount: Long,
    val totalMoneyWon: Long,
    val avatarUrl: String
) {
    companion object Companion {
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_USER_LEVEL = longPreferencesKey("user_level")
        val KEY_USER_CURRENT_EXP = longPreferencesKey("user_current_exp")
        val KEY_TOTAL_GAME_PLAYED = longPreferencesKey("total_game_played")
        val KEY_TOTAL_QUESTION_COUNT = longPreferencesKey("total_question_count")
        val KEY_TOTAL_MONEY_WON = longPreferencesKey("total_money_won")
        val KEY_AVATAR_URL = stringPreferencesKey("avatar_url")
    }
}

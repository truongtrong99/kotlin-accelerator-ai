package com.creative.kta.data.local

import android.content.Context
import timber.log.Timber
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.creative.kta.core.config.LevelConfig
import com.creative.kta.core.dispatchers.QzDispatchers
import com.creative.kta.domain.local.LocalDataManager
import com.creative.kta.domain.local.UserProfileLocal
import com.creative.kta.domain.local.UserSettingLocal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quiz_local_preferences")

class LocalDataStoreManagerImpl(
    private val context: Context,
    private val dispatchers: QzDispatchers
) : LocalDataManager {

    companion object {
        const val TAG = "LocalDataStoreManagerImpl"
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        private val KEY_MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        private val KEY_NOTIFICATION_ENABLED = booleanPreferencesKey("notification_enabled")
        private val KEY_NOTIFICATION_HOUR = intPreferencesKey("notification_hour")
        private val KEY_NOTIFICATION_MINUTE = intPreferencesKey("notification_minute")
        private val KEY_HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_LEVEL = longPreferencesKey("user_level")
        private val KEY_USER_CURRENT_EXP = longPreferencesKey("user_current_exp")
        private val KEY_TOTAL_GAME_PLAYED = longPreferencesKey("total_game_played")
        private val KEY_TOTAL_QUESTION_COUNT = longPreferencesKey("total_question_count")
        private val KEY_TOTAL_MONEY_WON = longPreferencesKey("total_money_won")
        private val KEY_AVATAR_URL = stringPreferencesKey("avatar_url")
    }

    override val onboardingCompleted: Flow<Boolean>
        get() = context.dataStore.data.map { pref ->
            pref[KEY_ONBOARDING_COMPLETED] ?: false
        }

    override val userSetting: Flow<UserSettingLocal>
        get() = context.dataStore.data.map { pref ->
            UserSettingLocal(
                soundEnabled = pref[KEY_SOUND_ENABLED] ?: true,
                musicEnabled = pref[KEY_MUSIC_ENABLED] ?: true,
                notificationEnabled = pref[KEY_NOTIFICATION_ENABLED] ?: true,
                notificationHour = pref[KEY_NOTIFICATION_HOUR]
                    ?: UserSettingLocal.DEFAULT_NOTIFICATION_HOUR,
                notificationMinute = pref[KEY_NOTIFICATION_MINUTE]
                    ?: UserSettingLocal.DEFAULT_NOTIFICATION_MINUTE,
                hapticEnabled = pref[KEY_HAPTIC_ENABLED] ?: true
            )
        }

    override val userProfile: Flow<UserProfileLocal>
        get() = context.dataStore.data.map { pref ->
            UserProfileLocal(
                name = pref[KEY_USER_NAME] ?: "0XFF",
                level = pref[KEY_USER_LEVEL] ?: 1L,
                currentExp = pref[KEY_USER_CURRENT_EXP] ?: 0L,
                totalGamesPlayed = pref[KEY_TOTAL_GAME_PLAYED] ?: 0L,
                totalQuestionCount = pref[KEY_TOTAL_QUESTION_COUNT] ?: 0L,
                totalMoneyWon = pref[KEY_TOTAL_MONEY_WON] ?: 0L,
                avatarUrl = pref[KEY_AVATAR_URL].orEmpty()
            )
        }

    override suspend fun addGameStats(moneyWon: Long, questionCount: Long): Result<Boolean> = withContext(dispatchers.io) {
        Timber.tag(TAG).d("Adding game stats: moneyWon=$moneyWon, questionCount=$questionCount")
        runCatching {
            context.dataStore.edit { preferences ->
                val currentGamesPlayed = preferences[KEY_TOTAL_GAME_PLAYED] ?: 0L
                val currentTotalMoney = preferences[KEY_TOTAL_MONEY_WON] ?: 0L
                val currentQuestionCount = preferences[KEY_TOTAL_QUESTION_COUNT] ?: 0L

                preferences[KEY_TOTAL_GAME_PLAYED] = currentGamesPlayed + 1
                preferences[KEY_TOTAL_MONEY_WON] = currentTotalMoney + moneyWon
                preferences[KEY_TOTAL_QUESTION_COUNT] = currentQuestionCount + questionCount

                var currentLevel = preferences[KEY_USER_LEVEL] ?: 1L
                var currentExp = (preferences[KEY_USER_CURRENT_EXP] ?: 0L) + moneyWon

                while (currentLevel < LevelConfig.MAX_LEVEL) {
                    val expForNextLevel = LevelConfig.getExpRequiredForLevel(currentLevel)
                    if (currentExp >= expForNextLevel) {
                        currentExp -= expForNextLevel
                        currentLevel++
                        Timber.tag(TAG).d("Level up! New level: $currentLevel, remaining exp: $currentExp")
                    } else {
                        break
                    }
                }

                preferences[KEY_USER_LEVEL] = currentLevel
                preferences[KEY_USER_CURRENT_EXP] = currentExp
            }.let { true }
        }
    }

    override suspend fun saveUserProfile(profile: UserProfileLocal) = withContext(dispatchers.io) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USER_NAME] = profile.name
            preferences[KEY_USER_LEVEL] = profile.level
            preferences[KEY_USER_CURRENT_EXP] = profile.currentExp
            preferences[KEY_TOTAL_GAME_PLAYED] = profile.totalGamesPlayed
            preferences[KEY_TOTAL_QUESTION_COUNT] = profile.totalQuestionCount
            preferences[KEY_TOTAL_MONEY_WON] = profile.totalMoneyWon
            preferences[KEY_AVATAR_URL] = profile.avatarUrl
        }
        Timber.tag(TAG).d("Saving user profile: $profile")
    }

    override suspend fun updateDisplayInfo(name: String, avatarUrl: String) = withContext(dispatchers.io) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USER_NAME] = name
            preferences[KEY_AVATAR_URL] = avatarUrl
        }
        Timber.tag(TAG).d("Updated display info: name=$name, avatarUrl=$avatarUrl")
    }

    override suspend fun clearUserProfile() = withContext(dispatchers.io) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USER_NAME] = "0XFF"
            preferences[KEY_USER_LEVEL] = 1L
            preferences[KEY_USER_CURRENT_EXP] = 0L
            preferences[KEY_TOTAL_GAME_PLAYED] = 0L
            preferences[KEY_TOTAL_QUESTION_COUNT] = 0L
            preferences[KEY_TOTAL_MONEY_WON] = 0L
            preferences[KEY_AVATAR_URL] = ""
        }
        Timber.tag(TAG).d("clearUserProfile: Reset to guest defaults")
    }

    override suspend fun saveUserSetting(setting: UserSettingLocal) = withContext(dispatchers.io) {
        context.dataStore.edit { preferences ->
            preferences[KEY_SOUND_ENABLED] = setting.soundEnabled
            preferences[KEY_MUSIC_ENABLED] = setting.musicEnabled
            preferences[KEY_NOTIFICATION_ENABLED] = setting.notificationEnabled
            preferences[KEY_NOTIFICATION_HOUR] = setting.notificationHour
            preferences[KEY_NOTIFICATION_MINUTE] = setting.notificationMinute
            preferences[KEY_HAPTIC_ENABLED] = setting.hapticEnabled
        }
        Timber.tag(TAG).d("Saving user setting: $setting")
    }

    override suspend fun setOnboardingCompleted() {
        Timber.tag(TAG).d("Setting onboarding completed")
        context.dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = true
        }
    }
}

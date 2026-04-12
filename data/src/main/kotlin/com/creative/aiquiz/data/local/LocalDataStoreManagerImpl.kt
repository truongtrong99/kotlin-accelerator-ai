package com.creative.aiquiz.data.local

import android.content.Context
import timber.log.Timber
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.core.config.LevelConfig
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
    }

    override val onboardingCompleted: Flow<Boolean>
        get() = context.dataStore.data.map { pref ->
            pref[KEY_ONBOARDING_COMPLETED] ?: false
        }

    override val userSetting: Flow<UserSettingLocal>
        get() = context.dataStore.data.map { pref ->
            UserSettingLocal(
                soundEnabled = pref[UserSettingLocal.KEY_SOUND_ENABLED] ?: true,
                musicEnabled = pref[UserSettingLocal.KEY_MUSIC_ENABLED] ?: true,
                notificationEnabled = pref[UserSettingLocal.KEY_NOTIFICATION_ENABLED] ?: true,
                notificationHour = pref[UserSettingLocal.KEY_NOTIFICATION_HOUR]
                    ?: UserSettingLocal.DEFAULT_NOTIFICATION_HOUR,
                notificationMinute = pref[UserSettingLocal.KEY_NOTIFICATION_MINUTE]
                    ?: UserSettingLocal.DEFAULT_NOTIFICATION_MINUTE,
                hapticEnabled = pref[UserSettingLocal.KEY_HAPTIC_ENABLED] ?: true
            )
        }

    override val userProfile: Flow<UserProfileLocal>
        get() = context.dataStore.data.map { pref ->
            UserProfileLocal(
                name = pref[UserProfileLocal.KEY_USER_NAME] ?: "0XFF",
                level = pref[UserProfileLocal.KEY_USER_LEVEL] ?: 1L,
                currentExp = pref[UserProfileLocal.KEY_USER_CURRENT_EXP] ?: 0L,
                totalGamesPlayed = pref[UserProfileLocal.KEY_TOTAL_GAME_PLAYED] ?: 0L,
                totalQuestionCount = pref[UserProfileLocal.KEY_TOTAL_QUESTION_COUNT] ?: 0L,
                totalMoneyWon = pref[UserProfileLocal.KEY_TOTAL_MONEY_WON] ?: 0L,
                avatarUrl = pref[UserProfileLocal.KEY_AVATAR_URL].orEmpty()
            )
        }

    override suspend fun addGameStats(moneyWon: Long, questionCount: Long): Result<Boolean> = withContext(dispatchers.io) {
        Timber.tag(TAG).d("Adding game stats: moneyWon=$moneyWon, questionCount=$questionCount")
        runCatching {
            context.dataStore.edit { preferences ->
                val currentGamesPlayed = preferences[UserProfileLocal.KEY_TOTAL_GAME_PLAYED] ?: 0L
                val currentTotalMoney = preferences[UserProfileLocal.KEY_TOTAL_MONEY_WON] ?: 0L
                val currentQuestionCount = preferences[UserProfileLocal.KEY_TOTAL_QUESTION_COUNT] ?: 0L

                preferences[UserProfileLocal.KEY_TOTAL_GAME_PLAYED] = currentGamesPlayed + 1
                preferences[UserProfileLocal.KEY_TOTAL_MONEY_WON] = currentTotalMoney + moneyWon
                preferences[UserProfileLocal.KEY_TOTAL_QUESTION_COUNT] = currentQuestionCount + questionCount

                var currentLevel = preferences[UserProfileLocal.KEY_USER_LEVEL] ?: 1L
                var currentExp = (preferences[UserProfileLocal.KEY_USER_CURRENT_EXP] ?: 0L) + moneyWon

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

                preferences[UserProfileLocal.KEY_USER_LEVEL] = currentLevel
                preferences[UserProfileLocal.KEY_USER_CURRENT_EXP] = currentExp
            }.let { true }
        }
    }

    override suspend fun saveUserProfile(profile: UserProfileLocal) = withContext(dispatchers.io) {
        context.dataStore.edit { preferences ->
            preferences[UserProfileLocal.KEY_USER_NAME] = profile.name
            preferences[UserProfileLocal.KEY_USER_LEVEL] = profile.level
            preferences[UserProfileLocal.KEY_USER_CURRENT_EXP] = profile.currentExp
            preferences[UserProfileLocal.KEY_TOTAL_GAME_PLAYED] = profile.totalGamesPlayed
            preferences[UserProfileLocal.KEY_TOTAL_QUESTION_COUNT] = profile.totalQuestionCount
            preferences[UserProfileLocal.KEY_TOTAL_MONEY_WON] = profile.totalMoneyWon
            preferences[UserProfileLocal.KEY_AVATAR_URL] = profile.avatarUrl
        }
        Timber.tag(TAG).d("Saving user profile: $profile")
    }

    override suspend fun updateDisplayInfo(name: String, avatarUrl: String) = withContext(dispatchers.io) {
        context.dataStore.edit { preferences ->
            preferences[UserProfileLocal.KEY_USER_NAME] = name
            preferences[UserProfileLocal.KEY_AVATAR_URL] = avatarUrl
        }
        Timber.tag(TAG).d("Updated display info: name=$name, avatarUrl=$avatarUrl")
    }

    override suspend fun clearUserProfile() = withContext(dispatchers.io) {
        context.dataStore.edit { preferences ->
            preferences[UserProfileLocal.KEY_USER_NAME] = "0XFF"
            preferences[UserProfileLocal.KEY_USER_LEVEL] = 1L
            preferences[UserProfileLocal.KEY_USER_CURRENT_EXP] = 0L
            preferences[UserProfileLocal.KEY_TOTAL_GAME_PLAYED] = 0L
            preferences[UserProfileLocal.KEY_TOTAL_QUESTION_COUNT] = 0L
            preferences[UserProfileLocal.KEY_TOTAL_MONEY_WON] = 0L
            preferences[UserProfileLocal.KEY_AVATAR_URL] = ""
        }
        Timber.tag(TAG).d("clearUserProfile: Reset to guest defaults")
    }

    override suspend fun saveUserSetting(setting: UserSettingLocal) = withContext(dispatchers.io) {
        context.dataStore.edit { preferences ->
            preferences[UserSettingLocal.KEY_SOUND_ENABLED] = setting.soundEnabled
            preferences[UserSettingLocal.KEY_MUSIC_ENABLED] = setting.musicEnabled
            preferences[UserSettingLocal.KEY_NOTIFICATION_ENABLED] = setting.notificationEnabled
            preferences[UserSettingLocal.KEY_NOTIFICATION_HOUR] = setting.notificationHour
            preferences[UserSettingLocal.KEY_NOTIFICATION_MINUTE] = setting.notificationMinute
            preferences[UserSettingLocal.KEY_HAPTIC_ENABLED] = setting.hapticEnabled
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

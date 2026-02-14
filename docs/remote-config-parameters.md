# Firebase Remote Config - Parameter Reference

**Date**: February 12, 2026 | **Status**: Production Ready, Verified with Gemini Integration
**Purpose**: Central reference for all Remote Config keys, types, defaults, and usage patterns

---

## Overview

Firebase Remote Config enables server-side configuration of app behavior without requiring app updates. All parameters have sensible defaults defined in `data/src/main/res/xml/remote_config_defaults.xml`.

---

## Feature Flags

| Key | Type | Default | Purpose | Impact |
|-----|------|---------|---------|--------|
| `feature_ai_hints` | Boolean | `true` | Enable/disable AI Assistant lifeline | Disables Gemini hint service, falls back to local hints |
| `feature_leaderboard` | Boolean | `true` | Enable/disable leaderboard display | Hides leaderboard tab on menu |
| `feature_audio` | Boolean | `true` | Enable/disable sound effects & music | Silent game experience |

---

## Game Configuration

| Key | Type | Default | Purpose | Usage | Range |
|-----|------|---------|---------|-------|-------|
| `timer_duration_seconds` | Integer | `60` | Question countdown duration | GameViewModel reads at game start | 10-300s |
| `max_questions_per_game` | Integer | `5` | Questions per game | GameManager.loadNewGame() | 1-20 |
| `watch_ad_count` | Integer | `3` | Continue-game ad frequency | LifelineHelper after 3rd loss | 1-10 |

**Implementation**:
```kotlin
// In GameViewModel
val timerSeconds = remoteConfigManager.getInt(
    RemoteConfigKey.TIMER_DURATION_SECONDS,
    60
)
```

---

## Gemini AI Configuration (Feb 6, 2026)

Controls AI hint generation parameters dynamically. These are fetched by `GeminiHintProvider` at runtime.

| Key | Type | Default | Purpose | Usage | Valid Range |
|-----|------|---------|---------|-------|------------|
| `gemini_base_url` | String | `https://generativelanguage.googleapis.com/v1beta/models` | API endpoint | GeminiHintProvider.generateHint() | Any valid HTTPS URL |
| `gemini_max_retries` | Integer | `3` | Retry count on transient failures | Retry logic in GeminiHintProvider | 1-10 |
| `gemini_model` | String | `gemini-2.0-flash` | Model identifier | Passed to Gemini API | Valid model slug |
| `gemini_temperature` | Double | `0.7` | Sampling temperature (creativity) | Passed to Gemini API | 0.0-1.0 |
| `gemini_max_output_tokens` | Integer | `150` | Max response length | Passed to Gemini API | 50-2000 |
| `gemini_top_p` | Double | `0.95` | Nucleus sampling cutoff | Passed to Gemini API | 0.0-1.0 |

**Implementation**:
```kotlin
// In GeminiHintProvider
override suspend fun generateHint(
    question: String,
    options: List<String>,
    correctAnswer: String
): String {
    val config = GeminiConfig(
        baseUrl = remoteConfigManager.getString(RemoteConfigKey.GEMINI_BASE_URL, ...),
        maxRetries = remoteConfigManager.getInt(RemoteConfigKey.GEMINI_MAX_RETRIES, ...),
        model = remoteConfigManager.getString(RemoteConfigKey.GEMINI_MODEL, ...),
        temperature = remoteConfigManager.getDouble(RemoteConfigKey.GEMINI_TEMPERATURE, ...),
        maxOutputTokens = remoteConfigManager.getInt(RemoteConfigKey.GEMINI_MAX_OUTPUT_TOKENS, ...),
        topP = remoteConfigManager.getDouble(RemoteConfigKey.GEMINI_TOP_P, ...)
    )
    return geminiClient.generateHint(question, options, correctAnswer, config)
}
```

**Use Cases**:
- **Adjust creativity**: Increase `temperature` for more diverse hints, decrease for deterministic
- **Reduce API cost**: Lower `max_output_tokens` from 150 to 100
- **Faster responses**: Use "gemini-2.0-flash-lite" for mobile-optimized model
- **Kill switch**: Set `feature_ai_hints` to `false` if API quota exceeded
- **Regional tuning**: Different models/temperatures per region

---

## App Configuration

| Key | Type | Default | Purpose | Usage |
|-----|------|---------|---------|-------|
| `minimum_app_version` | String | `1.0.0` | Minimum version for app functionality | SplashViewModel checks on startup |
| `force_update_message` | String | `(empty)` | Custom message if update required | Shows dialog before blocking |

**Implementation**:
```kotlin
// In SplashViewModel
val minVersion = remoteConfigManager.getString(RemoteConfigKey.MINIMUM_APP_VERSION, "1.0.0")
val currentVersion = BuildConfig.VERSION_NAME
if (versionComparator.isLess(currentVersion, minVersion)) {
    val message = remoteConfigManager.getString(RemoteConfigKey.FORCE_UPDATE_MESSAGE, "Please update")
    showUpdateDialog(message)
}
```

---

## Testing & Validation

### Unit Testing Remote Config Usage

```kotlin
@Test
fun `GeminiHintProvider uses Remote Config temperature`() = runTest {
    val mockRemoteConfig = mockk<RemoteConfigManager> {
        coEvery { getDouble(RemoteConfigKey.GEMINI_TEMPERATURE, any()) } returns 0.3
    }
    val provider = GeminiHintProvider(mockGeminiClient, mockRemoteConfig)

    // Generate hint
    provider.generateHint("What?", listOf("A", "B"), "A")

    // Verify API was called with Remote Config value
    verify {
        mockGeminiClient.generateHint(
            any(), any(), any(),
            match { it.temperature == 0.3 }
        )
    }
}
```

### Firebase Console Testing

1. **Create experiment in Firebase Console**:
   - Go to Remote Config → Create campaign
   - Select "Experiment" type
   - Set user percentage (e.g., 10% of users)
   - Configure parameter values

2. **Test locally with debug device**:
   ```bash
   adb shell setprop debug.firebase.analytics.app com.creative.aiquiz
   ```

3. **Fetch and cache validation**:
   - FirebaseRemoteConfig caches values for 12 hours by default
   - Debug builds fetch fresh values every 5 minutes
   - Call `refresh()` manually to force update

---

## Best Practices

### Configuration Management
- **Always provide defaults**: Defaults in XML ensure graceful degradation
- **Use enum constants**: `RemoteConfigKey` object prevents typos
- **Type safety**: Use typed getters (`getString`, `getInt`, `getDouble`, `getBoolean`)
- **Sensible defaults**: Defaults match hardcoded values before Remote Config

### Deployment Safety
- **A/B test risky changes**: Use experiments to validate before rollout
- **Monitor metrics**: Track completion rates, AI hint usage before/after config changes
- **Gradual rollout**: Increase percentage over days for new configurations
- **Quick rollback**: Revert to previous values via console (no app update needed)

### Analytics Integration
```kotlin
// Track Remote Config changes for debugging
Timber.d("Loaded Remote Config: temperature=${config.temperature}, model=${config.model}")

// In AnalyticsManager (if needed)
analyticsManager.logEvent(
    AnalyticsEvent.AI_CONFIG_LOADED,
    mapOf("model" to config.model, "temperature" to config.temperature.toString())
)
```

---

## Default Values XML

**File**: `data/src/main/res/xml/remote_config_defaults.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<defaultsMap>
    <!-- Feature flags -->
    <entry>
        <key>feature_ai_hints</key>
        <value>true</value>
    </entry>
    <entry>
        <key>feature_leaderboard</key>
        <value>true</value>
    </entry>
    <entry>
        <key>feature_audio</key>
        <value>true</value>
    </entry>

    <!-- Game config -->
    <entry>
        <key>timer_duration_seconds</key>
        <value>60</value>
    </entry>
    <entry>
        <key>max_questions_per_game</key>
        <value>5</value>
    </entry>
    <entry>
        <key>watch_ad_count</key>
        <value>3</value>
    </entry>

    <!-- Gemini config (Feb 6, 2026) -->
    <entry>
        <key>gemini_base_url</key>
        <value>https://generativelanguage.googleapis.com/v1beta/models</value>
    </entry>
    <entry>
        <key>gemini_max_retries</key>
        <value>3</value>
    </entry>
    <entry>
        <key>gemini_model</key>
        <value>gemini-2.0-flash</value>
    </entry>
    <entry>
        <key>gemini_temperature</key>
        <value>0.7</value>
    </entry>
    <entry>
        <key>gemini_max_output_tokens</key>
        <value>150</value>
    </entry>
    <entry>
        <key>gemini_top_p</key>
        <value>0.95</value>
    </entry>

    <!-- App config -->
    <entry>
        <key>minimum_app_version</key>
        <value>1.0.0</value>
    </entry>
    <entry>
        <key>force_update_message</key>
        <value></value>
    </entry>
</defaultsMap>
```

---

## Implementation Checklist

- [x] RemoteConfigManager interface defined
- [x] FirebaseRemoteConfigManager implementation
- [x] RemoteConfigKey enum with all parameters
- [x] Default values in XML
- [x] GeminiHintProvider integrated with Remote Config
- [x] Unit tests (14+ test cases)
- [x] Error handling & graceful degradation
- [x] Timber logging for config loads
- [x] Documentation (this guide)

---

## Future Enhancements

- [ ] Real-time parameter updates (Firebase listener pattern)
- [ ] A/B testing experiments dashboard
- [ ] Per-region configuration via geolocation
- [ ] Dynamic prompt templates via Remote Config
- [ ] Feature gate dashboard (enable/disable via console)

---

**See Also**: [System Architecture](system-architecture.md) → Section 2.2.2 (AI Hint Service) | [Code Standards](code-standards.md) → Section 8.5 (Firebase Remote Config Patterns)

# Millionaire AI Quiz - Code Standards & Conventions

**Last Updated**: March 1, 2026 | **Status**: Gemini + WorkManager Charging Sync + ScopeQualifier Complete
**Scope**: 11 Gradle modules, 272 Kotlin files, 27.5K LOC | **Architecture**: Modular MVVM + Clean | **Pattern**: Dual FSM | **DI**: Koin 4.1.1 | **AI**: Gemini 2.0 | **Sync**: WorkManager

---

## 1. Core Principles

**YANGI** - No unnecessary features (current requirements only)
**KISS** - Clarity over cleverness (max nesting: 3 levels, use early returns)
**DRY** - Extract common logic to utils/components

**Quality**: No syntax errors | Functionality first | Error handling required | Timber logging in biz layer | Design for DI/mocking

---

## 2. Naming Conventions

### 2.1 Multi-Module Packages

| Module | Package Structure | Example |
|--------|-------------------|---------|
| **app** | `com.creative.aiquiz` | LauncherActivity, App, AppNavHost |
| **core** | `com.creative.aiquiz.core.*` | di, navigation, dispatchers, usecase, util |
| **data** | `com.creative.aiquiz.data.*` | repository, datasource, model |
| **domain** | `com.creative.aiquiz.domain.*` | manager, service, model |
| **theme** | `com.creative.aiquiz.theme.*` | color, type, dimens |
| **ui-components** | `com.creative.aiquiz.component.*` | button, avatar, card, effect |
| **feature/game** | `com.creative.aiquiz.feature.game.*` | screen, domain, dialog, navigation, di |

### 2.2 Files & Naming

| Category | Convention | Examples |
|----------|-----------|----------|
| **Kotlin Files** | PascalCase | `GameManagerImpl.kt`, `QzdsGameButton.kt` |
| **Variables** | camelCase | `currentQuestion`, `selectedAnswer` |
| **Constants** | UPPER_SNAKE_CASE | `MAX_LIFELINES = 3`, `TIMER_TICK_MS = 16` |

### 2.2 Component Naming (Qzds = Quiz Design System)

**Pattern**: `Qzds` + Feature + Type

- Buttons: `QzdsGameButton`, `QzdsActionButton`
- Avatars: `QzdsAvatar`, `QzdsAvatarLevel`
- Text: `QzdsAnimatedText`, `QzdsMoneyCounter`
- Effects: `QzdsGlitchEffect`, `QzdsSyncIndicator`
- All in `ui/component/` directory

### 2.3 Classes & Interfaces

| Type | Pattern | Example |
|------|---------|---------|
| **Interface** | FeatureName | `GameManager`, `UserManager` |
| **Implementation** | FeatureNameImpl or Specific | `GameManagerImpl`, `DefaultLifelineHelper` |
| **ViewModel** | [Feature]ViewModel | `GameViewModel`, `MenuViewModel` |
| **Route** | [Feature]Route | `GameRoute`, `MenuRoute` |

---

## 3. Kotlin Code Style

### 3.1 Feature Module Structure

Each feature module (e.g., feature/game) should follow:

```
feature/game/src/main/kotlin/com/creative/aiquiz/feature/game/
├── screen/                    # Routes & Screens
│   ├── GameRoute.kt          # Integration layer (creates ViewModel)
│   ├── GameScreen.kt         # UI rendering (pure composables)
│   └── GameViewModel.kt      # State management
├── domain/                    # Feature business logic
│   ├── manage/GameManagerImpl.kt
│   ├── lifeline/LifelineHelper.kt
│   └── util/GameTimer.kt
├── dialog/                    # Dialog state + content
│   ├── GameDialog.kt         # Sealed interface
│   └── content/              # Dialog content implementations
├── navigation/              # Feature route registration
│   └── GameNavigationProvider.kt
├── di/                      # DI setup
│   └── GameFeatureInitializer.kt
└── test/                    # Feature tests
```

### 3.2 Feature Module DI Pattern

```kotlin
// di/GameFeatureInitializer.kt
class GameFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(
        module {
            single { GameManagerImpl(get(), get()) }
            viewModel { GameViewModel(get()) }
            // Feature-specific bindings
        }
    )
}

// navigation/GameNavigationProvider.kt
class GameNavigationProvider : FeatureNavigationProvider {
    override val featureNavigationRegistrar = GameNavigationRegistrar()
}
```

### 3.3 File Organization

```kotlin
// 1. Package + imports (organized by group)
package com.creative.aiquiz.feature.game.screen

import com.creative.aiquiz.core.*
import com.creative.aiquiz.domain.*
import androidx.compose.runtime.*

// 2. Constants
private const val MAX_ATTEMPTS = 3

// 3. Route composable (creates ViewModel)
@Composable
fun GameRoute(navController: NavController) { ... }

// 4. Screen composable (pure UI)
@Composable
fun GameScreen(uiState: GameScreenUiState) { ... }
```

### 3.4 Class Structure Best Practices

1. **Constructor injection only** - All dependencies via constructor (no field injection)
2. **Private backing fields** - Use underscore prefix: `_uiState`, expose immutable `val uiState`
3. **Early returns** - Fail fast, max 3 nesting levels
4. **Named constants** - No magic numbers; use `const val` or object constants
5. **Sealed classes** - For state to prevent invalid transitions
6. **Interface-based** - All managers/services have interface + impl for testability

---

## 4. State Management Patterns (Dual FSM)

### 4.1 GamePhase (Core Game Logic - 5 States)

Controls actual game progression:

```kotlin
sealed class GamePhase {
    data object NotStarted : GamePhase()
    data object Loaded : GamePhase()
    data object Playing : GamePhase()
    data class Answered(val wasCorrect: Boolean) : GamePhase()
    data object GameOver : GamePhase()
}
```

**Usage**: Changes ~5 times per game, represents actual game state.

### 4.2 UIOverlay (Presentation Layer - 7 States)

Controls modal presentations independently:

```kotlin
sealed class UIOverlay {
    data object None : UIOverlay()
    data object Preparing : UIOverlay()
    data object ShowingQuestion : UIOverlay()
    data class LifelineActive(val type: LifelineType) : UIOverlay()
    data object ShowingAnswer : UIOverlay()
    data object ExplainCorrectAnswer : UIOverlay()
    data object ExplainWrongAnswer : UIOverlay()
}
```

**Usage**: Changes ~10-15 times per game, independent of game phase.

### 4.3 StateFlow Separation by Update Frequency

| StateFlow | Updates/Game | Purpose | Update Trigger |
|-----------|---------|---------|--------|
| **gamePhase** | ~5 | Core progression | Answer validated |
| **uiOverlay** | ~10-15 | Modal state | UI interaction |
| **sessionData** | ~20 | Player stats | Money updated |
| **timerData** | ~60/sec | 16ms ticks | Timer callback |

**Key Pattern**: Never modify GamePhase from UI; always coordinate via GameOrchestrator.

---

## 5. Error Handling

### 5.1 Precondition Checks

```kotlin
// Use require() for logic errors
require(gameSession.isInitialized()) { "Session not initialized" }

// Use check() for state violations
check(gamePhase is Playing) { "Cannot answer while not playing" }
```

### 5.2 Try-Catch in Business Logic

```kotlin
fun loadNewGame(): Result<GameState> = try {
    val questions = questionRepository.fetchRandomQuestions(5, 5, 5)
    Result.Success(GameState.fromQuestions(questions))
} catch (e: Exception) {
    Timber.e(e, "Failed to load game")
    Result.Error(e.message ?: "Unknown error")
}
```

### 5.3 Silent Returns for No-Ops

```kotlin
fun answerQuestion(answerId: Int) {
    if (gamePhase !is Playing) return  // Silent no-op
    // Process answer...
}
```

---

## 6. Multi-Module Import Patterns

### 6.1 Core Module (No App Dependencies)

```kotlin
// From other modules, only import core abstractions
import com.creative.aiquiz.core.di.FeatureModuleInitializer
import com.creative.aiquiz.core.navigation.FeatureNavigationProvider
import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.core.usecase.UseCase
```

### 6.2 Feature Module Imports

```kotlin
// feature/game/build.gradle.kts dependencies
dependencies {
    implementation(project(":core"))
    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":theme"))
    implementation(project(":ui-components"))
    // DO NOT import other features (prevents circular deps)
}

// In GameRoute.kt
import com.creative.aiquiz.core.* // Core infrastructure
import com.creative.aiquiz.domain.* // Domain managers
import com.creative.aiquiz.component.* // Qzds components
import com.creative.aiquiz.theme.* // Theme
```

### 6.3 Circular Dependency Prevention

**Rule**: Features don't import other features. Use navigation callbacks instead.

```kotlin
// WRONG - creates circular dependency
// import com.creative.aiquiz.feature.menu.MenuRoute

// RIGHT - use navigation callbacks
override fun onNavigateToMenu() {
    navController.navigate(MenuRouteData)
}
```

---

## 7. Reactive Patterns (StateFlow/SharedFlow)

### 7.1 StateFlow (Compose Observation)

```kotlin
private val _gameState = MutableStateFlow(GameState.empty())
val gameState: StateFlow<GameState> = _gameState.asStateFlow()

// Update: Use atomic update block
_gameState.update { current ->
    current.copy(phase = GamePhase.Playing)
}

// In Compose - collect with lifecycle awareness
val uiState by viewModel.gameState.collectAsStateWithLifecycle()
```

### 7.2 SharedFlow (Events - One-Time Broadcasts)

```kotlin
private val _navigationEvents = MutableSharedFlow<NavigationEvent>()
val navigationEvents: SharedFlow<NavigationEvent> = _navigationEvents.asSharedFlow()

// Emit event (receivers might miss if not subscribed)
_navigationEvents.emit(NavigationEvent.GoToMenu)
```

---

## 7. Compose Patterns

### 7.1 Composable Function Rules

1. **No side effects** - Recomposition should be free
2. **Data flows down, events flow up** - Parameter pattern
3. **Remember for local state** - Use `remember { }` for recomposition safety
4. **Key for lists** - Always provide key in `LazyColumn/Row`

### 7.2 ViewModel Integration (Route Pattern)

```kotlin
@Composable
fun GameRoute(navController: NavController) {
    val gameViewModel: GameViewModel = koinViewModel()  // NOT parameter
    val gameState by gameViewModel.gameState.collectAsState()

    GameScreen(
        gameState = gameState,
        onAnswerSelected = { gameViewModel.answerQuestion(it) }
    )
}
```

**Key Rule**: ViewModel created INSIDE Route via `koinViewModel()`, never as parameter.

### 7.3 Dialogs (Via GameDialog Sealed Interface)

**NEW (Phase 1)**: Type-safe dialog state with single source of truth in `GameScreenUiState.dialog`.

```kotlin
// Define in GameScreenUiState
data class GameScreenUiState(
    val dialog: GameDialog = GameDialog.Hidden,  // Single dialog slot
    // ... other fields
)

// Render based on type
when (val dialog = uiState.dialog) {
    is GameDialog.Hidden -> {} // No-op
    is GameDialog.AIAssistant -> AIAssistantDialog(dialog.content)
    is GameDialog.AIExplanation -> AIExplanationDialog(dialog.content)
    is GameDialog.GameEnded -> GameEndedDialog(dialog.content)
    is GameDialog.GameVictory -> GameVictoryDialog(dialog.content)
    is GameDialog.MoneyLadder -> MoneyLadderDialog(dialog.content)
    is GameDialog.ConfirmWalkAway -> ConfirmWalkAwayDialog(dialog.content)
    is GameDialog.ConfirmExitGame -> ConfirmExitGameDialog(dialog.content)
    is GameDialog.WatchAd -> WatchAdDialog(dialog.content)
}
```

**Benefits**: Compiler exhaustiveness, single state holder, no nullable fields spread across UI state.

---

## 8. Testing Patterns

### 8.1 Mocking Strategy

- **Interfaces required** - All managers/services have interface + impl
- **Dispatcher injection** - Use `QzDispatchers` for async test control
- **Test doubles** - Fake implementations for repositories

### 8.2 Test Naming

```kotlin
// Pattern: [Function]_[Condition]_[Expected]
fun answerQuestion_whenCorrect_increasesMoneyAndPhaseToAnswered()
fun loadGame_whenNetworkFails_emitsError()
```

### 8.3 Mapper Testing (Phase 2 - Dialog Refactor)

Test mappers that convert business logic state to UI state using exhaustive when expressions:

```kotlin
@Test
fun `dialog is GameEnded when GameOver phase`() = runTest {
    val session = createSession(
        uiOverlay = UIOverlay.None,
        gamePhase = GamePhase.GameOver(finalAmount = 32000L)
    )
    val uiState = session.toGameScreenUiState(mockTextRepo)

    assertTrue(uiState.dialog is GameDialog.GameEnded)
    assertEquals("$ 32.000", (uiState.dialog as GameDialog.GameEnded).content.earnedAmount)
}

@Test
fun `UIOverlay takes precedence over GamePhase`() = runTest {
    // MoneyLadder overlay should show even during GameOver phase
    val session = createSession(
        uiOverlay = UIOverlay.MoneyLadder,
        gamePhase = GamePhase.GameOver(finalAmount = 0L)
    )
    val uiState = session.toGameScreenUiState(mockTextRepo)

    assertTrue(uiState.dialog is GameDialog.MoneyLadder)
}
```

**Key Pattern**: Test all UIOverlay variants, all relevant GamePhase states, and precedence rules.

---

## 8.5 Firebase Remote Config Patterns (Feb 2026)

### 8.5.1 Remote Config Key Definition

**Pattern**: Centralized key constants with descriptive naming:

```kotlin
// data/service/config/RemoteConfigKey.kt
object RemoteConfigKey {
    // Feature flags
    const val FEATURE_AI_HINTS = "feature_ai_hints"
    const val FEATURE_LEADERBOARD = "feature_leaderboard"

    // Game config
    const val TIMER_DURATION_SECONDS = "timer_duration_seconds"
    const val MAX_QUESTIONS_PER_GAME = "max_questions_per_game"

    // Gemini AI config (Feb 6, 2026)
    const val GEMINI_BASE_URL = "gemini_base_url"
    const val GEMINI_MAX_RETRIES = "gemini_max_retries"
    const val GEMINI_MODEL = "gemini_model"
    const val GEMINI_TEMPERATURE = "gemini_temperature"
    const val GEMINI_MAX_OUTPUT_TOKENS = "gemini_max_output_tokens"
    const val GEMINI_TOP_P = "gemini_top_p"
}
```

### 8.5.2 Remote Config Manager Usage

**Service Interface** (RemoteConfigManager.kt):
```kotlin
interface RemoteConfigManager {
    suspend fun getString(key: String, defaultValue: String = ""): String
    suspend fun getInt(key: String, defaultValue: Int = 0): Int
    suspend fun getDouble(key: String, defaultValue: Double = 0.0): Double
    suspend fun getBoolean(key: String, defaultValue: Boolean = false): Boolean
    suspend fun refresh(): Result<Unit>
}
```

**Implementation** (FirebaseRemoteConfigManager.kt):
```kotlin
class FirebaseRemoteConfigManager(
    private val remoteConfig: FirebaseRemoteConfig
) : RemoteConfigManager {
    override suspend fun getString(key: String, defaultValue: String): String =
        remoteConfig.getString(key).takeIf { it.isNotBlank() } ?: defaultValue

    override suspend fun getInt(key: String, defaultValue: Int): Int =
        remoteConfig.getLong(key, defaultValue.toLong()).toInt()

    // ... other methods
}
```

### 8.5.3 Usage in Business Logic

**Example: GeminiHintProvider with Remote Config**:

```kotlin
class GeminiHintProvider(
    private val geminiClient: GeminiClient,
    private val remoteConfigManager: RemoteConfigManager
) : AIHintProvider {
    override suspend fun generateHint(
        question: String,
        options: List<String>,
        correctAnswer: String
    ): String = try {
        // Fetch config from Remote Config (with defaults)
        val baseUrl = remoteConfigManager.getString(
            RemoteConfigKey.GEMINI_BASE_URL,
            "https://generativelanguage.googleapis.com/v1beta/models"
        )
        val model = remoteConfigManager.getString(
            RemoteConfigKey.GEMINI_MODEL,
            "gemini-2.0-flash"
        )
        val temperature = remoteConfigManager.getDouble(
            RemoteConfigKey.GEMINI_TEMPERATURE,
            0.7
        )
        val maxTokens = remoteConfigManager.getInt(
            RemoteConfigKey.GEMINI_MAX_OUTPUT_TOKENS,
            150
        )

        // Build config from Remote Config values
        val config = GeminiConfig(
            baseUrl = baseUrl,
            model = model,
            temperature = temperature,
            maxOutputTokens = maxTokens
        )

        // Call Gemini API with configured parameters
        geminiClient.generateHint(question, options, correctAnswer, config)
    } catch (e: Exception) {
        Timber.e(e, "Gemini hint generation failed")
        throw e  // Caller handles fallback
    }
}
```

### 8.5.4 DI Integration

**Koin Binding** (DataModule.kt):
```kotlin
single<RemoteConfigManager> {
    FirebaseRemoteConfigManager(get()).apply {
        // Initialize with defaults on first load
        launch {
            refresh()
        }
    }
}

single<AIHintProvider>(named("gemini")) {
    GeminiHintProvider(
        get(named("geminiClient")),
        get()  // RemoteConfigManager
    )
}
```

### 8.5.5 Default Values (XML Configuration)

**File**: `data/src/main/res/xml/remote_config_defaults.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<defaultsMap>
    <!-- Feature flags -->
    <entry>
        <key>feature_ai_hints</key>
        <value>true</value>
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
</defaultsMap>
```

### 8.5.6 Testing Pattern

```kotlin
@Test
fun `generateHint uses Remote Config values`() = runTest {
    val mockRemoteConfig = mockk<RemoteConfigManager> {
        coEvery { getString(RemoteConfigKey.GEMINI_MODEL, any()) } returns "test-model-v1"
        coEvery { getDouble(RemoteConfigKey.GEMINI_TEMPERATURE, any()) } returns 0.5
    }

    val provider = GeminiHintProvider(mockGeminiClient, mockRemoteConfig)
    provider.generateHint("What is 2+2?", options, "4")

    // Verify Gemini was called with Remote Config values
    verify {
        mockGeminiClient.generateHint(
            any(), any(), any(),
            match { config -> config.model == "test-model-v1" && config.temperature == 0.5 }
        )
    }
}
```

### 8.5.7 Key Benefits

- **Dynamic Configuration**: Adjust AI parameters without deploying new app version
- **A/B Testing**: Test different model configurations on subset of users
- **Kill Switches**: Disable features server-side if issues detected
- **Regional Configuration**: Different settings per region/locale
- **Graceful Degradation**: Built-in defaults allow functionality without Remote Config

---

## 9. Background Tasks & Notifications (WorkManager)

### 9.1 Qualified CoroutineScope Injection (ScopeQualifier Pattern - NEW Mar 1)

**Replace GlobalScope with qualified scopes via ScopeQualifier enum**:

```kotlin
// core/di/ScopeQualifier.kt
enum class ScopeQualifier : Qualifier {
    SINGLETON,   // App-wide scope, survives activity recreation
    FACTORY      // Fresh scope per injection
}

// core/di/CoreModule.kt
single<CoroutineScope>(ScopeQualifier.SINGLETON) {
    CoroutineScope(SupervisorJob() + get<QzDispatchers>().main)
}

factory<CoroutineScope>(ScopeQualifier.FACTORY) {
    CoroutineScope(SupervisorJob() + get<QzDispatchers>().main)
}

// Usage in services:
class SyncManagerImpl(
    @Qualifier(ScopeQualifier.SINGLETON) private val scope: CoroutineScope
) : SyncManager {
    // scope survives across multiple sync calls
}

class ScheduleChargingSyncUseCase(
    @Qualifier(ScopeQualifier.FACTORY) private val scope: CoroutineScope
) {
    // scope is recreated per invocation (use case pattern)
}
```

**Benefits**:
- **Explicit scope lifecycle**: SINGLETON for long-lived services, FACTORY for use cases
- **Testable**: Inject mock scopes in tests
- **No GlobalScope**: Avoids memory leaks from uncancelled tasks
- **Lifecycle-aware**: Singleton survives activity recreation, factory scopes can be GC'd

### 9.2 WorkManager Integration Pattern

**Use CoroutineWorker for async operations**:

```kotlin
class DailyQuizWorker(
    private val questionRepository: QuestionRepository,
    private val context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.Main) {
        return@withContext try {
            val questions = questionRepository.getQuestionsByDifficulty(difficulty = EASY, count = 1)
            showNotification(questions.first())
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "doWork() failed")
            Result.retry()
        }
    }
}
```

**Koin binding for workers**:
```kotlin
val notificationModule = module {
    workerOf(::DailyQuizWorker)
    single { DailyNotificationScheduler(get()) }
}
```

### 9.3 Charging Sync Pattern (WorkManager - NEW Mar 1)

**Periodic sync when device charges with network connectivity**:

```kotlin
// app/sync/ScheduleChargingSyncUseCase.kt
class ScheduleChargingSyncUseCase(
    private val workManager: WorkManager
) : UseCase<Unit, Unit>() {
    override suspend fun execute(input: Unit) {
        val chargeRequest = PeriodicWorkRequestBuilder<ChargingSyncWorker>(
            Duration.ofHours(24),  // 24-hour interval
            Duration.ofMinutes(15) // Flex window
        ).apply {
            // Only run when:
            // 1. Device is charging
            // 2. Network is connected
            addTag("charging-sync")
            setConstraints(
                Constraints.Builder()
                    .setRequiresCharging(true)
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            // Debug: setInitialDelay(5, TimeUnit.SECONDS)  // Immediate for testing
        }.build()

        workManager.enqueueUniquePeriodicWork(
            "charging-sync",
            ExistingPeriodicWorkPolicy.KEEP,
            chargeRequest
        )
    }
}

// app/sync/ChargingSyncWorker.kt
class ChargingSyncWorker(
    context: Context,
    params: WorkerParameters,
    private val syncManager: SyncManager
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        syncManager.syncUserProfile()  // Network already checked by WorkManager
        Result.success()
    } catch (e: Exception) {
        Timber.e(e, "Charging sync failed")
        Result.retry()  // Retry next charge cycle
    }
}

// app/App.kt - Schedule on startup
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            modules(/* ... */)
        }
        // Schedule charging sync
        CoroutineScope(Dispatchers.Main).launch {
            scheduleCachingSyncUseCase(Unit)
        }
    }
}
```

**Key Constraints**:
- **Charging Required**: Only triggers when AC power connected
- **Network Required**: Syncs only if WiFi/mobile available
- **24-hour Minimum**: Can't run more frequently than daily
- **Debug Mode**: Override with 5-second delay for testing
- **Retry on Failure**: Automatically retries next charge cycle

### 9.4 Notification Permission Handling (API 33+)

**Pattern for runtime permission checks**:

```kotlin
fun hasNotificationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PERMISSION_GRANTED
}
```

**Graceful degradation**:
- If permission denied, silent no-op (don't crash, don't error log)
- Settings integration: Only schedule if user enabled + permission granted
- Test helpers: `hasNotificationPermission()` used in guards

---

## 10. Dependency Injection (Koin 6+ Modules)

### 10.1 Module Organization (AppModule.kt)

**7 Koin modules** (coreModule, appModule, domainModule, useCaseModule, viewModelModule, notificationModule, syncModule):

- **coreModule**: QzDispatchers, ScopeQualifier (SINGLETON/FACTORY), DataStoreManager, SupabaseClient, Timber
- **appModule**: GameManager, UserManager, AudioManager, LeaderboardManager, SyncManager, AuthService (15+ singletons)
- **domainModule**: Business logic abstractions supporting use case layer
- **useCaseModule**: SignInUseCase, SignOutUseCase, ObserveAuthUseCase, SyncProfileUseCase, ScheduleChargingSyncUseCase (NEW)
- **viewModelModule**: GameViewModel, MenuViewModel, LeaderboardViewModel, SettingViewModel (factories)
- **notificationModule**: DailyQuizWorker, DailyNotificationScheduler
- **syncModule**: ChargingSyncWorker, ScheduleChargingSyncUseCase (NEW - Mar 1)

### 10.2 Injection Rules

- **Single vs Factory**: Singletons for stateless (repositories), factories for stateful (ViewModels)
- **Interface injection**: Always inject interface, not implementation
- **Constructor only**: All dependencies via constructor
- **Workers**: Use `workerOf()` for WorkManager integration (notificationModule)

---

## 11. Timber Logging Standards

### 11.1 Logging Locations

- **biz layer**: Log all function entry/exit + state changes (GameManager, Sync, Auth, etc.)
- **ui layer**: Minimal logging (only errors)
- **Never log**: Sensitive data (passwords, tokens, PII)
- **ViewModel**: Log significant state transitions for debugging
- **Worker**: Tag with worker name (e.g., `Timber.tag("DailyQuizWorker")`)

### 11.2 Log Levels

```kotlin
Timber.d("Game loaded with ${questions.size} questions")  // Debug
Timber.i("User answered: $answerId")                      // Info
Timber.w("Question load took ${elapsed}ms")               // Warn
Timber.e(exception, "Failed to sync profile")             // Error
Timber.tag("DailyQuizWorker").d("showNotification() called")  // Worker-tagged
```

---

## 12. JNI & NDK Integration

Use interface abstraction (NativeSecretProvider) with `external` functions for JNI. Implement C++ via encode-secrets.py (XOR obfuscation). CMakeLists.txt minimal setup (4.1.2+). Fallback to static secrets if library load fails.

```kotlin
class SecretManagerImpl(
    private val bridge: NativeSecretProvider,
    private val fallback: SecretManager  // StaticSecretKey
) : SecretManager {
    override fun getStaticSecret(key: StaticSecretKey): String {
        return try {
            bridge.getSupabaseUrl()  // Try NDK
        } catch (e: UnsatisfiedLinkError) {
            Timber.w("NDK bridge failed, using fallback")
            fallback.getStaticSecret(key)
        }
    }
}
```

**Fallback triggers**:
- Native library load fails (API < 21, architecture mismatch)
- JNI method not found
- Runtime exception in C++ layer

---

## 13. Testing & Coverage

### 12.1 JaCoCo Code Coverage

**Configuration**: app/jacoco.gradle.kts (Phase 1 - Jan 2026)

**Thresholds**:
- **Hard failure**: < 80% (build fails)
- **Target**: 90%+ (goal state)
- **Baseline (biz/ layer)**: 53.56% (Jan 2026)

**Gradle Tasks**:
```bash
# Full project coverage report
./gradlew jacocoTestDebugUnitTestReport

# biz/ layer only (primary focus)
./gradlew jacocoBizReport

# Enforce 80% minimum threshold
./gradlew jacocoVerification

# Verify + check warning for <90%
./gradlew jacocoCoverageCheck
```

**Report Locations**:
- HTML: `app/build/reports/jacoco/{taskName}/html/index.html`
- XML: `app/build/reports/jacoco/{taskName}/{taskName}.xml`

**Exclusions**:
- Generated Android files (R.class, BuildConfig, Manifest)
- Test classes, lambdas, Kotlin synthetic methods
- DI/Hilt generated code, adapters, factories

**Coverage Strategy**: Target biz/ layer (9 subsystems, 65 files). UI layer tested via ViewModel + integration tests. Phase 2+ will enforce per-subsystem minimums.

### 12.2 Test Organization

Test files in `src/test/kotlin/com/creative/millionaireaiquiz/`:
- **Unit tests**: Managers, ViewModels, repositories (~350+ cases)
- **Integration tests**: SyncManager, AuthService, mappers
- **Fixtures**: Helper data builders (FakeQuestionRepository, FakeAuthService)

---

## 14. Code Review Checklist

Before PR submission verify: naming conventions (PascalCase/camelCase), error handling (try-catch/require), Timber logging in biz layer, StateFlow atomic updates, ViewModels created only inside Routes, FSM states via sealed classes, test coverage (target 90%+), lifecycle cleanup in onCleared(), WorkManager with CoroutineWorker.

# Millionaire AI Quiz - Code Standards & Conventions

**Last Updated**: March 28, 2026 | **Status**: Screen Transitions + Game History + Category Picker + Vietnamese i18n + @Immutable (24+ classes) + Accessibility (30+ contentDescriptions)
**Scope**: 12 Gradle modules, 298 source files, ~17.8K LOC | **Architecture**: Modular MVVM + Clean | **Pattern**: Dual FSM | **DI**: Koin 4.1.1 | **AI**: Gemini 2.0 | **Auth**: Google + Email/Password | **Localization**: 6 modules (Vietnamese complete)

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
| **ui-components** | `com.creative.aiquiz.ui.component.*` | button, avatar, card, effect |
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

### 4.1 GamePhase (Core Game Logic - 6 States)

Controls actual game progression:

```kotlin
sealed class GamePhase {
    data object NotStarted : GamePhase()
    data object Loaded : GamePhase()
    data object Playing : GamePhase()
    data class Answered(
        val selectedAnswer: String,
        val isCorrect: Boolean,
        val revealState: AnswerRevealState
    ) : GamePhase()
    data class GameOver(val finalAmount: Long) : GamePhase()
    data class Victory(val totalAmount: Long) : GamePhase()
}
```

**Usage**: Changes ~5-6 times per game, represents actual game state.

### 4.2 UIOverlay (Presentation Layer - 8 States)

Controls modal presentations independently:

```kotlin
sealed class UIOverlay {
    data object None : UIOverlay()
    data object MoneyLadder : UIOverlay()
    data class ConfirmWalkAway(val amount: Long) : UIOverlay()
    data class ConfirmExitGame(val guaranteedAmount: Long) : UIOverlay()
    data object WatchAdPrompt : UIOverlay()
    data class Explanation(val isCorrect: Boolean, val wrongAnswer: String? = null) : UIOverlay()
    data class AudiencePollResults(val results: Map<String, Float>) : UIOverlay()
    data class AIAssistantHint(val selectedAnswer: String, val hint: String, val confidence: Int, val isLoading: Boolean = false) : UIOverlay()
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

### 4.4 MenuViewModel BizData Pattern (Apr 2026)

For complex features with multiple independent state concerns (auth, profile, dialogs), use BizData pattern:

```kotlin
// Single source of truth (internal)
private val _bizData = MutableStateFlow(MenuBizData())

// Nested data classes for organization
data class MenuBizData(
    val auth: AuthBiz = AuthBiz(),
    val profile: ProfileBiz = ProfileBiz(),
    val dialog: DialogBiz = DialogBiz(),
)

// Expose derived StateFlows for UI consumption
override val contentState: StateFlow<MenuContentUiState> = 
    _bizData.map { bizData ->
        MenuContentUiState(
            userProfile = bizData.profile.userProfile,
            authState = bizData.auth.state
        )
    }.stateIn(viewModelScope, SharingStarted.Lazily, MenuContentUiState())

override val dialogState: StateFlow<MenuDialogState> = 
    _bizData.map { it.dialog.currentDialog }
        .stateIn(viewModelScope, SharingStarted.Lazily, MenuDialogState.None)
```

**Benefits**: 
- Single mutation point (update _bizData only)
- Organized state by concern (auth, profile, dialog)
- UI layer receives derived, flattened StateFlows
- Easier to debug (single source of truth visible)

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
import com.creative.aiquiz.ui.component.* // Qzds components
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
    val gameState by gameViewModel.gameState.collectAsStateWithLifecycle()

    GameScreen(
        gameState = gameState,
        onAnswerSelected = { gameViewModel.answerQuestion(it) }
    )
}
```

**Key Rule**: ViewModel created INSIDE Route via `koinViewModel()`, never as parameter.

### 7.3 Dialogs with AnimatedContent + ContentTransform

**Pattern**: Type-safe dialog state + AnimatedContent with per-transition specs (replaces parallel AnimatedVisibility).

**State Definition** (single source of truth):
```kotlin
data class GameScreenUiState(
    val dialog: GameDialog = GameDialog.Hidden,  // Single dialog slot
    // ... other fields
)

sealed interface GameDialog {
    data object Hidden : GameDialog
    data class AIAssistant(val content: String) : GameDialog
    data class AIExplanation(val content: String) : GameDialog
    // ... other variants
}
```

**Rendering with AnimatedContent** (compiles exhaustively):
```kotlin
AnimatedContent(
    targetState = uiState.dialog,
    modifier = Modifier.fillMaxSize(),
    transitionSpec = { MenuDialogTransitions.resolveTransition(initialState, targetState) },
    contentKey = { it::class },  // Prevent recomposition on same type
    label = "dialog_layer"
) { state ->
    when (state) {
        is GameDialog.Hidden -> {}  // No-op
        is GameDialog.AIAssistant -> AIAssistantDialog(state.content)
        is GameDialog.AIExplanation -> AIExplanationDialog(state.content)
        is GameDialog.GameEnded -> GameEndedDialog(state.content)
        // ... exhaustive
    }
}
```

**Transition Specs** (`MenuDialogTransitions` object pattern):
```kotlin
object DialogTransitions {
    private val defaultTransform = ContentTransform(
        targetContentEnter = fadeIn(tween(LONG, easing = EaseStandard)),
        initialContentExit = fadeOut(tween(LONG, easing = EaseStandard)),
        sizeTransform = SizeTransform(clip = false)
    )

    private val customTransform = ContentTransform(
        targetContentEnter = fadeIn() + slideInHorizontally(),
        initialContentExit = fadeOut() + slideOutHorizontally(),
        sizeTransform = SizeTransform(clip = false)
    )

    fun resolveTransition(initial: DialogState, target: DialogState): ContentTransform = when {
        initial is DialogState.None -> showTransform
        target is DialogState.None -> dismissTransform
        initial is DialogState.Auth && target is DialogState.EmailAuth -> authToEmailTransform
        else -> defaultTransform
    }
}
```

**Benefits**: Single dialog slot (no recomposition), exhaustive when, per-transition customization, `contentKey` prevents same-type recompositions, motion tokens enforce consistent timing.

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

### 8.3 State Mapper Testing

Test mappers that convert domain state to UI state using exhaustive when:

```kotlin
// Pattern: Test state→UI conversions with all variants
@Test fun `dialog reflects target state in AnimatedContent`() = runTest {
    val state1: MenuDialogState = MenuDialogState.Auth
    val state2: MenuDialogState = MenuDialogState.None
    // Verify transition via MenuDialogTransitions.resolveTransition()
}
```

**Key**: Test all state variants, transition logic, and exhaustive coverage.

---

## 8.4 Email Auth Use Case Pattern (Mar 2026)

**Pattern**: Each auth flow is a `UseCase<Input, Result<T>>`. `AuthErrorMapper` (domain module) maps exceptions to user-friendly strings. See `domain/usecase/auth/` for implementations (SignInWithEmailUseCase, SignUpWithEmailUseCase, ResetPasswordUseCase, VerifyRecoveryOtpUseCase, UpdatePasswordUseCase).

## 8.5 Compose Stability Annotations (Mar 28)

Mark state holders with `@Stable` or `@Immutable` to prevent unnecessary recompositions:

- **`@Stable`**: When Compose cannot infer stability (e.g., interfaces, complex hierarchies). All properties immutable.
- **`@Immutable`**: Explicit guarantee of complete immutability. Use `ImmutableList`/`ImmutableMap` for collections.

```kotlin
@Stable
data class MenuDialogState(val isSignInDialogVisible: Boolean = false, ...)

@Immutable
data class GameScreenUiState(
    val gamePhase: GamePhase = GamePhase.NotStarted,
    val dialog: GameDialog = GameDialog.Hidden
)
```

**Memoized callbacks** (Route pattern): Use `remember { viewModel::methodName }` to prevent lambda recreation on recomposition.

---

## 8.7 Firebase Remote Config Patterns

**Keys** (centralized in `RemoteConfigKey` object): feature flags (`FEATURE_AI_HINTS`, `FEATURE_LEADERBOARD`, `FEATURE_AUDIO`), game config (`TIMER_DURATION_SECONDS`, `MAX_QUESTIONS_PER_GAME`), Gemini config (`GEMINI_BASE_URL`, `GEMINI_MODEL`, `GEMINI_TEMPERATURE`, `GEMINI_MAX_OUTPUT_TOKENS`, `GEMINI_MAX_RETRIES`, `GEMINI_TOP_P`), app config (`MINIMUM_APP_VERSION`).

**Interface** (`RemoteConfigManager`): `getString`, `getInt`, `getDouble`, `getBoolean`, `refresh()`. Implementation: `FirebaseRemoteConfigManager`. Defaults in `data/src/main/res/xml/remote_config_defaults.xml`.

**Usage**: `GeminiHintProvider` fetches model/temperature/tokens from Remote Config at runtime. Graceful degradation: built-in defaults if Remote Config unavailable. **Benefits**: A/B testing, kill switches, regional tuning without app update.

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

## 10. Accessibility Patterns (Mar 28)

### 10.1 Content Descriptions for Images

All decorative and informative images must have `contentDescription` for screen reader support:

```kotlin
// WRONG - no accessibility
AsyncImage(model = userPhotoUrl, contentDescription = null)

// CORRECT - descriptive content
AsyncImage(
    model = userPhotoUrl,
    contentDescription = "User avatar for ${userProfile.name}"
)

// CORRECT - decorative (but shouldn't use image without description)
AsyncImage(
    model = backgroundImageUrl,
    contentDescription = "Game background gradient"
)
```

**Coverage (as of Mar 28)**: 30+ AsyncImage components with contentDescription attributes across ui-components and feature modules.

### 10.2 Accessibility Best Practices

- **Touch targets**: Minimum 48dp (enforced via QzdsButton components)
- **Color contrast**: WCAG AA minimum (enforced via Material 3 theme)
- **Font scaling**: All text uses Material 3 typography (supports 200% scaling)
- **Keyboard navigation**: All interactive elements keyboard-accessible
- **Screen reader**: All images have contentDescription, buttons have descriptive labels

---

## 11. Localization Patterns (Mar 28)

### 11.1 Vietnamese Translation Strategy

All strings must be externalized in `values/strings.xml` (English) and `values-vi/strings.xml` (Vietnamese):

```kotlin
// WRONG - hardcoded strings
Text("Play Game")
Text("Your Score: $score")

// CORRECT - use stringResource
Text(stringResource(R.string.play_game))
Text(stringResource(R.string.score_format, score))
```

**String resource example** (`values/strings.xml`):
```xml
<string name="play_game">Play Game</string>
<string name="score_format">Your Score: %d</string>
```

**Vietnamese translation** (`values-vi/strings.xml`):
```xml
<string name="play_game">Chơi Trò Chơi</string>
<string name="score_format">Điểm Của Bạn: %d</string>
```

### 11.2 Localized Modules (as of Mar 28)

6 modules fully localized to Vietnamese:
- **app**: Onboarding, navigation labels, menus
- **data**: Error messages, API strings
- **domain**: Use case outputs, notifications
- **feature/game**: Game dialogs, timer, results, category names
- **feature/menu**: Auth dialogs, history labels, streak display
- **ui-components**: Buttons, form labels, helper text

**Coverage**: 500+ Vietnamese translations

### 11.3 Currency & Number Formatting

Use locale-aware formatters for currency (Vietnamese uses đ):

```kotlin
// Format amount in USD (English)
"$${amount.toLong()}"  // "$1,000"

// Format amount in VND (Vietnamese)
val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
"${formatter.format(amount)} đ"  // "1.000.000 đ"
```

---

## 12. Dependency Injection (Koin 6+ Modules)

### 12.1 Module Organization (AppModule.kt)

**7 Koin modules** (coreModule, appModule, domainModule, useCaseModule, viewModelModule, notificationModule, syncModule):

- **coreModule**: QzDispatchers, ScopeQualifier (SINGLETON/FACTORY), DataStoreManager, SupabaseClient, Timber
- **appModule**: GameManager, UserManager, AudioManager, LeaderboardManager, SyncManager, AuthService, **GameHistoryRepository** (15+ singletons)
- **domainModule**: Business logic abstractions supporting use case layer
- **useCaseModule**: SignInUseCase, SignOutUseCase, ObserveAuthUseCase, SyncProfileUseCase, ScheduleChargingSyncUseCase
- **viewModelModule**: GameViewModel, MenuViewModel (includes SettingsViewModel), LeaderboardViewModel (factories)
- **notificationModule**: DailyQuizWorker, DailyNotificationScheduler
- **syncModule**: ChargingSyncWorker, ScheduleChargingSyncUseCase

### 12.2 Injection Rules

- **Single vs Factory**: Singletons for stateless (repositories), factories for stateful (ViewModels)
- **Interface injection**: Always inject interface, not implementation
- **Constructor only**: All dependencies via constructor
- **Workers**: Use `workerOf()` for WorkManager integration (notificationModule)

---

## 13. Timber Logging Standards

### 13.1 Logging Locations

- **biz layer**: Log all function entry/exit + state changes (GameManager, Sync, Auth, etc.)
- **ui layer**: Minimal logging (only errors)
- **Never log**: Sensitive data (passwords, tokens, PII)
- **ViewModel**: Log significant state transitions for debugging
- **Worker**: Tag with worker name (e.g., `Timber.tag("DailyQuizWorker")`)

### 13.2 Log Levels

```kotlin
Timber.d("Game loaded with ${questions.size} questions")  // Debug
Timber.i("User answered: $answerId")                      // Info
Timber.w("Question load took ${elapsed}ms")               // Warn
Timber.e(exception, "Failed to sync profile")             // Error
Timber.tag("DailyQuizWorker").d("showNotification() called")  // Worker-tagged
```

---

## 14. JNI & NDK Integration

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

## 15. Testing & Coverage

### 15.1 JaCoCo Code Coverage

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

### 15.2 Test Organization

Test files in `src/test/kotlin/com/creative/millionaireaiquiz/`:
- **Unit tests**: Managers, ViewModels, repositories (~350+ cases)
- **Integration tests**: SyncManager, AuthService, mappers
- **Fixtures**: Helper data builders (FakeQuestionRepository, FakeAuthService)

---

## 16. Code Review Checklist

Before PR submission verify:
- **Naming**: PascalCase for classes/files, camelCase for variables
- **Error handling**: try-catch in biz layer, require/check for preconditions
- **Logging**: Timber in biz layer only (avoid UI layer logs)
- **State management**: StateFlow atomic updates, sealed classes for FSM
- **UI patterns**: ViewModels created inside Routes, memoized callbacks
- **Compose optimization**: @Stable/@Immutable annotations on state holders
- **Accessibility**: contentDescription on all images/decorative elements
- **Localization**: All user-facing strings via stringResource()
- **Testing**: Target 90%+ coverage, lifecycle cleanup in onCleared()
- **Background tasks**: CoroutineWorker for WorkManager, qualified scopes

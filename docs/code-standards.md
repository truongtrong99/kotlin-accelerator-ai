# Millionaire AI Quiz - Code Standards & Conventions

**Last Updated**: April 19, 2026 | **Status**: DRE-KT Migration (7 handlers, GameStateMachine pure reducer) + Paywall Feature + Detekt static analysis
**Scope**: 12 Gradle modules, ~300 source files, ~18K LOC | **Architecture**: Modular MVVM + Clean + DRE-KT | **Pattern**: Pure Reducer + 7 handlers + Dual FSM | **DI**: Koin 4.1.1 | **AI**: Gemini 2.0 | **Auth**: Google + Email/Password | **Localization**: 6 modules (Vietnamese complete)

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

## 4. State Management Patterns

### 4.0 DRE-KT Pure Reducer Pattern (Apr 19, 2026 - CURRENT)

**dre-kt library** integration for game state management (dev.drekt:core):

```kotlin
// 1. Implement DRE traits
data class GameState(
    val phase: GamePhase,
    val currentQuestion: Question?,
    val sessionData: CurrentGameSession,
    val overlayController: GameOverlayQueueManager
) : DreState

sealed interface GameAction : DreAction {
    data object StartGame : GameAction
    data class SubmitAnswer(val selectedAnswer: String) : GameAction
    data class AnswerRevealed(val isCorrect: Boolean) : GameAction
    // 16 more variants...
}

sealed interface GameSideEffect : DreEffect {
    data object PauseTimer : GameSideEffect
    data class ProcessAnswer(val answer: String) : GameSideEffect
    data class PlayFeedback(val type: FeedbackType) : GameSideEffect
    // 10 more variants...
}

sealed interface GameAsyncOp : DreAsyncOp {
    data object LoadGame : GameAsyncOp
    data class ProcessAnswer(val answer: String) : GameAsyncOp
    data class RequestLifelines(val type: LifelineType) : GameAsyncOp
}

// 2. Pure reducer: Implements Reducer<S, A, E, O>
class GameStateMachine : Reducer<GameState, GameAction, GameSideEffect, GameAsyncOp> {
    private val handlers: Map<Class<out GameAction>, (state, action) -> ReduceResult> = mapOf(
        GameAction.StartGame::class.java to { state, _ -> handleStartGame(state) },
        // 18 more...
    )
    
    override fun reduce(state: GameState, action: GameAction): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        val handler = handlers[action::class.java]
            ?: error("Unhandled GameAction: ${action::class.simpleName}")
        return handler(state, action)
    }
}

// 3. Async operation executor (separate from handlers)
class GameAsyncOpExecutor(...) {
    suspend fun execute(op: GameAsyncOp): GameAction = when (op) {
        is GameAsyncOp.LoadGame -> {
            val questions = questionRepository.fetchQuestions()
            GameAction.GameLoaded(questions)
        }
        is GameAsyncOp.ProcessAnswer -> {
            val result = answerProcessor.processAnswer(op.answer)
            GameAction.AnswerRevealed(result.isCorrect)
        }
        // ...
    }
}

// 4. Side effect handlers (7 total, implement SideEffectHandler)
class TimerSideEffectHandler(...) : SideEffectHandler<GameSideEffect> {
    override suspend fun handle(effect: GameSideEffect) { ... }
}

// 5. ViewModel: DreStoreViewModel<GameState, GameAction, GameSideEffect, GameAsyncOp>
class GameViewModel(
    reducer: GameStateMachine,
    private val asyncOpExecutor: GameAsyncOpExecutor
) : DreStoreViewModel<GameState, GameAction, GameSideEffect, GameAsyncOp>(
    reducer = reducer,
    dispatchContext = dispatchers.mainImmediate
)
```

**Key Differences from Custom Pattern**:
- `dre-kt` library provides base classes (DreState, DreAction, DreEffect, DreAsyncOp, Reducer, DreStoreViewModel)
- `ReduceResult<State, Effect, AsyncOp>` replaces `Pair<State, List<Effect>>`
- `SideEffectHandler<E>` interface from library, more structured
- Built-in async op support (no custom channel/loop)
- Type-safe dispatch and effect processing

**Benefits**:
- **Reducer is pure**: No mocks, no async, fully testable
- **Type-safe**: Compiler enforces all effects/actions handled
- **Async ops isolated**: Separate executor from side effects
- **Testable handlers**: Each handler tested independently
- **Production-ready library**: dre-kt maintained by community

**Testing**:
```kotlin
@Test fun `submitAnswer when correct updates phase`() {
    val result = stateMachine.reduce(
        GameState.initial,
        GameAction.SubmitAnswer("correct_answer")
    )
    assertThat(result.newState.phase).isInstanceOf(GamePhase.Answered::class)
    assertThat(result.effects).hasSize(3)  // PauseTimer, ProcessAnswer, PlayFeedback
}
```

### 4.1 GamePhase (Core Game Logic - 5 States - Apr 19, 2026)

Controls actual game progression:

```kotlin
sealed class GamePhase {
    data object NotStarted : GamePhase()           // Initial state
    data object Playing : GamePhase()              // Question active, timer running
    data class Answered(
        val selectedAnswer: String,
        val isCorrect: Boolean,
        val revealState: AnswerRevealState
    ) : GamePhase()                                 // Waiting for reveal animation
    data class GameOver(val finalAmount: Long) : GamePhase()   // Lost, show amount
    data class Victory(val totalAmount: Long) : GamePhase()    // Won all 15 questions
}
```

**Note**: `Loaded` state removed in Apr 2026 refactor. Game transitions directly NotStarted → Playing → Answered → (GameOver | Victory).

**Usage**: Changes ~5-6 times per game, represents actual game state.

### 4.2 GameUiOverlay (Presentation Layer - 8 States)

Controls modal presentations independently (renamed from UIOverlay in Apr 2026):

```kotlin
sealed class GameUiOverlay {
    data object None : GameUiOverlay()
    data object MoneyLadder : GameUiOverlay()
    data class ConfirmWalkAway(val amount: Long) : GameUiOverlay()
    data class ConfirmExitGame(val guaranteedAmount: Long) : GameUiOverlay()
    data class Explanation(val isCorrect: Boolean, val wrongAnswer: String? = null) : GameUiOverlay()
    data class AudiencePollResults(val results: Map<String, Float>) : GameUiOverlay()
    data class AIAssistantHint(val hint: String, val confidence: Int, val isLoading: Boolean = false) : GameUiOverlay()
    data object GameEnded : GameUiOverlay()
}
```

**Note**: `WatchAdToContinue` overlay removed in Apr 2026. End-game dialogs now modeled as overlays.

**Usage**: Changes ~10-15 times per game, independent of game phase.

### 4.3 StateFlow Separation by Update Frequency (DRE-KT)

| StateFlow | Updates/Game | Purpose | Managed By |
|-----------|---------|---------|--------|
| **state** | ~20 | All game state (public DreStoreViewModel) | GameStateMachine reducer |
| **_timerData** | ~60/sec | 16ms ticks | GameTimer callback |
| **uiState** | ~20 | Derived UI state | GameViewModel combine (state + timerData) |
| **dialog** | ~10 | Dialog type | GameScreenMapper (state → GameDialog) |

**Key Pattern**: GameViewModel is thin dispatcher. All mutations via reducer. UI derives from state via combine + map.

### 4.4 Side Effect Handlers (7 Handlers - Apr 19, 2026)

Each handler implements `SideEffectHandler<E>` from dre-kt, processes one concern:

| Handler | Purpose | Processes | LOC |
|---------|---------|--------|-----|
| **TimerSideEffectHandler** | Countdown timer | Timer start/pause/stop effects | 30 |
| **FeedbackSideEffectHandler** | Audio + haptics | Play/stop feedback, vibration | 33 |
| **AnalyticsSideEffectHandler** | Event tracking | Log analytics events | 15 |
| **NavigationSideEffectHandler** | Navigation | Navigate to menu, share results | 19 |
| **OverlaySideEffectHandler** | Modal queue | Enqueue/dismiss overlays | 40 |
| **GameStatsSideEffectHandler** | Game stats | Track wins, streaks, earnings | 33 |
| **GameAsyncOpExecutor** | Async operations | Load questions, process answers, run lifelines | 85 |

**Note**: `GameIOSideEffectHandler` replaced with `GameAsyncOpExecutor` (separate from handlers) + domain-specific handlers.

**Key**: All handlers run in parallel for each effect via `launch`. Result actions (AnswerRevealed, etc.) are dispatched back to reducer, creating new state → new effects → loop continues.

### 4.5 MenuViewModel BizData Pattern (Apr 2026)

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

## 8. Static Analysis (Detekt)

**Detekt** is auto-applied to all modules via convention plugins (AndroidLibrary, AndroidFeature).

| Setting | Value |
|---------|-------|
| **Plugin** | `io.gitlab.arturbosch.detekt` |
| **Config** | `config/detekt/detekt.yml` (shared) |
| **Compose Rules** | `io.nlopez.compose.rules` (detekt plugin) |
| **Severity** | Warning-only (`ignoreFailures = true` — build never fails) |
| **Parallel** | Enabled for speed on multi-module projects |

**Usage**: `./gradlew detekt`

**Reports**: HTML (`build/reports/detekt/`) + XML per module.

**Common Detekt Rules**:
- `LongMethod`, `CyclomaticComplexity`: Keep functions under 200 LOC, nesting ≤ 3 levels
- `LongParameterList`: Use data classes if > 5 parameters
- `MagicNumber`: Use named constants instead of raw numbers
- `TooManyFunctions`: Max ~30 per class, extract concerns
- `Compose`: Check for recomposition inefficiencies (e.g., remember, derivedStateOf usage)

**Ignoring violations** (rare, document why):
```kotlin
@Suppress("LongMethod")  // Detail-heavy loading logic, refactoring creates fragmentation
fun loadComplexData() { ... }
```

---

## 9. Testing Patterns

### 9.1 Mocking Strategy

- **Interfaces required** - All managers/services have interface + impl
- **Dispatcher injection** - Use `QzDispatchers` for async test control
- **Test doubles** - Fake implementations for repositories

### 9.2 Test Naming

```kotlin
// Pattern: [Function]_[Condition]_[Expected]
fun answerQuestion_whenCorrect_increasesMoneyAndPhaseToAnswered()
fun loadGame_whenNetworkFails_emitsError()
```

### 9.3 State Mapper Testing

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

## 9.4 Email Auth Use Case Pattern (Mar 2026)

**Pattern**: Each auth flow is a `UseCase<Input, Result<T>>`. `AuthErrorMapper` (domain module) maps exceptions to user-friendly strings. See `domain/usecase/auth/` for implementations (SignInWithEmailUseCase, SignUpWithEmailUseCase, ResetPasswordUseCase, VerifyRecoveryOtpUseCase, UpdatePasswordUseCase).

## 9.5 Compose Stability Annotations (Mar 28)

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

## 9.7 Firebase Remote Config Patterns

**Keys** (centralized in `RemoteConfigKey` object): feature flags (`FEATURE_AI_HINTS`, `FEATURE_LEADERBOARD`, `FEATURE_AUDIO`), game config (`TIMER_DURATION_SECONDS`, `MAX_QUESTIONS_PER_GAME`), Gemini config (`GEMINI_BASE_URL`, `GEMINI_MODEL`, `GEMINI_TEMPERATURE`, `GEMINI_MAX_OUTPUT_TOKENS`, `GEMINI_MAX_RETRIES`, `GEMINI_TOP_P`), app config (`MINIMUM_APP_VERSION`).

**Interface** (`RemoteConfigManager`): `getString`, `getInt`, `getDouble`, `getBoolean`, `refresh()`. Implementation: `FirebaseRemoteConfigManager`. Defaults in `data/src/main/res/xml/remote_config_defaults.xml`.

**Usage**: `GeminiHintProvider` fetches model/temperature/tokens from Remote Config at runtime. Graceful degradation: built-in defaults if Remote Config unavailable. **Benefits**: A/B testing, kill switches, regional tuning without app update.

---

## 10. Background Tasks & Notifications (WorkManager)

### 10.1 Qualified CoroutineScope Injection (ScopeQualifier Pattern - NEW Mar 1)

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

### 10.2 WorkManager Integration Pattern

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

### 10.3 Charging Sync Pattern (WorkManager - NEW Mar 1)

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

### 10.4 Notification Permission Handling (API 33+)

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

## 11. Accessibility Patterns (Mar 28)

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

## 12. Localization Patterns (Mar 28)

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

## 13. Dependency Injection (Koin 6+ Modules)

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

## 14. Timber Logging Standards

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

## 15. JNI & NDK Integration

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

## 16. Testing & Coverage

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

## 16. R8/ProGuard Rules Maintenance

### 16.1 When to Add ProGuard Rules

Add `-keep` rules when adding:
- **New dynamic feature modules** — Must preserve feature initializers and navigation providers
- **New reflection-based initialization** — Ktor clients, Koin modules, DI factories
- **New serializable models** — kotlinx.serialization classes need `$$serializer` preservation

### 16.2 ProGuard Rule Locations

| Scenario | File | Pattern |
|----------|------|---------|
| Feature module discovery | `app/proguard-rules.pro` | `-keep class com.creative.aiquiz.feature.{name}.di.*Initializer { *; }` |
| Feature navigation | `app/proguard-rules.pro` | `-keep class com.creative.aiquiz.feature.{name}.navigation.*Provider { *; }` |
| Core abstractions | `core/proguard-rules.pro` | Core interfaces (FeatureModuleInitializer, UseCase, etc.) |
| New data models | `data/proguard-rules.pro` | Add to project `@Serializable` filter if using new packages |
| Domain services | `domain/proguard-rules.pro` | Services/managers called via reflection |

### 16.3 Testing Release Builds

Before submitting code with new dynamic features:

```bash
# Build release APK (applies R8 shrinking)
./gradlew assembleRelease

# Check for NoClassDefFoundError at runtime by deploying release build
./gradlew installRelease
```

If app crashes with NoClassDefFoundError on feature load, add preservation rule to `app/proguard-rules.pro`.

---

## 17. Code Review Checklist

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

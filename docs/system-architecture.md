# Millionaire AI Quiz - System Architecture

**Date**: April 19, 2026 (DRE-KT Library Migration + 7 Side Effect Handlers + Paywall Feature)
**Architecture**: Modular MVVM + Clean Architecture (12 Gradle modules, DRE-KT pure reducer pattern, dynamic feature loading)
**UI**: 100% Jetpack Compose 2025.12.01 (55+ Qzds components) | **Pattern**: GameStateMachine (pure reducer) + 7 handlers + Dual FSM
**Backend**: Supabase 3.2.6 (Auth + Postgrest) | **DI**: Koin 4.1.1 multi-module | **AI**: Gemini 2.0 Flash (Ktor REST) | **Sync**: WorkManager charging sync | **State**: dre-kt library | **Tests**: 710+ methods | **Status**: Production-ready

---

## 1. Modular Architecture Overview

```
┌─────────────────────────────────────────────────────┐
│ BUILD LOGIC MODULE (:build-logic)                   │
│ ├─ AndroidApplicationConventionPlugin               │
│ ├─ AndroidComposeConventionPlugin                   │
│ ├─ JacocoConventionPlugin                          │
│ └─ KotlinAndroidProjectExtension                    │
├─────────────────────────────────────────────────────┤
│ APP MODULE (:app)                                   │
│ ├─ LauncherActivity (entry point)                  │
│ ├─ App.kt (Koin bootstrap, feature discovery)      │
│ ├─ AppNavHost (master router)                      │
│ └─ Notifications (WorkManager)                     │
├─────────────────────────────────────────────────────┤
│ FEATURE MODULES (Dynamic)                           │
│ ├─ game/ (FSM, lifelines, dialogs)                 │
│ ├─ menu/ (auth, navigation, settings)              │
│ └─ leaderboard/ (rankings)                         │
├─────────────────────────────────────────────────────┤
│ CORE MODULE (:core)                                 │
│ ├─ FeatureRegistry (DI discovery)                  │
│ ├─ FeatureNavigationRegistry (route discovery)     │
│ ├─ QzDispatchers (testable async)                  │
│ └─ UseCase base classes                            │
├─────────────────────────────────────────────────────┤
│ DATA MODULE (:data)                                 │
│ ├─ Repositories (question, leaderboard)            │
│ └─ Supabase client + DataStore                     │
├─────────────────────────────────────────────────────┤
│ DOMAIN MODULE (:domain)                             │
│ ├─ Managers (game, user, auth, sync)               │
│ └─ LifelineHelper + AudioManager + HapticManager   │
├─────────────────────────────────────────────────────┤
│ THEME MODULE (:theme)                               │
│ └─ Material 3 design system                        │
├─────────────────────────────────────────────────────┤
│ UI COMPONENTS MODULE (:ui-components)               │
│ └─ 55+ Qzds* reusable components                   │
├─────────────────────────────────────────────────────┤
│ NATIVE SECURITY (:secrets module - optional)        │
│ └─ NDK C++ with XOR-obfuscated secrets              │
└─────────────────────────────────────────────────────┘
```

---

## 2. Module Details

### 2.1 App Module (:app - 15 files, 825 LOC)

**Responsibility**: Entry point, feature bootstrap, global routing

**Route Pattern**: Route composable creates ViewModel via Koin, never as parameter

```kotlin
@Composable
fun GameRoute(navController: NavController) {
    val gameViewModel: GameViewModel = koinViewModel()
    val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    GameScreen(uiState, onAnswerSelected = { gameViewModel.answerQuestion(it) })
}
```

**5 Feature Screens**:
- SplashRoute (app module): Loading, auth check
- MenuRoute (menu feature): Quiz selection, Google OAuth
- GameRoute (game feature): Main quiz gameplay, FSM
- LeaderboardRoute (leaderboard feature): Rankings
- SettingRoute (settings feature): Preferences, permissions

**Dialog State (Phase 1-2: Sealed Interface + Mapper)** - Type-safe dialog management via `GameDialog` sealed interface:
- `GameDialog.Hidden` - No dialog shown
- `GameDialog.AIAssistant(content)` - Hint dialog
- `GameDialog.AIExplanation(content)` - Correct/wrong answer
- `GameDialog.GameEnded(content)` - Game over
- `GameDialog.GameVictory(content)` - Game won
- `GameDialog.MoneyLadder(content)` - Money ladder overlay
- `GameDialog.ConfirmWalkAway(content)` - Walk away confirmation
- `GameDialog.ConfirmExitGame(content)` - Exit confirmation
- `GameDialog.WatchAd(content)` - Ad continuation

Single source of truth in `GameScreenUiState.dialog` field. **Phase 2 Mapping** (`buildGameDialog()` in GameScreenMapper.kt):
- Maps UIOverlay + GamePhase to GameDialog variants
- UIOverlay-first precedence (overlays override phase-based dialogs)
- Backward compatibility with deprecated nullable fields (both paths run in parallel)
- All mapping logic centralized in single suspend function (~140 LOC)

Rendering (exhaustive when expression):
```kotlin
when (val dialog = uiState.dialog) {
    is GameDialog.Hidden -> { /* no-op */ }
    is GameDialog.AIAssistant -> AIAssistantDialog(dialog.content)
    // exhaustive - compiler enforces all cases
}
```

**Component Library** (:ui-components module):
- 55+ Qzds* components: buttons, avatars, cards, effects, animations
- Organized by category (button/, avatar/, card/, effect/, text/)
- Shared across all feature modules

### 2.2 Feature Modules (Dynamic Loading)

| Feature | Module | Purpose |
|---------|--------|---------|
| **Game** | feature/game | Game FSM (DRE-KT GameStateMachine pure reducer + 7 handlers), GamePhase 5 states + GameUiOverlay 8, lifelines, 10+ dialog types |
| **Menu** | feature/menu | Quiz selection, Google OAuth + email auth, navigation hub, GameHistoryDialog, CategoryPickerDialog, Settings + Leaderboard subpackages |
| **Paywall** | feature/paywall | Premium subscription UI, monetization integration (NEW) |

**Common Patterns** (all features):
- Implement `FeatureModuleInitializer` to provide Koin modules
- Implement `FeatureNavigationProvider` to register routes
- Route pattern: Create ViewModel inside route via `koinViewModel()`
- StateFlow-based UI state management (or DreStoreViewModel for game feature)

### 2.2.1 DRE-KT Architecture (NEW - Apr 2026)

**Pure Reducer Pattern**: GameStateMachine implements dre-kt `Reducer<GameState, GameAction, GameSideEffect, GameAsyncOp>`:

```kotlin
class GameStateMachine : Reducer<GameState, GameAction, GameSideEffect, GameAsyncOp> {
    private val handlers: Map<Class<out GameAction>, (state, action) -> ReduceResult> = mapOf(
        GameAction.StartGame::class.java to { state, _ -> handleStartGame(state) },
        // 18 more handlers...
    )
    
    override fun reduce(state: GameState, action: GameAction): ReduceResult<...> {
        return handlers[action::class.java]?.invoke(state, action)
            ?: error("Unhandled: ${action::class.simpleName}")
    }
}
```

**Traits**:
- `GameState`: `@Immutable` data class extending `DreState`
- `GameAction`: Sealed interface extending `DreAction` (19 action types)
- `GameSideEffect`: Sealed interface extending `DreEffect` (12 effect types)
- `GameAsyncOp`: Sealed interface extending `DreAsyncOp` (4 async ops: LoadGame, ProcessAnswer, RequestLifelines, etc)

**ViewModel** (DreStoreViewModel):
```kotlin
class GameViewModel(...) : DreStoreViewModel<GameState, GameAction, GameSideEffect, GameAsyncOp>(
    reducer = reducer,
    dispatchContext = dispatchers.mainImmediate,
)
```

Thin dispatcher: receives GameAction, delegates to reducer, manages 7 side effect handlers.

### 2.2.2 Business Logic Distribution (across modules)

| Subsystem | Module | Key Classes |
|-----------|--------|-----------|
| **GameStateMachine** | feature/game | Pure reducer (Reducer trait), 19 action handlers, deterministic, no I/O, fully testable |
| **GameAsyncOpExecutor** | feature/game | Executes async ops (LoadGame, ProcessAnswer, RequestLifelines), bridges to repositories |
| **SideEffectHandlers** (7) | feature/game | TimerSideEffectHandler, FeedbackSideEffectHandler, AnalyticsSideEffectHandler, NavigationSideEffectHandler, OverlaySideEffectHandler, GameStatsSideEffectHandler (replaces GameIO), AsyncOpExecutor |
| **GameViewModel** | feature/game | Thin dispatcher (257 LOC), creates handlers, runs side effect loop |
| **AnswerProcessor** | feature/game | Answer validation + money calculation (119 LOC) |
| **UserProfileManager** | domain | Profiles, levels (100-level ladder), ranks (13-tier system) |
| **AuthService** | domain | Google OAuth + email/password Supabase integration |
| **SyncManager** | domain | Local/remote sync, timestamp-based conflict resolution |
| **Email Auth Use Cases** | domain | SignInWithEmailUseCase, SignUpWithEmailUseCase, ResetPasswordUseCase, VerifyRecoveryOtpUseCase, UpdatePasswordUseCase |
| **AuthErrorMapper** | domain | Maps Supabase error messages to user-friendly strings |
| **LifelineHelper** | feature/game | 50:50, Audience Poll, AI Assistant logic |
| **QuestionRepository** | data | Question fetching, difficulty-based selection |
| **LeaderboardRepository** | data | Rankings with Result<T> + stale-while-revalidate caching |
| **AudioManager** | domain | SFX + background music |
| **HapticManager** | data | Vibrator API integration for haptic feedback patterns |
| **Notification** | app | WorkManager daily quizzes at 8 PM |
| **AIHintService** | data | AI-powered hint generation with provider abstraction |
| **Detekt** | build-logic | Static analysis (warning-only, Compose rules plugin, 118-line config) |

### 2.2.2 AI Hint Service Architecture (Feb 2026)

**Provider Strategy Pattern** - Flexible hint generation with fallback support:

```
AIHintService (interface, data module)
  ├─ Implementation: AIHintServiceImpl
  │   ├─ Primary Provider (Gemini API with Remote Config)
  │   └─ Fallback Provider (Local mock)
  │
  ├─ AIHintProvider (strategy interface)
  │   ├─ GeminiHintProvider (API calls with Remote Config-driven parameters)
  │   └─ LocalHintProvider (hardcoded hints)
  │
  └─ PromptRepository (abstraction)
      └─ LocalPromptRepository (templates)
```

**DI Bindings** (DataModule.kt):
```kotlin
single<PromptRepository> { LocalPromptRepository() }
single<AIHintProvider>(named("gemini")) {
    GeminiHintProvider(get(named("geminiClient")), get(), get())  // Added RemoteConfigManager
}
single<AIHintProvider>(named("local")) { LocalHintProvider() }
single<AIHintService> {
    AIHintServiceImpl(
        promptRepository = get(),
        primaryProvider = get(named("gemini")),
        fallbackProvider = get(named("local"))
    )
}
```

**Remote Config Integration** (Feb 6, 2026):
- **GeminiHintProvider** now fetches Gemini configuration from Firebase Remote Config:
  - `GEMINI_BASE_URL`: API endpoint (default: "https://generativelanguage.googleapis.com/v1beta/models")
  - `GEMINI_MAX_RETRIES`: Retry count on transient failures (default: 3)
  - `GEMINI_MODEL`: Model identifier (default: "gemini-2.0-flash")
  - `GEMINI_TEMPERATURE`: Sampling temperature 0.0-1.0 (default: 0.7)
  - `GEMINI_MAX_OUTPUT_TOKENS`: Token limit for responses (default: 150)
  - `GEMINI_TOP_P`: Nucleus sampling parameter (default: 0.95)
- Parameters override hardcoded defaults, enabling server-side tuning without app updates

**Flow** (DefaultLifelineHelper → AI Assistant lifeline):
```
User taps AI Assistant lifeline
  ↓
DefaultLifelineHelper.getAIAssistantHint(question, options, correctAnswer)
  ↓
AIHintServiceImpl.generateHint(question, options, correctAnswer, fallback)
  ↓
GeminiHintProvider fetches config from RemoteConfigManager
  ↓
Build config from Remote Config values (fallback to defaults if missing)
  ↓
Try primary provider (Gemini with Remote Config) → Fall back to local provider on failure
  ↓
Return hint string for UI display
```

### 2.3 Background Sync Architecture (WorkManager - NEW Mar 1)

**Two-tier WorkManager strategy**:

```
┌─────────────────────────────────────────┐
│ WorkManager Tasks                       │
├─────────────────────────────────────────┤
│ ┌───────────────────────────────────┐   │
│ │ DailyQuizWorker (Daily, 8 PM)    │   │
│ │ - Show question notification     │   │
│ │ - No network constraint          │   │
│ │ - Reschedule on boot             │   │
│ └───────────────────────────────────┘   │
│                                         │
│ ┌───────────────────────────────────┐   │
│ │ ChargingSyncWorker (24h, Charging)│   │
│ │ - Sync user profile to backend    │   │
│ │ - Requires: Charging + Network    │   │
│ │ - Retry on next charge cycle      │   │
│ └───────────────────────────────────┘   │
└─────────────────────────────────────────┘
        ↓
SyncManager.syncUserProfile()
        ↓
Supabase (remote merge)
```

**Charging Sync Flow** (ScheduleChargingSyncUseCase → ChargingSyncWorker):

1. **Trigger**: Device plugged into AC + network available
2. **Frequency**: Max 24-hour intervals (WorkManager enforced minimum)
3. **Sync**: Local profile → Supabase with conflict resolution
4. **Failure**: Auto-retry next charge cycle (no immediate retry)
5. **Config**: Debug mode (5s delay) overrides 24h for testing

**DI Pattern** (New syncModule):
```kotlin
val syncModule = module {
    workerOf(::ChargingSyncWorker)
    single { ScheduleChargingSyncUseCase(get()) }
}
```

**Benefits**:
- **Energy Efficient**: Piggybacks on charging (AC available)
- **Network Aware**: Avoids cellular sync on metered networks
- **Resilient**: Automatic retry without user intervention
- **Debuggable**: 5-second override for testing
- **Scalable**: Independent of user login state

### 2.4 Qualified CoroutineScope Pattern (NEW Mar 1)

**ScopeQualifier enum replaces GlobalScope**:

```kotlin
enum class ScopeQualifier : Qualifier {
    SINGLETON,   // Long-lived app scope
    FACTORY      // Use-case-scoped, fresh per injection
}

// DI bindings
single<CoroutineScope>(ScopeQualifier.SINGLETON) {
    CoroutineScope(SupervisorJob() + get<QzDispatchers>().main)
}

factory<CoroutineScope>(ScopeQualifier.FACTORY) {
    CoroutineScope(SupervisorJob() + get<QzDispatchers>().main)
}

// Usage in SyncManager (long-lived service)
class SyncManagerImpl(
    @Qualifier(ScopeQualifier.SINGLETON) private val scope: CoroutineScope
) : SyncManager {
    // scope persists across multiple sync attempts
}

// Usage in ScheduleChargingSyncUseCase (short-lived use case)
class ScheduleChargingSyncUseCase(
    @Qualifier(ScopeQualifier.FACTORY) private val scope: CoroutineScope
) {
    // scope can be GC'd after use case execution
}
```

**Benefits**: Memory-safe explicit scope lifecycle, testable via DI, no GlobalScope, SINGLETON for long-lived services / FACTORY for use cases. AI hint providers decoupled (Gemini → fallback), Remote Config-driven parameters, resilient with automatic fallback.

### 2.3.1 Email Auth Architecture (Mar 2026)

**Flow** (menu feature → domain use cases → AuthService → Supabase):

```
User taps Email Sign In → MenuViewModel.signInEmail(email, password)
  ↓
SignInWithEmailUseCase.execute(email, password)
  ↓
AuthService.signInWithEmail(email, password)
  ↓
Supabase auth-kt → session established
  ↓
On error: AuthErrorMapper.mapAuthError(throwable) → user-friendly string
```

**Forgot Password Flow**:
```
User taps Forgot Password → ResetPasswordUseCase.execute(email)
  ↓
Supabase sends OTP to email
  ↓
User enters OTP → VerifyRecoveryOtpUseCase.execute(email, token)
  ↓
User sets new password → UpdatePasswordUseCase.execute(password, confirmPassword)
```

**Auth UI Components** (ui-components module):
- `QzdsEmailAuthDialog` - Hosts the multi-step auth form
- `QzdsEmailAuthForm` - Container switching between sign-in/sign-up/forgot-password/verify-otp
- `QzdsSignInFields` - Email + password fields + Forgot Password button
- `QzdsSignUpFields` - Email + password + confirm password fields
- `QzdsForgotPasswordFields` - Email field for reset request
- `QzdsVerifyOtpFields` - OTP code entry
- `QzdsResetPasswordFields` - New password + confirm
- `QzdsUpdatePasswordDialog` - Change password from menu (authenticated users)
- `QzdsSignOutConfirmDialog` - Sign-out confirmation with Update Password option

**Update Password Location**: Moved from Settings to the Menu sign-out dialog. Authenticated email users see "Update Password" option before confirming sign-out.

**Compose Performance Additions** (Mar 2026):
- **MenuViewModel BizData Pattern**: MutableStateFlow<MenuBizData> as single source of truth with nested data classes (AuthBiz, ProfileBiz, DialogBiz). IMenuViewModel exposes contentState + dialogState StateFlows for UI consumption (Mar 2026)
- `@Stable` annotations on `MenuDialogState` and `UserProfile` → tells Compose these are stable types, skips unnecessary recompositions
- Memoized callbacks in `MenuRoute` via `remember { ::methodName }` pattern → prevents lambda recreation on recomposition

### 2.3.2 Core Module (:core)

**Key Components**:
- `FeatureRegistry`: Reflection-based discovery of feature DI initializers
- `FeatureModuleInitializer`: Contract for feature modules to export Koin modules
- `FeatureNavigationRegistry`: Discovers feature navigation providers
- `Routes`: Serializable route data objects (MenuRoute, GameRoute, etc)
- `QzDispatchers`: Testable coroutine dispatcher abstraction
- `UseCase / FlowUseCase`: Base classes for business logic

### 2.3.3 Koin Multi-Module Composition

**Bootstrap** (App.kt):
```
coreModule → dataModule → domainModule → viewModelModule
→ notificationModule → Feature modules (discovered via FeatureRegistry)
```

**Feature Modules** (dynamic discovery):
- Each feature's `FeatureModuleInitializer` provides its Koin modules
- Loaded at app startup via reflection (graceful failure if missing)
- Enables dynamic feature toggling and code splitting

### 2.3.4 Data Layer (:data module)

**Local** (DataStore - encrypted):
- User profile (uid, email, level, xp, avatar)
- Game preferences (sound, music, notifications)
- Device ID for sync tracking

**Remote** (Supabase):
- PostgreSQL user profiles, rankings
- OAuth session management
- Leaderboard aggregation (time-based)

**Firebase Services** (Feb 6, 2026):
- **Analytics** (AnalyticsManager interface, FirebaseAnalyticsManager): Event tracking, user properties, screen view logging
- **Remote Config** (RemoteConfigManager interface, FirebaseRemoteConfigManager):
  - Feature flags: `FEATURE_AI_HINTS`, `FEATURE_LEADERBOARD`, `FEATURE_AUDIO`
  - Game config: `TIMER_DURATION_SECONDS`, `MAX_QUESTIONS_PER_GAME`, `WATCH_AD_COUNT`
  - Gemini config: `GEMINI_BASE_URL`, `GEMINI_MAX_RETRIES`, `GEMINI_MODEL`, `GEMINI_TEMPERATURE`, `GEMINI_MAX_OUTPUT_TOKENS`, `GEMINI_TOP_P`
  - App config: `MINIMUM_APP_VERSION`, `FORCE_UPDATE_MESSAGE`
  - Defaults in `remote_config_defaults.xml` (data module resources)

### 2.3.5 Native Security Layer (Optional - :secrets module)

**Architecture**:
```
Kotlin Layer: SecretManagerImpl
     ↓ JNI call via NativeSecretBridge
C++ Layer: secrets.cpp (XOR-obfuscated)
     ↓ Returns decoded string
Kotlin: Supabase URL, Key, Google Client ID
```

**Components**:
| Component | Purpose |
|-----------|---------|
| **NativeSecretBridge** | JNI interface with external methods |
| **NativeSecretProvider** | Abstract JNI contract |
| **secrets.cpp** | XOR-encoded constants, JNI implementation |
| **CMakeLists.txt** | Builds `libaiquiz-secrets.so` (Android NDK) |
| **encode-secrets.py** | Generates XOR constants from plaintext |
| **StaticSecretKey** | Fallback if NDK bridge fails |

**Build Flow**:
1. `encode-secrets.py` generates XOR-encoded C++ constants
2. CMake compiles `secrets.cpp` → `libaiquiz-secrets.so`
3. Gradle packages library in APK
4. Runtime: `System.loadLibrary("aiquiz-secrets")` loads native library
5. JNI calls decode and return secrets

**Security Benefits**:
- Secrets not in Java bytecode (not readable via decompilation)
- Native `.so` file harder to analyze than bytecode
- XOR obfuscation prevents hardcoded string extraction
- Runtime decoding keeps secrets out of debug logs

---

## 3. State Management (Dual FSM Pattern - Jan 2026)

### 3.1 GamePhase (6 States)

Controls actual game progression (~5-6 changes per game):

```kotlin
sealed class GamePhase {
    data object NotStarted : GamePhase()      // Initial
    data object Loaded : GamePhase()          // Questions loaded
    data object Playing : GamePhase()         // Awaiting answer
    data class Answered(
        val selectedAnswer: String,
        val isCorrect: Boolean,
        val revealState: AnswerRevealState
    ) : GamePhase()                           // Answer revealed
    data class GameOver(val finalAmount: Long) : GamePhase()  // Game ended (wrong answer)
    data class Victory(val totalAmount: Long) : GamePhase()   // All questions correct
}
```

### 3.2 UIOverlay (8 States)

Controls modal presentations (~10-15 changes per game, independent of phase):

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

**Benefit**: Decouples game logic (GamePhase) from UI presentation (UIOverlay).

### 3.3 StateFlow Separation by Update Frequency

| StateFlow | Updates/Game | Purpose | Triggers |
|-----------|---------|---------|----------|
| **gamePhase** | ~5 | Core progression | Answer validated |
| **gameUiOverlay** | ~10-15 | Modal state | UI interaction |
| **sessionData** | ~20 | Player stats | Money updated |
| **timerData** | ~60/sec | 16ms ticks | Timer callback (60fps) |

**Key Pattern**: Never modify GamePhase from UI; always coordinate via GameOrchestrator.

### 3.4 GameStateMachine (Pure Reducer - Apr 2026)

Pure deterministic reducer: `(GameState, GameAction) → (GameState, List<GameSideEffect>)`. No I/O, no coroutines, fully testable without mocks.

```kotlin
// Pure state transformation
fun reduce(state: GameState, action: GameAction): Pair<GameState, List<GameSideEffect>> {
    return when (action) {
        is GameAction.SubmitAnswer -> {
            val newState = state.copy(phase = GamePhase.Answered(...))
            newState to listOf(
                GameSideEffect.PauseTimer,
                GameSideEffect.PlayFeedback(...),
                GameSideEffect.ProcessAnswer(action.answer)  // I/O deferred
            )
        }
        // ... 20+ action handlers
    }
}
```

**Benefits**:
- **No mutation**: Immutable state transformations
- **No side effects**: All I/O effects deferred to handlers
- **Fully testable**: No mocks, no async, no coroutines
- **Deterministic**: Same input always produces same output

### 3.5 Side Effect Handlers (6 Implementations - Apr 2026)

Event bus pattern: Each handler owns single concern, filters effects it cares about, dispatches result actions back to state machine.

```kotlin
fun interface SideEffectHandler {
    suspend fun handle(effect: GameSideEffect, dispatchAction: (GameAction) -> Unit)
}

// TimerSideEffectHandler: Starts/pauses timer, ticks every 16ms
// GameIOSideEffectHandler: Async loads, processes answers, handles lifelines
// FeedbackSideEffectHandler: Plays SFX + haptics
// AnalyticsSideEffectHandler: Logs analytics events
// OverlaySideEffectHandler: Manages overlay queue via GameOverlayController
// NavigationSideEffectHandler: Emits navigation events to GameEvent bus
```

**Key**: Side effect loop runs all 6 handlers in parallel for each effect. Handlers filter irrelevant effects and dispatch internal actions (e.g., `GameAction.AnswerRevealed`) back to state machine, creating new state → new effects → loop continues.

### 3.6 GameViewModel (Thin Dispatcher - ~190 LOC)

Bridges UI events to state machine, manages side effect loop:

```kotlin
class GameViewModel(...) {
    private val _state = MutableStateFlow(GameState.initial)
    private val _sideEffects = Channel<GameSideEffect>()
    
    // 6 side effect handlers created in init
    private val sideEffectHandlers: List<SideEffectHandler> = listOf(...)
    
    // Dispatch user action → reduce state → emit effects
    fun dispatch(action: GameAction) {
        val (newState, effects) = stateMachine.reduce(_state.value, action)
        _state.value = newState
        effects.forEach { _sideEffects.trySend(it) }
    }
    
    // Loop: consume effects → run all handlers in parallel
    private fun startSideEffectLoop() {
        viewModelScope.launch {
            for (effect in _sideEffects) {
                sideEffectHandlers.forEach { handler ->
                    launch { handler.handle(effect, ::dispatch) }
                }
            }
        }
    }
}
```

### 3.7 AnswerProcessor (119 LOC)

Pure answer validation + money calculation:

```kotlin
fun processAnswer(answer: String): AnswerResult {
    val correct = question.correctAnswerId == answer
    val newMoney = if (correct) calculateNextMoney() else currentMoney
    return AnswerResult(correct, newMoney, explanation)
}
```

---

## 4. Key Architectural Patterns

### 4.1 Non-Nullable Session

```kotlin
val session: CurrentGameSession = _currentSession.value
// Always safe because session = empty() when uninitialized
if (!session.isInitialized()) return  // Check instead of null
```

**Benefit**: Eliminates nullable StateFlow, reduces null checks.

### 4.2 Two-Phase Game Initialization

**Phase 1** (MenuViewModel):
```kotlin
fun loadNewGame() {
    val gameState = gameManager.loadNewGame()  // Load questions
    navController.navigate(GameRoute(gameState.id))
}
```

**Phase 2** (GameRoute LaunchedEffect):
```kotlin
LaunchedEffect(Unit) {
    gameViewModel.startGame()  // Start timer (16ms ticks)
}
```

### 4.3 Direct Question Modification (50:50 Lifeline)

```kotlin
fun use50_50Lifeline() {
    val toRemove = question.options.filter { it.id != question.correctId }.shuffled().take(2)
    _question.update { q ->
        q.copy(options = q.options.minus(toRemove))  // Direct modification
    }
}
```

**Benefit**: No separate "filtered state"; question.options is source of truth.

### 4.4 Reactive Timer (16ms Tick, 60fps Display)

```kotlin
private var timerJob: Job? = null

fun startTimer() {
    timerJob = launchIO {
        val startTime = System.currentTimeMillis()
        while (isActive) {
            val elapsed = System.currentTimeMillis() - startTime
            val remaining = MAX_TIME - (elapsed / 1000)
            _timerData.update { it.copy(secondsRemaining = remaining.toInt()) }
            delay(16)  // 60fps (1000/60 ≈ 16ms)
        }
    }
}
```

### 4.5 Smart Sync (Timestamp-Based Conflict Resolution)

```kotlin
fun mergeProfiles(local: UserProfile, remote: UserProfile): UserProfile {
    return if (remote.updatedAt >= local.updatedAt) {
        // Remote is newer: use all remote data (profile updated)
        remote.copy(stats = remote.stats)
    } else {
        // Local is newer: keep remote profile + local stats
        remote.copy(stats = local.stats)
    }
}
```

---

## 5. Component Interactions

### 5.1 Game Flow (Pure Reducer + Event Bus)

```
User taps answer option in GameScreen
    ↓
GameRoute calls: gameViewModel.submitAnswer(answer)
    ↓
GameViewModel.dispatch(GameAction.SubmitAnswer(answer))
    ↓
GameStateMachine.reduce() — pure transformation:
  • Updates phase to Answered(...)
  • Emits effects: [PauseTimer, PlayFeedback, ProcessAnswer, LogAnalytics]
    ↓
_sideEffects Channel receives all effects
    ↓
Side Effect Loop (parallel for each effect):
  • TimerSideEffectHandler: PauseTimer → pauses countdown
  • FeedbackSideEffectHandler: PlayFeedback → plays SFX
  • GameIOSideEffectHandler: ProcessAnswer → validates, calculates money → GameAction.AnswerRevealed
  • AnalyticsSideEffectHandler: LogAnalytics → logs event
    ↓
GameIOSideEffectHandler dispatches: GameAction.AnswerRevealed(result)
    ↓
GameViewModel.dispatch(GameAction.AnswerRevealed) — loops back to reducer
    ↓
New state emitted → UI observes & recomposes
```

**Key**: All computation deterministic + testable. Side effects deferred. Pure reducer → effects → handlers → new actions → loop.

### 5.2 Lifeline Flow

**Common Pattern** (all lifeline types):
```
User taps lifeline → GameViewModel.useLifeline(type)
    ↓
GameOrchestrator updates gameUiOverlay → LifelineActive(type)
    ↓
DefaultLifelineHelper executes lifeline logic
    ↓
UI observes state change → Renders lifeline UI
```

**Specific Example: AI Assistant Lifeline**
```
User taps AI Assistant → GameViewModel.useAIAssistant()
    ↓
DefaultLifelineHelper.getAIAssistantHint(question, options, correctAnswer)
    ↓
AIHintService.generateHint() → Primary: Gemini API, Fallback: Local mock
    ↓
Display hint dialog via GameDialog.AIAssistant state
    ↓
User reads hint, answers question normally
```

**50:50 Lifeline** (direct question modification):
```
User taps 50:50 → GameViewModel.useSixtyFifty()
    ↓
DefaultLifelineHelper removes 2 incorrect options
    ↓
LifelineHelper modifies question.options directly
    ↓
UI observes updated question → Renders 2 remaining options
```

### 5.3 User Sync Flow

```
App launches → AuthService checks Supabase session
    ↓
If authenticated: fetch remote profile from Supabase
    ↓
SyncManager merges with local DataStore (timestamp-based)
    ↓
Conflict resolved → Update local + emit to UI
```

---

## 6. Error Handling Strategy

### 6.1 Precondition Checks (require/check)

```kotlin
require(gameSession.isInitialized()) { "Session not initialized" }
check(gamePhase is Playing) { "Cannot answer while not playing" }
```

### 6.2 Silent Returns (No-op for Invalid States)

```kotlin
fun answerQuestion(answerId: Int) {
    if (gamePhase !is Playing) return  // Silent no-op
    // Process answer...
}
```

### 6.3 Try-Catch in Business Logic

```kotlin
suspend fun loadNewGame(): Result<GameState> = try {
    val questions = questionRepository.fetchRandomQuestions(5, 5, 5)
    Result.Success(GameState.fromQuestions(questions))
} catch (e: Exception) {
    Timber.e(e, "Failed to load game")
    Result.Error(e.message ?: "Unknown error")
}
```

---

## 7. Performance Optimization

| Metric | Target | Strategy |
|--------|--------|----------|
| **Startup** | < 3s | Lazy compose loading, minimal Koin graph |
| **Frame Rate** | 55-60 fps | 16ms timer ticks, reactive StateFlow |
| **Memory** | < 300MB | Reuse components, dispose audio on pause |
| **Question Load** | < 500ms | Prefetch next question, async loading |

---

## 8. Testing Architecture

**Test Pyramid**:
- Unit tests: 48 files, 710+ test methods, ~13K LOC
- Integration tests: SyncManager, AuthService, OverlayQueueManager tests
- UI tests: Manual, leveraged Compose preview, GameViewModel lifecycle tests

**Test Coverage** (Jan 20, 2026):
- GameManagerImplTest: 85+ cases (FSM, lifelines, answer validation)
- GameViewModelTest: 35+ cases (lifecycle, timer cleanup, state updates)
- GameDialogMapperTest: 14 cases (dialog mapping, precedence rules)
- OverlayQueueManagerTest: 12+ cases (queue operations, FIFO ordering)
- Use case tests: 100+ cases (SignIn, SignOut, ObserveAuth, SyncProfile)
- UserProfileManagerImplTest: 28+ cases (level calc, XP math, rank logic)
- SyncManagerImplTest: 38+ cases (data sync, conflict resolution)
- Additional comprehensive tests: 400+ cases across all 11 subsystems

**JaCoCo Coverage** (Phase 1 - Jan 16, 2026):
- **Framework**: JaCoCo 0.8.12 via Gradle plugin
- **Baseline (biz/ layer)**: 53.56% instruction coverage (Jan 2026)
- **Hard threshold**: 80% (build fails below)
- **Target**: 90%+
- **Exclusions**: R.class, BuildConfig, test classes, Kotlin synthetic methods, Hilt/DI generated code
- **Primary focus**: biz/ layer (11 subsystems, 76 files)

**Coverage Tasks**:
```bash
./gradlew jacocoBizReport          # biz/ layer detailed report
./gradlew jacocoVerification       # Enforce 80% minimum
./gradlew jacocoCoverageCheck      # Check vs 90% target + warning
./gradlew jacocoTestDebugUnitTestReport  # Full project report
```

**Mocking Strategy**:
- All managers/services interface-based
- QzDispatchers for async test control (no main thread dependency)
- Fake repositories for integration tests
- Turbine for Flow/StateFlow assertion
- MockK for class mocking

---

## 9. Security

- **OAuth**: Google Credential Manager (no external browser)
- **Tokens**: Stored in secure DataStore
- **Network**: HTTPS to Supabase
- **Logging**: Never log sensitive data (tokens, passwords, PII)

---

## 10. Notification System Architecture (Jan 8-13, 2026)

### 10.1 Daily Quiz Notifications (Jan 8-13, 2026)

**WorkManager Integration**:
- `DailyQuizWorker(CoroutineWorker)` - Fetches random question, displays notification with BigTextStyle
- `DailyNotificationScheduler` - Manages WorkManager periodic task at 8 PM (24-hour interval)
- `NotificationChannelManager` - HIGH priority channel creation (Android 8+)
- `NotificationPermissionHandler` - Runtime permission checks (API 33+)
- Koin binding: `workerOf(::DailyQuizWorker)` in notificationModule

**Notification Flow**:
```
LauncherActivity.onPause() → notificationScheduler.scheduleDaily()
    ↓
WorkManager triggers DailyQuizWorker at 8 PM
    ↓
Worker fetches random question (Easy/Medium/Hard rotation)
    ↓
NotificationChannelManager ensures channel exists (HIGH priority)
    ↓
NotificationCompat.Builder creates BigTextStyle with question + options (A-D)
    ↓
Click intent opens LauncherActivity with FLAG_ACTIVITY_NEW_TASK
```

**Permission Handling**:
- `NotificationPermissionHandler.hasNotificationPermission()` - Runtime check (API 33+)
- Silent no-op if permission denied (graceful degradation)
- Debug mode: `BuildConfig.NOTIFICATION_INITIAL_DELAY_MS` (default: 5s for testing)

### 10.2 Splash Screen Architecture (Jan 11-12, 2026)

**Cold Start Optimization**:
- `LauncherActivity.onCreate()` calls `installSplashScreen()` before `setContent()`
- AndroidX SplashScreen API (androidx.core:core-splashscreen:1.0.0-beta02)
- `SplashRoute.kt` composable screen with branded splash display
- `SplashViewModel` manages navigation event after initialization

**Pre-Android 12 Support**:
- Centered icon display via `windowBackground` drawable (pre-12 fallback)
- Seamless transition to app branding during initialization
- Progress indicator during setup phase

---

## 10. Build Configuration & Optimization

### 10.1 R8 Code Shrinking (Release Builds - Apr 22, 2026)

**Enablement** (app/build.gradle.kts):
- `isMinifyEnabled = true` — Code shrinking via R8
- `isShrinkResources = true` — Unused resource shrinking
- ProGuard rules: `app/proguard-rules.pro` + consumer rules in library modules

**ProGuard Rules Files**:
| Module | Purpose |
|--------|---------|
| `app/proguard-rules.pro` | Main app rules (Kotlin serialization, Ktor, Supabase, Koin, DRE-KT, feature discovery) |
| `app/consumer-rules.pro` | Exposed to dependent modules (feature modules need to keep their discovery classes) |
| `core/proguard-rules.pro` | Core abstractions (FeatureModuleInitializer, Routes, UseCase bases) |
| `data/proguard-rules.pro` | Data layer (repositories, models, Supabase client) |
| `domain/proguard-rules.pro` | Domain logic (managers, services, use cases) |
| `secrets/proguard-rules.pro` | NDK secret management (NativeSecretBridge, JNI methods) |

**Key Rules**:
- **Feature Discovery**: `-keep class com.creative.aiquiz.feature.*.di.*Initializer { *; }` (Class.forName reflection in FeatureRegistry)
- **Navigation Providers**: `-keep class com.creative.aiquiz.feature.*.navigation.*Provider { *; }` (Route discovery via reflection)
- **Serialization**: Keep all `$$serializer` classes and `Companion` objects (kotlinx.serialization)
- **Ktor/Supabase**: Keep all classes (no DCE due to reflection-based initialization)
- **Koin**: Keep all classes (DI via reflection)

**Size Reduction**:
- Debug APK: 33 MB
- Release APK: 7.2 MB (78% reduction)

**Testing**: Always test release builds before publishing. Use `./gradlew assembleRelease` to verify R8 rules don't strip required classes.

---

## 11. Recent Changes (Mar-Apr 2026 - Pure Reducer + Event Bus + Email Auth)

### Apr 2026: GameViewModel Redesign (Pure Reducer + Event Bus Pattern)
- **GameManagerImpl deleted** — Replaced with `GameStateMachine` (pure reducer, deterministic)
- **SessionData deleted** — Merged into `CurrentGameSession`
- **GamePhaseTransitions deleted** — Validation now in reducer guards
- **6 SideEffectHandlers introduced**: Timer, GameIO, Feedback, Analytics, Overlay, Navigation
- **GameViewModel rewritten** as thin dispatcher (~190 LOC): Creates handlers, runs side effect loop
- **Pattern**: `(GameState, GameAction) → (GameState, List<GameSideEffect>)` → Handlers filter + dispatch new actions → Loop
- **Benefits**: Pure testable logic, no mocks needed for reducer, deterministic behavior, parallel effect handling

### Apr 2026: MenuViewModel Redesign
- **MenuViewModel Redesign**: Introduced BizData pattern with MutableStateFlow<MenuBizData> as single source of truth
- **Deleted**: MenuAuthDelegate.kt, MenuDialogQueueController.kt
- **New types**: MenuBizData (AuthBiz + ProfileBiz + DialogBiz), MenuContentUiState
- **@Stable annotations**: MenuDialogState, UserProfile for Compose performance
- **Memoized callbacks**: MenuRoute uses `remember { ::methodName }` pattern

### Mar 2026: Email Auth
- **Full flows**: Sign-in, sign-up, forgot password, OTP verify, update password
- **5 new use cases**: SignInWithEmailUseCase, SignUpWithEmailUseCase, ResetPasswordUseCase, VerifyRecoveryOtpUseCase, UpdatePasswordUseCase
- **AuthErrorMapper**: Maps Supabase errors to user-friendly strings (domain module)
- **15+ auth UI components**: QzdsEmailAuthDialog, QzdsEmailAuthForm, QzdsSignInFields, QzdsSignUpFields, etc.
- **Update Password relocated**: From Settings screen to Menu sign-out dialog

## 12. Future Improvements

- Instrumented UI tests, performance profiling, accessibility audit (WCAG AA)
- Real Vietnamese question database, push notifications, in-app notification center

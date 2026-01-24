# Millionaire AI Quiz - System Architecture

**Date**: January 24, 2026 (Post-modularization complete)
**Architecture**: Modular MVVM + Clean Architecture (8 Gradle modules, dynamic feature loading)
**UI**: 100% Jetpack Compose 2025.12.01 (40+ Qzds components) | **Pattern**: Dual FSM (GamePhase + UIOverlay)
**Backend**: Supabase 3.2.6 (Auth + Postgrest) | **DI**: Koin 4.1.1 multi-module | **Tests**: 736+ methods | **Status**: Production-ready

---

## 1. Modular Architecture Overview

```
┌─────────────────────────────────────────────────────┐
│ APP MODULE (:app)                                   │
│ ├─ LauncherActivity (entry point)                  │
│ ├─ App.kt (Koin bootstrap, feature discovery)      │
│ ├─ AppNavHost (master router)                      │
│ └─ Notifications (WorkManager)                     │
├─────────────────────────────────────────────────────┤
│ FEATURE MODULES (Dynamic)                           │
│ ├─ game/ (FSM, lifelines, dialogs)                 │
│ ├─ menu/ (auth, navigation)                        │
│ ├─ settings/ (preferences)                         │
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
│ └─ LifelineHelper + AudioManager                   │
├─────────────────────────────────────────────────────┤
│ THEME MODULE (:theme)                               │
│ └─ Material 3 design system                        │
├─────────────────────────────────────────────────────┤
│ UI COMPONENTS MODULE (:ui-components)               │
│ └─ 40+ Qzds* reusable components                   │
├─────────────────────────────────────────────────────┤
│ NATIVE SECURITY (:secrets module - optional)        │
│ └─ NDK C++ with XOR-obfuscated secrets              │
└─────────────────────────────────────────────────────┘
```

---

## 2. Module Details

### 2.1 App Module (:app - 15 files, 754 LOC)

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
- 40+ Qzds* components: buttons, avatars, cards, effects, animations
- Organized by category (button/, avatar/, card/, effect/, text/)
- Shared across all feature modules

### 2.2 Feature Modules (Dynamic Loading)

| Feature | Module | Purpose |
|---------|--------|---------|
| **Game** | feature/game | FSM orchestration (GamePhase 5 states + UIOverlay 7), lifelines, 9 dialog types |
| **Menu** | feature/menu | Quiz selection, Google OAuth, main navigation hub |
| **Settings** | feature/settings | Preferences, permission handling (notifications, audio) |
| **Leaderboard** | feature/leaderboard | Rankings, profile display, time-based filters |

**Common Patterns** (all features):
- Implement `FeatureModuleInitializer` to provide Koin modules
- Implement `FeatureNavigationProvider` to register routes
- Route pattern: Create ViewModel inside route via `koinViewModel()`
- StateFlow-based UI state management

### 2.2.1 Business Logic Distribution (across modules)

| Subsystem | Module | Key Classes |
|-----------|--------|-----------|
| **GameManager** | domain + feature/game | GameManagerImpl (~560 LOC), AnswerProcessor (119 LOC), dual FSM |
| **UserProfileManager** | domain | Profiles, levels (100-level ladder), ranks (13-tier system) |
| **AuthService** | domain | Google OAuth, Supabase integration |
| **SyncManager** | domain | Local/remote sync, timestamp-based conflict resolution |
| **LifelineHelper** | feature/game | 50:50, Audience Poll, AI Assistant logic |
| **QuestionRepository** | data | Question fetching, difficulty-based selection |
| **LeaderboardManager** | data | Rankings, time-based aggregation |
| **AudioManager** | domain | SFX + background music |
| **Notification** | app | WorkManager daily quizzes at 8 PM |

### 2.3 Core Module (:core)

**Key Components**:
- `FeatureRegistry`: Reflection-based discovery of feature DI initializers
- `FeatureModuleInitializer`: Contract for feature modules to export Koin modules
- `FeatureNavigationRegistry`: Discovers feature navigation providers
- `Routes`: Serializable route data objects (MenuRoute, GameRoute, etc)
- `QzDispatchers`: Testable coroutine dispatcher abstraction
- `UseCase / FlowUseCase`: Base classes for business logic

### 2.4 Koin Multi-Module Composition

**Bootstrap** (App.kt):
```
coreModule → dataModule → domainModule → viewModelModule
→ notificationModule → Feature modules (discovered via FeatureRegistry)
```

**Feature Modules** (dynamic discovery):
- Each feature's `FeatureModuleInitializer` provides its Koin modules
- Loaded at app startup via reflection (graceful failure if missing)
- Enables dynamic feature toggling and code splitting

### 2.5 Data Layer (:data module)

**Local** (DataStore - encrypted):
- User profile (uid, email, level, xp, avatar)
- Game preferences (sound, music, notifications)
- Device ID for sync tracking

**Remote** (Supabase):
- PostgreSQL user profiles, rankings
- OAuth session management
- Leaderboard aggregation (time-based)

### 2.6 Native Security Layer (Optional - :secrets module)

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

### 3.1 GamePhase (5 Core Logic States)

Controls actual game progression (~5 changes per game):

```kotlin
sealed class GamePhase {
    data object NotStarted : GamePhase()      // Initial
    data object Loaded : GamePhase()          // Questions loaded
    data object Playing : GamePhase()         // Awaiting answer
    data class Answered(val wasCorrect: Boolean) : GamePhase()  // Answer revealed
    data object GameOver : GamePhase()        // Game ended
}
```

### 3.2 UIOverlay (7 Presentation States)

Controls modal presentations (~10-15 changes per game, independent of phase):

```kotlin
sealed class UIOverlay {
    data object None : UIOverlay()
    data object Preparing : UIOverlay()                         // Loading
    data object ShowingQuestion : UIOverlay()                   // Q display
    data class LifelineActive(val type: LifelineType) : UIOverlay()  // Modal
    data object ShowingAnswer : UIOverlay()                     // Reveal
    data object ExplainCorrectAnswer : UIOverlay()              // Right
    data object ExplainWrongAnswer : UIOverlay()                // Wrong
}
```

**Benefit**: Decouples game logic (GamePhase) from UI presentation (UIOverlay).

### 3.3 StateFlow Separation by Update Frequency

| StateFlow | Updates/Game | Purpose | Triggers |
|-----------|---------|---------|----------|
| **gamePhase** | ~5 | Core progression | Answer validated |
| **uiOverlay** | ~10-15 | Modal state | UI interaction |
| **sessionData** | ~20 | Player stats | Money updated |
| **timerData** | ~60/sec | 16ms ticks | Timer callback (60fps) |

**Key Pattern**: Never modify GamePhase from UI; always coordinate via GameOrchestrator.

### 3.4 GameManagerImpl (560 LOC - Merged Orchestrator + Manager)

Centralizes state coordination (merged GameOrchestrator into GameManagerImpl Jan 2026):

```kotlin
// Coordinates both phase + overlay transitions
fun onAnswerSelected(answerId: Int) {
    val correct = validateAnswer(answerId)
    _gamePhase.update { Answered(correct) }

    if (correct) {
        _uiOverlay.update { ShowingAnswer }
        updateMoney()
    } else {
        _uiOverlay.update { ExplainWrongAnswer }
    }
}
```

### 3.5 AnswerProcessor (119 LOC)

Extracted answer validation + reveal logic:

```kotlin
fun processAnswer(answerId: Int): AnswerResult {
    val correct = question.correctAnswerId == answerId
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

### 5.1 Game Flow

```
MenuRoute loads game → GameRoute displays screen → User selects answer
    ↓
GameViewModel calls gameManager.answerQuestion(answerId)
    ↓
GameOrchestrator validates answer + updates gamePhase + uiOverlay
    ↓
AnswerProcessor calculates money + reveal state
    ↓
UI observes StateFlow changes → Recomposes to show answer
    ↓
User proceeds → Next question loaded → cycle repeats
```

### 5.2 Lifeline Flow

```
User taps lifeline → GameViewModel.useSixtyFifty()
    ↓
GameOrchestrator updates uiOverlay → LifelineActive(50_50)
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
- Unit tests: 40 files, 736+ test methods, 11,922 LOC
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

## 11. Recent Improvements (Jan 11-13, 2026)

**Walk-Away Button** (Commit 3d959e7):
- Restored walk-away button using mutable list pattern
- Options state now properly manages button visibility/state

**Overlay Dismissal** (Commit 27a8028):
- Wrapped overlay dismissal with transition handler
- Smooth state transitions without jarring dismissals
- Improved UX during overlay-to-dialog transitions

**ViewModel Testing** (Commit 36eda7d):
- Added comprehensive GameViewModel unit tests (450+ LOC)
- Covers ViewModel lifecycle, timer cleanup, state reset
- Timer properly stopped in onCleared() block
- All state flows properly disposed

**Timer API Migration** (Commit dc89691):
- Standardized timer APIs across codebase
- Simplified scope management (commit c99e66e)
- Consistent delay() usage with coroutine cancellation

**Daily Notifications** (Commits 85d3c84, 7f8055e - Jan 8-13):
- Full WorkManager integration with DailyQuizWorker
- 8 PM scheduling with debug 5-second override
- Question content in BigTextStyle notification body
- Runtime permission handling for API 33+

**SplashScreen API** (Commits 723e80c, e866f07, 1f07c0f - Jan 11-12):
- AndroidX SplashScreen cold start optimization
- Pre-Android 12 centered icon support
- Transparent preview window fix

## 12. Future Improvements

- Analytics integration (Firebase)
- Instrumented UI tests
- Performance profiling (battery, memory)
- Accessibility audit (WCAG AA)
- Real Vietnamese question database
- Real audio file replacements
- Push notifications for game events
- In-app notification center


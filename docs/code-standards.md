# Millionaire AI Quiz - Code Standards & Conventions

**Last Updated**: January 24, 2026 | **Status**: Post-modularization
**Scope**: 8 Gradle modules, ~210 Kotlin files | **Architecture**: Modular MVVM + Clean | **Pattern**: Dual FSM | **DI**: Koin 4.1.1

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

## 9. Background Tasks & Notifications (WorkManager)

### 9.1 WorkManager Integration Pattern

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

### 9.2 Notification Permission Handling (API 33+)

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

## 10. Dependency Injection (Koin 6 Modules)

### 10.1 Module Organization (AppModule.kt)

**6 Koin modules** (coreModule, appModule, domainModule, useCaseModule, viewModelModule, notificationModule):

- **coreModule**: QzDispatchers, DataStoreManager, SupabaseClient, Timber
- **appModule**: GameManager, UserManager, AudioManager, LeaderboardManager, SyncManager, AuthService (15+ singletons)
- **domainModule**: Business logic abstractions supporting use case layer
- **useCaseModule**: SignInUseCase, SignOutUseCase, ObserveAuthUseCase, SyncProfileUseCase
- **viewModelModule**: GameViewModel, MenuViewModel, LeaderboardViewModel, SettingViewModel (factories)
- **notificationModule**: DailyQuizWorker, DailyNotificationScheduler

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

## 12. JNI & NDK Integration Patterns

### 12.1 JNI Bridge Design (NativeSecretBridge)

**Kotlin Interface Pattern**:
```kotlin
// 1. Define NativeSecretProvider interface (abstraction)
interface NativeSecretProvider {
    fun getSupabaseUrl(): String
    fun getSupabaseKey(): String
    fun getGoogleClientId(): String
}

// 2. Create object singleton for JNI
object NativeSecretBridge : NativeSecretProvider {
    init {
        System.loadLibrary("aiquiz-secrets")  // Load .so file
    }

    external override fun getSupabaseUrl(): String   // Kotlin keyword
    external override fun getSupabaseKey(): String
    external override fun getGoogleClientId(): String
}

// 3. Use in business logic (via interface)
class SecretManagerImpl(provider: NativeSecretProvider) : SecretManager {
    override fun getStaticSecret(key: StaticSecretKey) =
        when (key) {
            StaticSecretKey.SUPABASE_URL -> provider.getSupabaseUrl()
            StaticSecretKey.SUPABASE_KEY -> provider.getSupabaseKey()
            // ...
        }
}
```

**Key Rules**:
- Use `external` keyword for JNI functions (not `native`)
- Always wrap in `try-catch` for library load failures
- Provide interface abstraction for testability
- Fallback to static secrets if bridge fails

### 12.2 C++ Implementation Pattern

**secrets.cpp structure**:
```cpp
#include <jni.h>
#include <string>

// XOR decoding utility
std::string decode_xor(const char* encoded, int key) {
    // Decode XOR-encoded string at runtime
}

// JNI methods matching Kotlin external functions
extern "C" JNIEXPORT jstring JNICALL
Java_com_creative_aiquiz_biz_service_secret_NativeSecretBridge_getSupabaseUrl(
    JNIEnv *env, jobject obj) {

    std::string decoded = decode_xor(SUPABASE_URL_XOR, XOR_KEY);
    return env->NewStringUTF(decoded.c_str());
}
```

**Naming Convention**: `Java_{PackageName}_{ClassName}_{MethodName}`

### 12.3 XOR Obfuscation Pattern

**encode-secrets.py**:
```python
def encode_xor(plaintext, key):
    return bytes(ord(c) ^ key for c in plaintext)
```

**Output**: C++ constants with encoded bytes
```cpp
const char* SUPABASE_URL_XOR = "\x1a\x2b\x3c...";  // XOR-encoded
const int XOR_KEY = 0x42;  // 66
```

**Runtime**: Decode via XOR again to retrieve plaintext

### 12.4 CMakeLists.txt Configuration

**Minimum setup**:
```cmake
cmake_minimum_required(VERSION 4.1.2)
project("aiquiz-secrets")

add_library(aiquiz-secrets SHARED secrets.cpp)

target_link_libraries(aiquiz-secrets
    android  # Android NDK
    log      # Logging support
)
```

**Gradle integration**: No manual configuration needed (CMake plugin autodetects)

### 12.5 Error Handling & Fallback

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

Before PR submission, verify:

- [ ] All files use PascalCase naming
- [ ] All packages use lowercase, domain-first structure
- [ ] Qzds components have Qzds prefix
- [ ] No hardcoded magic numbers
- [ ] Error handling with try-catch or require()
- [ ] Timber logging in all biz functions
- [ ] StateFlow updates use atomic `.update { }`
- [ ] ViewModels created only inside Routes (koinViewModel())
- [ ] Sealed classes for FSM states (GamePhase, UIOverlay, GameDialog)
- [ ] Dialog state via GameDialog sealed interface (not multiple fields)
- [ ] Walk-away button uses mutable list pattern (not var reassignment)
- [ ] Overlay dismissal wrapped with transition handler
- [ ] Tests follow [Function]_[Condition]_[Expected] pattern
- [ ] GameViewModel lifecycle tests included for new ViewModels
- [ ] Timer cleanup handled in onCleared() block
- [ ] WorkManager workers use CoroutineWorker + Koin workerOf() binding
- [ ] Notification permission checked before posting (API 33+)
- [ ] Background tasks handle graceful degradation (silent no-op if denied)
- [ ] New biz/ layer code has test coverage (target: 90%+)

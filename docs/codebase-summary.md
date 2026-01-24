# AI Quiz - Codebase Summary

**Last Updated**: January 23, 2026 | **Generated From**: Codebase analysis with repomix (248 files total)
**Codebase Metrics**: 248 total Kotlin files across 2 modules: :core (19 files), :app (113 biz with 12 subsystems, 113 ui, 40 test) + 2 C++ files | 14,726 LOC biz | 12,835 LOC ui | 11,922 LOC test | ~28K+ total LOC
**Architecture**: Modular MVVM + Clean Architecture (Phase 1: :core extraction) | **Pattern**: Dual FSM (GamePhase + UIOverlay) | **Security**: NDK-obfuscated secrets with XOR encoding
**Stack**: Kotlin 2.3.0 | Compose 2025.12.01 | Koin 4.1.1 (6 modules) | Supabase 3.2.6 | CMake 4.1.2 (NDK) | WorkManager | **Status**: 95% Complete - Modularization Phase 1 + NDK Secrets
**Modularization**: Phase 1 (Jan 23, 2026) - :core module extracted with dispatchers, use cases, utils

---

## 1. Directory Structure

```
ai-quiz/
├── core/                                 [Reusable Core Module - NEW Phase 1]
│   ├── src/main/kotlin/com/creative/aiquiz/core/
│   │   ├── di/                           [CoreModule.kt - Dispatchers, Timber, DataStore]
│   │   ├── dispatchers/                  [QzDispatchers, QzDispatchersImpl, TestDispatchers]
│   │   ├── usecase/                      [UseCase, FlowUseCase - Base classes]
│   │   └── util/                         [NumberFormatting, DeviceIdProvider]
│   └── src/test/                         [Core module tests]
├── secrets/                              [Secrets Module - NDK integration]
│   └── src/main/cpp/                     [CMake + C++ secret bridge]
├── app/src/
│   ├── main/java/com/creative/aiquiz/
│   │   ├── LauncherActivity.kt           [App entry point - NavHost setup, SplashScreen API]
│   │   ├── App.kt                        [Koin DI initialization (6 modules)]
│   │   ├── biz/                          [Business Logic - 113 files, 12 subsystems, 14,726 LOC]
│   │   ├── di/                           [DI Config - 6 Koin modules (core, app, domain, useCase, viewModel, notification)]
│   │   └── ui/                           [UI Layer - 113 files, 100% Compose, 12,835 LOC]
│   ├── main/cpp/                         [DEPRECATED - Moved to :secrets module]
│   ├── test/                             [Unit Tests - 40 files, 736+ test methods, 11,922 LOC]
│   └── res/                              [Resources - 41 drawables, 9 audio, 54 strings]
├── scripts/                              [Build utilities]
│   └── encode-secrets.py                 [Encodes secrets with XOR obfuscation]
├── CLAUDE.md                             [Development guidelines]
└── README.md                             [Project overview]
```

---

## 2. Layer Breakdown

### 2.1 Core Module (:core - 19 Files, Phase 1 NEW)

| Component | Files | Key Classes | Purpose |
|-----------|-------|-----------|---------|
| **DI Configuration** | 1 | CoreModule.kt | Exports QzDispatchers singleton, Timber logger, DataStore setup |
| **Dispatchers** | 3 | QzDispatchers (interface), QzDispatchersImpl, TestDispatchers | Coroutine dispatcher abstraction for testing/production |
| **Use Case Base Classes** | 2 | UseCase<Input, Output> (sealed), FlowUseCase<Input, Output> | Reusable base for domain logic layer (imported by :app) |
| **Utilities** | 3 | NumberFormatting, DeviceIdProvider, + others | Common formatting, device identification |
| **Tests** | 5 | NumberFormattingTest, TestDispatchers, + others | Unit tests for core utilities |

**Migration Impact**: Dispatchers & UseCase base classes moved from `app/biz/` to `core/src/main/` (22 imports updated in :app)

### 2.2 Business Logic Layer (biz/ - 113 Files, 14,726 LOC, 12 Subsystems)

| Subsystem | Files | Key Classes | Purpose |
|-----------|-------|-----------|---------|
| **Game Manager** | 15 | GameManagerImpl (~560 LOC), AnswerProcessor, OverlayController, OverlayQueueManager, QueuedOverlay, GamePhase, UIOverlay | Core orchestration (Dual FSM + popup queue) |
| **Game State** | 8 | GamePhaseTransitions, MoneyCalculator, AnswerRevealState, CurrentGameSession | FSM validation, session holder |
| **User Management** | 8 | UserProfileManager, UserManagerImpl, LevelConfig (~150 LOC, 100 levels), RankConfig (13 tiers) | Profile, XP, levels, ranks |
| **Authentication** | 6 | AuthService, AuthServiceSupabaseImpl, GoogleCredentialAuth | Google OAuth via Credential Manager |
| **Sync Manager** | 4 | SyncManager, SyncManagerImpl, DeviceId, DataStoreManager | Local/remote sync, conflict resolution |
| **Secret Management** | 5 | SecretManager, SecretManagerImpl, NativeSecretBridge, NativeSecretProvider, StaticSecretKey | NDK-obfuscated secrets, reverse-engineering prevention |
| **Lifeline System** | 5 | LifelineHelper, DefaultLifelineHelper, LifelineLogic | 50:50, Audience Poll, AI Assistant |
| **Question Repository** | 6 | QuestionRepository, DefaultQuestionRepository, QuizData, Difficulty | Mock questions, random selection |
| **Leaderboard** | 4 | LeaderboardRepository, LeaderboardManager, LeaderboardEntry | Global rankings, time filters |
| **Audio System** | 4 | AudioManager, AudioManagerImpl, SoundPool, MediaPlayer | SFX + background music |
| **Notification System** | 4 | DailyQuizWorker, DailyNotificationScheduler, NotificationChannelManager, NotificationPermissionHandler | WorkManager, 8 PM scheduling, BigTextStyle |
| **Utilities** | 1 | Timer, Config | Timing utilities (Dispatchers moved to :core) |

**Refactored (Jan 2026)**:
- `GameManagerImpl.kt` (~560 LOC) - Merged orchestrator logic, manages 4 StateFlows directly
- `AnswerProcessor.kt` (119 LOC) - Answer validation, reveal logic, money calculation
- `OverlayController.kt` - UI overlay state management helper
- `GamePhaseTransitions.kt` - FSM graph validation (prevents invalid transitions)
- `MoneyCalculator.kt` - Centralized money ladder logic

### 2.3 UI Layer (ui/ - 113 Files, 12,835 LOC)

| Category | Count | Details |
|----------|-------|---------|
| **Screens (Route pattern)** | 5 | SplashRoute (new Jan 11-12), MenuRoute, GameRoute, LeaderboardRoute, SettingRoute |
| **ViewModels** | 4 | MenuViewModel, GameViewModel, LeaderboardViewModel, SettingViewModel |
| **Dialogs** | 12+ | MoneyLadder, ConfirmWalkAway, AIExplanation, AudiencePoll, etc. (GameDialog sealed interface) |
| **Components (Qzds prefix)** | 40+ | Buttons, avatars, cards, timer, money counter, effects, glitch effect, sync indicator |
| **Theme & Resources** | 6 | Colors, Dimens, TextTypos, Theme, compose resources |
| **Navigation** | 2 | NavRoutes.kt (route definitions), AppNavHost.kt (NavHost setup, SplashRoute) |

### 2.4 Dependency Injection (di/ - 6 Modules)

**Koin configuration** (AppModule.kt + CoreModule.kt):
- **coreModule** (:core): QzDispatchers, DataStoreManager, SupabaseClient, Timber (shared across modules)
- **appModule**: GameManager, UserManager, AudioManager, LeaderboardManager, SyncManager, AuthService, QuestionRepository (15+ singletons)
- **domainModule**: Business logic abstractions (supports use case layer)
- **useCaseModule**: UseCase<> implementations (inherits from :core base classes)
- **viewModelModule**: MenuViewModel, GameViewModel, LeaderboardViewModel, SettingViewModel (factories)
- **notificationModule**: DailyQuizWorker, DailyNotificationScheduler

### 2.5 Tests (test/ - 40 Files, 736+ Test Methods, 11,922 LOC)

| File | LOC | Focus | Test Count |
|------|-----|-------|-----------|
| GameManagerImplTest | 976 | FSM, lifelines, game flow | 85+ |
| GameViewModelTest | 450+ | ViewModel lifecycle, timer cleanup, state | 35+ |
| MenuViewModelTest | 566 | UI state, navigation, auth | 42+ |
| GameDialogMapperTest | 310 | UIOverlay→GameDialog mapping, precedence | 14 |
| SyncManagerImplTest | 576 | Data sync, conflict resolution | 38+ |
| UserProfileManagerImplTest | 412 | Level calc, XP math, rank logic | 28+ |
| LifelineHelperTest | 328 | 50:50, audience poll, AI | 22+ |
| OverlayQueueManagerTest | ~130 | FIFO queue, popup sequencing | 12+ |
| Use Case Tests | 2,000+ | SignIn, SignOut, ObserveAuth, SyncProfile | 100+ |
| NotificationTests | 300+ | WorkManager, scheduling, permissions | 20+ |
| Other Test Files | 3,854+ | Coverage for all 11 subsystems | 400+ |
| **Total** | **11,922** | **Core + ViewModel + notification + comprehensive coverage** | **736+** |

---

## 3. Key Architectural Patterns

### 3.1 Dual FSM (State Management Refactor - Jan 2026)

**GamePhase** (5 states - actual game progression):
```
NotStarted → Loaded → Playing → Answered(wasCorrect) → GameOver
```

**UIOverlay** (7 states - presentation layer):
```
None → Preparing → ShowingQuestion → LifelineActive → ShowingAnswer
                                   → ExplainCorrectAnswer
                                   → ExplainWrongAnswer
```

**Benefit**: Decouples game logic from UI presentation (prevents modal/FSM coupling).

### 3.2 Route Pattern (Compose Navigation)

```kotlin
@Composable
fun GameRoute(navController: NavController) {
    val gameViewModel: GameViewModel = koinViewModel()  // Inside Route
    val gameState by gameViewModel.gameState.collectAsState()
    GameScreen(gameState, onAnswerSelected = { ... })
}
```

**Key**: ViewModel created inside Route via Koin, never as parameter.

### 3.3 Non-Nullable Session

```kotlin
val session: CurrentGameSession = _currentSession.value
// Always safe because session = empty() when uninitialized
if (!session.isInitialized()) return  // Check instead of null
```

### 3.4 StateFlow Separation by Frequency

| Flow | Updates | Purpose |
|------|---------|---------|
| gamePhase | ~5/game | Core logic |
| uiOverlay | ~10-15/game | Modals |
| sessionData | ~20/game | Stats |
| timerData | ~60/sec | 16ms ticks |

---

## 4. File Organization Details

### 4.1 biz/manage/game/ (15 Files - Core Game)

```
GameManager.kt                    [Interface - includes resetGame()]
GameManagerImpl.kt                 [Implementation - 560 LOC, 4 StateFlows, full logic]
AnswerProcessor.kt                [Helper - 119 LOC, answer validation/reveal]
OverlayController.kt               [Helper - UI overlay state management]
OverlayQueueManager.kt             [Queue manager - FIFO popup queue with StateFlow]
QueuedOverlay.kt                   [Data class - overlay + tracking metadata]
GamePhase.kt                       [FSM - 5 core logic states]
UIOverlay.kt                       [FSM - 7 presentation states]
CurrentGameSession.kt              [Session holder with empty() factory]
SessionData.kt                     [Internal session data model]
TimerData.kt                       [Timer state (60fps updates)]
AnswerRevealState.kt               [Animation state machine]
GamePhaseTransitions.kt            [FSM validation]
MoneyCalculator.kt                 [Centralized money logic]
```

### 4.2 biz/manage/user/ (8 Files - User & Level)

```
UserProfileManager.kt              [Interface]
UserProfileManagerImpl.kt           [Implementation]
UserProfile.kt                     [Data class - uid, email, level, xp, avatar]
LevelConfig.kt                     [XP formula - 12 milestone levels with 1.5-5× multipliers]
RankConfig.kt                      [13-tier rank system - Novice → Millionaire Mind]
LevelProgress.kt                   [Level + XP tracking]
UserStats.kt                       [Games played, wins, lifelines used]
BadgeType.kt                       [NORMAL, MINOR, MAJOR, ULTIMATE badge types]
```

### 4.3 biz/service/auth/ (6 Files - Auth)

```
AuthService.kt                     [Interface]
AuthServiceSupabaseImpl.kt          [Supabase OAuth implementation]
GoogleCredentialAuth.kt            [Google Credential Manager integration]
AuthToken.kt                       [JWT wrapper]
AuthSession.kt                     [Session state holder]
CredentialManager.kt               [Google credential handling]
```

### 4.4 ui/component/ (40+ Qzds Components)

```
button/          [QzdsGameButton, QzdsActionButton, QzdsIconButton]
avatar/          [QzdsAvatar, QzdsAvatarLevel]
text/            [QzdsAnimatedText, QzdsMoneyCounter, QzdsTimer]
card/            [QzdsCard, QzdsOptionCard]
dialog/          [GameDialog.kt - sealed interface, content/ - 8 data classes]
effect/          [QzdsGlitchEffect, QzdsSyncIndicator, Animations]
```

**Dialog Structure (Phase 1)**: Sealed interface + content classes pattern:
- `ui/launcher/game/dialog/GameDialog.kt` - Sealed interface with 8 types + Hidden
- `ui/launcher/game/dialog/content/` - 8 content data classes (AIAssistant, AIExplanation, GameEnded, GameVictory, MoneyLadder, ConfirmWalkAway, ConfirmExitGame, WatchAd)
- Single `dialog: GameDialog` field in `GameScreenUiState` provides type-safe rendering

---

## 5. Key Files Reference

| Purpose | File | LOC |
|---------|------|-----|
| **Game Manager** | biz/manage/game/GameManagerImpl.kt | ~560 |
| **Answer Processing** | biz/manage/game/AnswerProcessor.kt | 119 |
| **Overlay Control** | biz/manage/game/OverlayController.kt | ~80 |
| **Overlay Queue Manager** | biz/manage/game/OverlayQueueManager.kt | ~130 |
| **DI Setup** | di/AppModule.kt | 4 modules, 25+ deps |
| **Game Route** | ui/launcher/game/GameRoute.kt | ~80 |
| **Entry Point** | LauncherActivity.kt | ~40 |
| **FSM Validation** | biz/manage/game/GamePhaseTransitions.kt | ~100 |
| **Level Config** | biz/manage/user/LevelConfig.kt | ~150 |

---

## 6. Dependencies (gradle/libs.versions.toml)

**Core**: Kotlin 2.3.0 | Compose BOM 2025.12.01 | Koin 4.1.1
**Backend**: Supabase SDK 3.2.6
**Async**: Coroutines 1.10.2
**Logging**: Timber 5.0.1
**Testing**: JUnit 4, MockK 1.14.7, Turbine 1.2.1

---

## 7. Development Metrics

| Metric | Value |
|--------|-------|
| **Total Files** | 248 (inc. :core module) |
| **Core Module** | 19 files (dispatchers, usecase base, utils, tests) |
| **Business Logic** | 113 files, 14,726 LOC, 11 subsystems |
| **UI Components** | 113 files, 12,835 LOC, 40+ Qzds components |
| **Test Coverage** | 40 files, 736+ methods, 11,922 LOC, 53.56% baseline (biz/ layer) |
| **Total LOC** | ~28,500+ (core + biz + ui + test combined) |
| **Gradle Modules** | 3 (:core library, :secrets library, :app application) |
| **DI Modules** | 6 (core, app, domain, useCase, viewModel, notification) |
| **Koin Singletons** | 25+ managed dependencies |
| **Architecture** | Modular 4-layer MVVM + Clean + UseCase, Dual FSM pattern |
| **UI Framework** | 100% Jetpack Compose 2025.12.01 |
| **Backend** | Supabase 3.2.6 (Auth + Postgrest) |

---

## 8. Modularization Phase 1 (Jan 23, 2026 - NEW)

### 8.1 :core Module Extraction

**Motivation**: Extract reusable components for future feature modules and CI/CD optimization.

**Files Moved**:
- `app/biz/dispatchers/` → `core/src/main/kotlin/com/creative/aiquiz/core/dispatchers/`
- `app/biz/usecase/base/` → `core/src/main/kotlin/com/creative/aiquiz/core/usecase/`
- Device utilities → `core/src/main/kotlin/com/creative/aiquiz/core/util/`

**Files Removed**:
- `app/src/main/cpp/CMakeLists.txt` (moved to :secrets module)
- `app/src/main/cpp/secrets.cpp` (moved to :secrets module)
- `app/src/main/java/com/creative/aiquiz/biz/service/secret/` (5 secret-related files - moved to :secrets)
- `app/src/test/java/com/creative/aiquiz/biz/service/secret/SecretManagerImplTest.kt`

**Import Updates**: 22 files refactored with new import paths for QzDispatchers, UseCase, FlowUseCase

**Gradle Changes**:
- `settings.gradle.kts`: Added `include(":core")` and `include(":secrets")`
- `app/build.gradle.kts`: Added `implementation(project(":core"))` and `implementation(project(":secrets"))`
- `build.gradle.kts`: Root configuration updated

**DI Impact**: CoreModule moved to `:core`, re-exported by :app's AppModule for transparent usage

**Result**: :core ready for feature module reuse (payments, offline, analytics, etc.)

---

## 9. Recent Refactoring (Jan 2026 - Pre-Modularization)

**GameOrchestrator Merger** (COMPLETE - Jan 10):
- Merged `GameOrchestrator.kt` (489 LOC) into `GameManagerImpl.kt` (~560 LOC)
- Eliminated triple-layer redundancy (interface → facade → orchestrator)
- Added `resetGame()` to `GameManager` interface
- Kept `AnswerProcessor` and `OverlayController` as focused helpers
- 4 StateFlows (gamePhase, uiOverlay, sessionData, timerData) now managed directly
- Tests consolidated: 46 orchestrator tests → ~50 merged tests in GameManagerImplTest

**Dialog Mapper Implementation** (COMPLETE):
- `buildGameDialog()` in GameScreenMapper.kt (~140 LOC) - Maps UIOverlay + GamePhase to GameDialog
- UIOverlay-first precedence documented (overlays take precedence over phase dialogs)
- `GameDialogMapperTest.kt` (310 LOC) - 14 unit tests for mapper coverage

**Sealed Dialog State Refactor** (COMPLETE):
- `GameDialog.kt` (52 LOC) - Sealed interface with 8 dialog types + Hidden state
- Single `dialog: GameDialog` field in `GameScreenUiState`
- Compiler-enforced exhaustiveness checks on dialog rendering

**Popup Queue System Phase 1** (COMPLETE - Jan 10):
- `OverlayQueueManager.kt` (~130 LOC) - FIFO queue with synchronized access, StateFlow currentOverlay
- `QueuedOverlay.kt` (18 LOC) - Data class wrapper with id, overlay, timestamp
- `OverlayQueueManagerTest.kt` (NEW) - Unit tests for queue operations
- Enables future multi-popup handling (stacked dialogs, sequential notifications)

**Walk-Away Button Fix** (Jan 11):
- Restored walk-away button using mutable list pattern for option state management
- Commit: `3d959e7`

**Overlay Dismissal Refactor** (Jan 11):
- Wrapped overlay dismissal with transition handler for smooth state transitions
- Commit: `27a8028`

**GameViewModel Tests** (Jan 11):
- Added comprehensive GameViewModel unit tests (450+ LOC)
- Covers ViewModel lifecycle, timer cleanup, state updates
- Commit: `36eda7d`

**Timer API Migration** (Jan 11):
- Fixed timer API migration in unit tests
- Simplified scope management (commit: `c99e66e`)
- Commit: `dc89691`

**Result**: Robust architecture with walk-away button restored, improved overlay transitions, comprehensive ViewModel testing, standardized timer APIs.

**Daily Notifications** (Jan 8-13):
- `DailyQuizWorker.kt` - CoroutineWorker with random question fetching, BigTextStyle formatting
- `DailyNotificationScheduler.kt` - WorkManager periodic task at 8 PM (24-hour interval)
- `NotificationChannelManager.kt` - Android 8+ channel creation with HIGH priority
- `NotificationPermissionHandler.kt` - API 33+ runtime permission checks
- Features: Question content in notification body, options formatted A-D, click opens LauncherActivity
- Debug: 5-second delay override via BuildConfig for testing

**SplashScreen API** (Jan 11-12):
- `LauncherActivity.kt` - `installSplashScreen()` call before setContent() (cold start optimization)
- `SplashRoute.kt`, `SplashViewModel.kt` - AndroidX SplashScreen integration
- Pre-Android 12 support: Centered icon display via windowBackground drawable
- Result: Seamless branded loading screen before app initialization

---

## 10. Agent Framework (New - Jan 22, 2026)

### 9.1 Claude Agents Deployed (`~/.claude/agents/`)

| Agent | Purpose | Model | Status |
|-------|---------|-------|--------|
| kotlin-composable-reviewer | Compose recomposition & stability analysis | sonnet | Active |
| kotlin-composable-previewer | Generate @Preview functions | haiku | Active |
| strict-kotlin-reviewer | Architecture, security, performance review | sonnet | Active |
| unit-test-agent | JUnit4/MockK/Turbine test generation | sonnet | Active |
| android-debugger | Logcat, crash, ANR debugging | sonnet | Active |
| gradle-doctor | Dependency analysis, build optimization | haiku | Active |
| kotlin-refactorer | Code refactoring, idiom patterns | sonnet | Active |
| compose-performance | Recomposition profiling, UI performance | sonnet | Active |

**Phase 01 Status**: COMPLETE - Code review score 8.5/10 ✅

**Phase 02 (Complete)**: 8 production-ready Claude skills deployed to ~/.claude/skills/ (Jan 22, 2026)
  - android-gradle: Build/test/coverage automation
  - android-adb: Device management & logcat
  - android-project: Package/module navigation
  - android-supabase: Supabase auth/database patterns
  - android-firebase: Firebase analytics/crashlytics
  - android-release: Signing/bundling/deployment
  - android-admob: AdMob integration patterns
  - mobile-development: Best practices & patterns reference

---

## 10.2 NDK Secret Management Layer (New - Jan 22, 2026)

**Location**: `app/src/main/cpp/` + `biz/service/secret/`
**Files**: 5 Kotlin + 2 C++ files + 1 Python script

### NDK Architecture

```
┌─────────────────────────────────────┐
│  Kotlin SecretManager Interface      │
│  (getSupabaseUrl, getSupabaseKey)    │
├─────────────────────────────────────┤
│  NativeSecretBridge (JNI)            │
│  System.loadLibrary("aiquiz-secrets")│
├─────────────────────────────────────┤
│  C++ secrets.cpp (XOR-Encoded)       │
│  Static obfuscated strings           │
└─────────────────────────────────────┘
```

### Key Classes

| Class | Purpose |
|-------|---------|
| **SecretManager** | Interface contract for secret retrieval |
| **SecretManagerImpl** | Delegates to NativeSecretBridge or StaticSecretKey fallback |
| **NativeSecretBridge** | JNI bridge with `external` methods for C++ calls |
| **NativeSecretProvider** | Interface for secret retrieval (getSupabaseUrl, getSupabaseKey, getGoogleClientId) |
| **StaticSecretKey** | Fallback static secret holder if NDK fails |

### C++ Implementation

**CMakeLists.txt** (4.1.2):
- Builds shared library `libaiquiz-secrets.so`
- Links Android NDK library + logging

**secrets.cpp**:
- JNI exports: `getSupabaseUrl()`, `getSupabaseKey()`, `getGoogleClientId()`
- XOR-encoded secret strings (obfuscated at compile time)
- Returns decoded strings at runtime

### Build Process

1. **Encode Secrets** (scripts/encode-secrets.py):
   ```bash
   python3 scripts/encode-secrets.py
   # Generates XOR-encoded constants for secrets.cpp
   ```

2. **Gradle Build**:
   - CMake automatically builds NDK library during APK assembly
   - Library packaged in APK native libs (app/build/intermediates/cxx/)

3. **Runtime**:
   - `NativeSecretBridge` loads library via `System.loadLibrary("aiquiz-secrets")`
   - JNI calls decode XOR-encoded secrets
   - Fallback uses StaticSecretKey if bridge fails

### Security Model

- **Secrets not in code**: XOR-encoded, not readable via decompilation
- **JNI isolation**: C++ layer adds obfuscation layer beyond Java reflection
- **Reverse engineering prevention**: Compiled NDK library (`.so` file) harder to analyze than bytecode
- **Fallback mechanism**: Static secrets available if NDK fails to load (non-production)

### Protected Secrets

- Supabase URL
- Supabase Anon Key
- Google Server Client ID

---

## 11. Known Limitations

- **Mock Questions**: Placeholder data (needs real Vietnamese questions)
- **Audio Files**: 4-byte placeholders (needs real MP3 replacements)
- **Instrumented Tests**: UI automation tests planned for Phase 2
- **i18n**: Infrastructure ready, English only currently


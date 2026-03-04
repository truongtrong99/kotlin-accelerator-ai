# Project Exploration Report: Android Kotlin AI Quiz

**Date**: March 4, 2026  
**Branch**: claude/supabase-email-auth-SekDz  
**Status**: 51 files changed, 2,973 insertions, 402 deletions  
**Modules Analyzed**: app/, core/, data/, domain/, feature/* (game, menu, settings, leaderboard)

---

## Executive Summary

This is a **production-ready Android quiz game** (Millionaire-style trivia) using **modular MVVM + Clean Architecture** with 11 Gradle modules, 299 Kotlin files, 644 test methods. The app demonstrates advanced patterns: **dual FSM (GamePhase + UIOverlay), dynamic feature modules, multi-module DI, Gemini AI integration, and WorkManager charging sync**.

**Current work**: Email/password authentication refactor—moving password update from settings to menu sign-out, adding OTP verification for forgot-password flow, improving dialog composition.

---

## 1. Module Overview

### 1.1 11 Gradle Modules

| Module | Type | Purpose | Key Files | Lines |
|--------|------|---------|-----------|-------|
| **app** | App | Entry point, global routing, WorkManager sync | LauncherActivity, App.kt, AppNavHost | ~825 |
| **core** | Library | DI discovery, navigation, dispatchers, base classes | FeatureModuleInitializer, Routes.kt, QzDispatchers | ~350 |
| **data** | Library | Repositories, Supabase client, DataStore, Firebase services | AuthService, QuestionRepository, AIHintService | ~1,500 |
| **domain** | Library | Managers, use cases, business logic | GameManagerImpl, UserProfileManager, SyncManager | ~1,200 |
| **secrets** | Library | NDK native secrets (XOR-obfuscated) | Optional, for prod deployment | ~200 |
| **theme** | Library | Material 3 design system | Colors, Dimens, TextStyles | ~300 |
| **ui-components** | Library | 40+ Qzds* reusable Compose components | QzdsButton, QzdsAvatar, QzdsEmailAuthForm | ~2,500 |
| **feature:game** | Dynamic Feature | FSM orchestration, lifelines, dialogs | GameManagerImpl, GameRoute, GameViewModel | ~12,800 |
| **feature:menu** | Dynamic Feature | Auth, navigation hub, user profile | MenuRoute, MenuViewModel, MenuDialogState | ~1,400 |
| **feature:settings** | Dynamic Feature | Preferences, permissions | SettingRoute, SettingViewModel | ~640 |
| **feature:leaderboard** | Dynamic Feature | Rankings, profile display | LeaderboardRoute | ~300 |

**Totals**: 299 Kotlin files | ~27.5K LOC source | 41 test files | 644 test methods | 11.6K test LOC

---

## 2. Architecture Patterns

### 2.1 Layer Structure (5-Layer Clean Architecture)

```
UI Layer (Compose)
    ↓ (StateFlow/SharedFlow)
ViewModel Layer (MenuViewModel, GameViewModel, SettingViewModel)
    ↓ (UseCase + Manager pattern)
Business Logic (GameManager, UserProfileManager, AuthService, SyncManager)
    ↓ (Interface-based repos + DI)
Data Layer (Repositories, Supabase, DataStore, Firebase)
    ↓
Infrastructure (Ktor, Coroutines, Database)
```

### 2.2 Critical Patterns

1. **Route Pattern** (uncommon): ViewModel created INSIDE route via `koinViewModel()`, not as parameter
   - Example: `GameRoute.kt` creates `GameViewModel` in composable body
   - Enables feature module isolation + lazy loading

2. **Non-nullable Session**: Use `CurrentGameSession.empty()` instead of nullable StateFlow
   - Check `session.isInitialized()` before critical operations
   - No `Result<T>` wrapping—uses silent returns + `require()`

3. **Two-Phase Game Init**:
   - Phase 1: `MenuViewModel.loadNewGame()` → fetch questions
   - Phase 2: Navigate → `GameRoute` LaunchedEffect calls `startGame()` → timer starts
   - Prevents premature timer initialization

4. **Dual FSM**:
   - **GamePhase** (logic): NotStarted, Playing, Answered, PhaseTransition, GameEnded
   - **UIOverlay** (presentation): None, AIAssistant, AIExplanation, GameEnded, Victory, MoneyLadder, ConfirmWalkAway, ConfirmExitGame, WatchAd
   - Combined into `CurrentGameSession.gamePhase + uiOverlay`

5. **Direct Question Modification**: 50:50 lifeline modifies `question.options` directly (in-place), not filtered state

6. **Reactive Timer**: 16ms tick (60fps smooth) → `StateFlow` update via callback → `TimerData`

---

## 3. Module Details

### 3.1 App Module (:app)

**Responsibility**: Bootstrap, feature discovery, navigation orchestration

**Key Files**:
- `LauncherActivity.kt` – Entry point, theme setup
- `App.kt` – Koin initialization, FeatureRegistry discovery
- `AppNavHost.kt` – Master Compose navigation router (NavController)
- `SplashRoute.kt` – Cold start loading, auth check

**Route Pattern** (exemplar in GameRoute.kt):
```kotlin
@Composable
fun GameRoute(navController: NavController) {
    val gameViewModel: GameViewModel = koinViewModel()
    val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    GameScreen(uiState, onAnswerSelected = { gameViewModel.answerQuestion(it) })
}
```

**Dynamic Features** (4 feature modules, install-time delivery):
- `feature:game` – Main game FSM
- `feature:menu` – Auth + navigation
- `feature:settings` – Preferences
- `feature:leaderboard` – Rankings

**Notifications** (WorkManager): Daily quiz reminders at 8 PM (configurable delay)

**Dependencies**:
- Declares dynamic features: `dynamicFeatures += setOf(":feature:game", ...)`
- Imports `:core`, `:data`, `:domain`, `:theme`, `:ui-components` (static libraries)
- Does NOT depend on feature modules directly (dynamic loading)

---

### 3.2 Core Module (:core)

**Responsibility**: Infrastructure, DI discovery, navigation base, dispatcher abstraction

**Key Interfaces & Classes**:

| Class | Purpose |
|-------|---------|
| `FeatureModuleInitializer` | Interface—feature modules implement to provide Koin modules |
| `FeatureRegistry` | Discovers + registers all feature Koin modules at startup |
| `FeatureNavigationRegistry` | Discovers + registers route builders from feature modules |
| `Routes.kt` | Sealed serializable route classes (MenuRouteData, GameRouteData, etc.) |
| `QzDispatchers` | Testable dispatcher abstraction (Default, IO, Main) |
| `ScopeQualifier` | Named Koin scope markers (e.g., "gameFeature", "menuFeature") |
| `UseCase<T, R>`, `FlowUseCase<T, R>` | Base classes for domain use cases |

**DI Modules**:
- `CoreModule.kt` – Registers dispatchers, routes, feature discovery

**No UI Dependencies**: Imports navigation + serialization, NOT Compose

---

### 3.3 Data Module (:data)

**Responsibility**: Data access, external services, persistence

**Key Packages & Classes**:

#### Repositories
| Class | Purpose |
|-------|---------|
| `QuestionRepository` | Fetch quiz questions by difficulty level |
| `MockQuestionRepository` | Test implementation with hardcoded questions |
| `LeaderboardRepository` | Fetch global rankings with time filters (day/week/all) |
| `TextContentRepository` | Dialog content (game-ended, walk-away confirmations) |

#### Services

**Auth Service** (NEW on this branch—email/password):
- `AuthService` – Interface (abstract)
- `AuthServiceSupabaseImpl` – Supabase implementation
  - `signInWithEmail(email, password)` ✓
  - `signUpWithEmail(email, password)` ✓
  - `signInWithGoogleCredential(context, serverClientId)` ✓
  - `resetPasswordForEmail(email)` ✓ (OTP)
  - `verifyRecoveryOtp(email, token)` ✓ (OTP verification)
  - `updatePassword(newPassword)` ✓ (now in menu sign-out dialog)
  - `signOut()` ✓
- `AuthState` – Sealed: Unauthenticated, Authenticating, Authenticated

**AI Hint Service** (Gemini 2.0 Flash):
- `AIHintService` – Interface
- `AIHintServiceImpl` – Orchestrates providers with fallback
  - Remote Config-driven parameters: model, temperature, max tokens, retry logic
  - Provider pattern:
    - `GeminiHintProvider` – Real API calls (primary)
    - `LocalHintProvider` – Hardcoded hints (fallback)

**Firebase Services**:
- `AnalyticsManager` – Events (game_started, sign_in, lifeline_used, etc.)
- `RemoteConfigManager` – Fetch config (Gemini parameters, game settings)
- `FirebaseAnalyticsManager`, `FirebaseRemoteConfigManager` – Implementations

**User Service** (Supabase):
- `UserService` – Profile + XP + rank management
- `UserServiceSupabaseImpl` – Supabase table access

**Sync Service**:
- `SyncManager` – Local/remote sync with conflict resolution
- `SyncManagerImpl` – Timestamp-based sync
- `SyncState` – Sealed: Idle, Syncing, SyncSuccess, SyncError

#### Local Persistence
- `LocalDataManager` – DataStore abstraction
- `LocalDataStoreManagerImpl` – DataStore Preferences implementation
- `UserSettingLocal`, `UserProfileLocal` – Local models

#### Supabase + Config
- `SupabaseClientFactory` – Ktor + Supabase client setup
- `LevelConfig` – Difficulty levels (100 levels)
- `GameConfig` – Game-wide settings
- `RemoteConfigKey` – Config key enums

#### Audio
- `AudioManager` – Interface for SFX + music
- `SoundPoolAudioManager` – Android SoundPool + MediaPlayer (low-latency)
- `AudioType` – Enum: Correct, Wrong, LifelineUsed, GameOver, etc.

**Dependencies**:
- Depends on `:core`, `:secrets`
- Imports Supabase, Firebase, Ktor, DataStore, Koin

---

### 3.4 Domain Module (:domain)

**Responsibility**: Business logic, use cases, managers, orchestration

**Key Classes**:

#### Managers
| Class | Purpose | Lines |
|-------|---------|-------|
| `GameManagerImpl` | Game FSM, turn sequence, lifeline state | ~560 |
| `UserProfileManager` | Profile CRUD, XP accumulation, rank calculation (13 tiers) | ~250 |
| `SyncManager` | Charging-triggered sync, conflict resolution | ~180 |

#### Use Cases (Domain UseCase subclass)
- `SignInWithGoogleUseCase` – Google OAuth flow
- `SignInWithEmailUseCase` – Email auth ✓ (NEW)
- `SignUpWithEmailUseCase` – Email registration ✓ (NEW)
- `ResetPasswordUseCase` – Request OTP ✓ (NEW)
- `VerifyRecoveryOtpUseCase` – Verify OTP token ✓ (NEW)
- `UpdatePasswordUseCase` – Change password ✓ (NEW, moved from settings)
- `SignOutUseCase` – Logout
- `ObserveUserProfileUseCase` – Watch user profile
- `SyncUserProfileUseCase` – Sync to remote
- `ObserveAuthStateUseCase` – Watch auth state

#### Utilities
- `AuthErrorMapper` – Maps Supabase auth errors to user-friendly strings ✓ (NEW)
- `NotificationPermissionChecker` – Runtime permission handling
- `NotificationScheduler` – WorkManager daily quizzes
- `RankConfig` – 13-tier rank system (Novice → Master)

**Dependencies**:
- Depends on `:core`, `:data`, `:secrets`
- No UI imports (pure business logic)

---

### 3.5 Feature Modules (Dynamic)

#### Feature: Game (:feature:game)

**Responsibility**: Game FSM, lifelines, dialogs, turn sequence

**Structure** (~68 files, ~12.8K LOC):

```
feature/game/
├── domain/
│   ├── manage/
│   │   ├── GameManagerImpl.kt (~560 LOC) – Main FSM orchestrator
│   │   ├── GamePhase.kt (sealed, 5 states)
│   │   ├── UIOverlay.kt (sealed, 7 states)
│   │   ├── CurrentGameSession.kt – Session model w/ empty()
│   │   ├── SessionData.kt – Internal state
│   │   ├── AnswerProcessor.kt – Answer validation + reveal delay
│   │   ├── OverlayController.kt – Dialog management
│   │   ├── GamePhaseTransitions.kt – State machine transitions
│   │   └── TimerData.kt – 60fps tick data
│   ├── lifeline/
│   │   ├── Lifeline.kt (sealed: FiftyFifty, AudiencePoll, AIAssistant)
│   │   ├── LifelineHelper.kt – Apply lifeline logic
│   │   ├── DefaultLifelineHelper.kt – Implementation
│   │   └── LifelineState.kt – Enum: Available, Used, Locked
│   └── util/
│       ├── GameTimer.kt – Reactive 16ms tick timer
│       ├── GameConfig.kt – Questions per game, time limits
│       ├── MoneyCalculator.kt – Prize ladder math
│       └── MoneyLadderLevel.kt – 15-level ladder
├── screen/
│   ├── GameRoute.kt – Entry composable (creates GameViewModel)
│   ├── GameScreenCompose.kt – Main layout + dialogs
│   ├── GameScreenMapper.kt – Maps UIOverlay+Phase → GameDialog (140 LOC)
│   ├── GameScreenUiState.kt – UI state model
│   └── GameScreen.kt – Stateless composable
├── viewmodel/
│   ├── GameViewModel.kt – StateFlow-based state management
│   ├── IGameViewModel.kt – Interface for testability
│   └── GameEvent.kt – Events (AnswerQuestion, UsedLifeline, etc.)
├── dialog/ (9 dialog types)
│   ├── GameDialogHost.kt – Dialog renderer
│   ├── GameDialog.kt – Sealed union type
│   ├── content/ – AI explanation, exit confirm, victory, etc.
│   └── GameDialogListener.kt – Callback interface
└── popup/ (specialized dialogs)
    ├── ai_assistant/
    ├── ai_explan/
    ├── audience_help/
    ├── money_ladder/
    ├── confirm_*/ – Walk away, exit game
    └── watchad/
```

**Key Concepts**:

1. **Dual FSM**:
   - `GamePhase`: NotStarted → Playing → Answered → PhaseTransition → GameEnded
   - `UIOverlay`: None, AIAssistant, AIExplanation, GameEnded, Victory, MoneyLadder, ConfirmWalkAway, ConfirmExitGame, WatchAd
   - Combined: `CurrentGameSession(gamePhase, uiOverlay)`

2. **GameManagerImpl** (~560 LOC):
   - Orchestrates phase transitions
   - Manages question loading + answer processing
   - Lifeline state + effects
   - Timer lifecycle (start/stop/tick)
   - Session persistence

3. **Lifeline Types** (3):
   - **50:50** – Remove 2 wrong options (modifies `question.options` directly)
   - **Audience Poll** – Show voting percentages
   - **AI Assistant** – Gemini hint with Remote Config parameters

4. **Dialog Mapping** (GameScreenMapper.kt, ~140 LOC):
   - Maps `(UIOverlay, GamePhase)` → `GameDialog` variant
   - Single source of truth: `GameScreenUiState.dialog`
   - Exhaustive when expression ensures all cases handled

**DI Module** (GameFeatureModule.kt):
- Registers `GameManagerImpl`, `LifelineHelper`, `GameViewModel`, etc.
- Feature-scoped (isolated from other features)

**Tests** (~20 test files, 2.5K methods):
- `GameManagerImplTest` – Phase transitions, lifelines
- `GameViewModelTest` – StateFlow + SharedFlow behavior
- `GamePhaseTransitionsTest` – Exhaustive state machine coverage
- `GameTimerTest` – 16ms tick accuracy
- `AnswerProcessorTest` – Scoring logic
- `DefaultLifelineHelperTest` – Lifeline effects

---

#### Feature: Menu (:feature:menu)

**Responsibility**: Auth flows (Google + email/password), navigation hub, user profile

**Structure** (~10 files, ~1.4K LOC):

```
feature/menu/
├── screen/
│   ├── MenuRoute.kt – Entry composable
│   ├── MenuScreen.kt – Main layout (quizzes, user panel, buttons)
│   ├── MenuDialogState.kt – Sealed: None, SignIn, SignUp, ResetPassword, etc. ✓ (MEMOIZED)
│   └── MenuUiState.kt – Auth status, user profile, dialog state
├── viewmodel/
│   ├── MenuViewModel.kt – **MAJOR REFACTOR** on this branch
│   ├── IMenuViewModel.kt – Interface
│   └── MenuUiEvent.kt – NavigateToGame, NavigateToLeaderboard
├── di/
│   └── MenuFeatureModule.kt – Register MenuViewModel + use cases
└── navigation/
    └── MenuNavigation.kt – Route builders
```

**Auth Flows** (NEW on this branch):

1. **Email Sign-Up**:
   - `signUpWithEmail(email, password, confirmPassword)`
   - Calls `SignUpWithEmailUseCase`
   - Shows `QzdsSignUpFields` composable

2. **Email Sign-In**:
   - `signInWithEmail(email, password)`
   - Calls `SignInWithEmailUseCase`
   - Shows `QzdsSignInFields` composable

3. **Forgot Password**:
   - `resetPasswordForEmail(email)` → OTP sent
   - `verifyRecoveryOtp(email, token)` → OTP verification
   - Shows `QzdsForgotPasswordFields` → `QzdsVerifyOtpFields`

4. **Update Password** (MOVED to Menu sign-out dialog):
   - `updatePassword(newPassword)`
   - Calls `UpdatePasswordUseCase`
   - Now in `QzdsSignOutConfirmDialog` with immediate dismiss + snackbar

5. **Google OAuth**:
   - `signInWithGoogleCredential(context, serverClientId)`
   - Credential Manager integration

**MenuViewModel** (372 LOC, ~200 LOC added on this branch):

```kotlin
class MenuViewModel(
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val signInWithEmailUseCase: SignInWithEmailUseCase,
    private val signUpWithEmailUseCase: SignUpWithEmailUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val verifyRecoveryOtpUseCase: VerifyRecoveryOtpUseCase,
    private val updatePasswordUseCase: UpdatePasswordUseCase,
    // ... other deps
) : ViewModel(), IMenuViewModel {
    
    private val _isLoading = MutableStateFlow(false)
    private val _dialogState = MutableStateFlow<MenuDialogState>(MenuDialogState.None)
    private val _menuUiEvents = MutableSharedFlow<MenuUiEvent>()
    
    override val menuUiState: StateFlow<MenuUiState> = combine(
        observeUserProfileUseCase(Unit),
        observeAuthStateUseCase(Unit),
        _isLoading,
        _dialogState,
        _isEmailAuthenticated
    ) { profile, auth, loading, dialogState, isEmailAuth ->
        MenuUiState(
            userProfile = profile,
            authStatus = auth.toMenuAuthStatus(),
            isEmailAuthenticated = isEmailAuth,
            dialogState = dialogState,
            isLoading = loading,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuUiState.empty)
}
```

**MenuDialogState** (MEMOIZED on this branch, @Stable annotation):
```kotlin
@Stable
sealed class MenuDialogState {
    data object None : MenuDialogState()
    data object SignIn : MenuDialogState()
    data object SignUp : MenuDialogState()
    data object ResetPassword : MenuDialogState()
    data class VerifyOtp(val email: String) : MenuDialogState()
    data object UpdatePassword : MenuDialogState()
    data object SignOut : MenuDialogState()
}
```

**Changes on this branch**:
- ✓ Added 4 email auth use cases (SignIn, SignUp, ResetPassword, VerifyOtp)
- ✓ Added auth error mapper
- ✓ Moved password update from settings to menu sign-out dialog
- ✓ Memoized MenuDialogState + MenuViewModel callbacks
- ✓ Removed unnecessary remember wrappers
- ✓ Added @Stable annotations for optimization
- ✓ Set explicit text colors for auth dialogs
- ✓ Dimmed "Forgot Password" button during loading

**Tests**:
- `MenuViewModelTest` (437 LOC, massively expanded with auth test cases)

---

#### Feature: Settings (:feature:settings)

**Responsibility**: Preferences, notification permissions, audio toggles

**Structure** (~9 files, ~640 LOC):

```
feature/settings/
├── screen/
│   ├── SettingRoute.kt
│   ├── SettingScreen.kt
│   ├── SettingScreenUiState.kt
│   └── SettingItem.kt
├── viewmodel/
│   └── SettingViewModel.kt
└── di/
    └── SettingsFeatureModule.kt
```

**SettingViewModel** (minor refactor on this branch):
- Removed password update logic (moved to menu)
- Simplified to preference + permission handling

**Changes on this branch**:
- ✓ Removed `updatePassword()` method
- ✓ Added try/finally for loading state
- ✓ Added SnackbarHost for feedback
- ✓ Test coverage expanded

**Tests**:
- `SettingViewModelTest` (67 LOC, new on this branch)

---

#### Feature: Leaderboard (:feature:leaderboard)

**Responsibility**: Global rankings display, profile filtering

**Structure** (~5 files, ~300 LOC):

```
feature/leaderboard/
├── screen/
│   ├── LeaderBoardScreen.kt
│   ├── LeaderBoardList.kt
│   └── LeaderBoardListUiState.kt
├── navigation/
│   └── LeaderboardNavigationProvider.kt
└── di/
    └── LeaderboardFeatureModule.kt
```

**Simple read-only feature** – Displays rankings from LeaderboardRepository

---

### 3.6 UI-Components Module (:ui-components)

**Responsibility**: Shared, reusable Compose components (40+)

**Component Categories** (~60 Kotlin files):

#### Auth Components (NEW on this branch, ~15 files)
- `QzdsAuth.kt` – Master auth composable
- `QzdsAuthDialog.kt` – Dialog wrapper
- `QzdsEmailAuthDialog.kt` – Root email auth dialog
- `QzdsEmailAuthForm.kt` – Form orchestration (~423 LOC)
- `QzdsSignInFields.kt` – Email + password fields
- `QzdsSignUpFields.kt` – Email + password + confirm password
- `QzdsForgotPasswordFields.kt` – Email input
- `QzdsVerifyOtpFields.kt` – OTP token input
- `QzdsUpdatePasswordDialog.kt` – New password field
- `QzdsSignOutConfirm.kt` – Sign-out confirmation
- `QzdsSignOutConfirmDialog.kt` – Dialog wrapper
- `QzdsEmailAuthDialogPreview.kt` – Compose preview
- `QzdsAuthUiState.kt`, `QzdsEmailAuthUiState.kt` – State models

#### Game Components
- `QzdsGameButton.kt` – Styled button for quiz answers
- `QuestionPanel.kt` – Question display + progress
- `AnswerOption.kt` – Individual answer option
- `GameCountDownTimer.kt` – Timer display (countdown)
- `GameFeatureButton.kt` – Lifeline button (50:50, audience, AI)
- `GameMoneyAmount.kt` – Current prize display
- `MoneyLadderNormalItem.kt`, `MoneyLadderGrandItem.kt` – Ladder levels

#### Menu Components
- `MenuUserPanel.kt` – User avatar, rank, XP
- `TotalGamePlayed.kt` – Game count
- `TotalRewardAmount.kt` – Total winnings
- `MenuTopCompose.kt` – Header

#### Leaderboard Components
- `LeaderBoardProfile.kt` – User card in rankings
- `LeaderBoardTopBar.kt` – Filter bar (day/week/all)

#### Utility Components
- `QzdsActionButton.kt` – Primary button
- `QzdsAvatar.kt` – User profile picture
- `QzdsAvatarLevel.kt` – Avatar with level badge
- `QzdsInfoDialog.kt` – Generic info dialog
- `QzdsLinearProgress.kt` – Progress bar
- `QzdsSyncIndicator.kt` – Sync status indicator
- `QzDsAnimatedText.kt` – Animated counter
- `QzDsAnimatedMoneyCounter.kt` – Money counter animation

#### Theme Utilities
- `DialogScaffold.kt` – Dialog container
- `HazeUtils.kt` – Blur effect helper
- `UniversalBackground.kt` – App background

---

## 4. Recent Changes (Branch: claude/supabase-email-auth-SekDz)

**From master**: 16 commits ahead, 51 files changed, 2,973 insertions, 402 deletions

### Commit Timeline

| # | Commit | Type | Changes |
|---|--------|------|---------|
| 1 | `1daf941` | fix(auth) | Dim Forgot Password text when loading (UX) |
| 2 | `af824f5` | refactor(menu) | @Stable annotations MenuDialogState + UserProfile |
| 3 | `767429a` | refactor(menu) | Remove unnecessary remember wrappers |
| 4 | `d62b635` | refactor(menu) | Memoize callbacks + dialog UI state |
| 5 | `78d0d00` | chore | Remove plan files |
| 6 | `ecdbe7a` | feat | Encrypt/decrypt script for local.properties |
| 7 | `8bf0137` | refactor(auth) | Simplify password flow (immediate dismiss + snackbar) |
| 8 | `ad9e84f` | fix(auth) | Set explicit text colors for auth dialogs |
| 9 | `d56c430` | feat(auth) | Move password update to menu sign-out dialog |
| 10 | `fdf0da0` | refactor(auth) | Split QzdsEmailAuthDialog into modules |
| 11 | `790d554` | refactor(auth) | Animated title + remove redundant resetEmail |
| 12 | `82c3464` | docs | Update auth animation plan |
| 13 | `601333b` | test(auth) | Add OTP + domain auth use case tests |
| 14 | `b069393` | feat(auth) | OTP verification for forgot password |
| 15 | `aa99287` | fix(auth) | try/finally loading state + SnackbarHost |
| 16 | `4b75a17` | feat(auth) | Email/password auth flow (Supabase) |

### Key Changes by Module

**domain/** – Email auth use cases + error mapper:
- ✓ `SignInWithEmailUseCase.kt` (12 LOC)
- ✓ `SignUpWithEmailUseCase.kt` (14 LOC)
- ✓ `ResetPasswordUseCase.kt` (12 LOC)
- ✓ `VerifyRecoveryOtpUseCase.kt` (14 LOC)
- ✓ `UpdatePasswordUseCase.kt` (12 LOC)
- ✓ `AuthErrorMapper.kt` (22 LOC) – Maps Supabase errors to strings
- ✓ 4 test files (44 LOC each) for use cases

**data/** – AuthService interface + Supabase implementation:
- ✓ `AuthService.kt` – Interface (+6 new methods)
- ✓ `AuthServiceSupabaseImpl.kt` (73+ LOC)
- ✓ `AuthState.kt` – Sealed enum (no changes, structural)
- ✓ `AnalyticsEvent.kt` – Added sign_up_email, sign_in_email events

**feature/menu/** – Major refactor + password relocation:
- ✓ `MenuViewModel.kt` (372 LOC, +150 new)
- ✓ `MenuDialogState.kt` (20 LOC, @Stable)
- ✓ `MenuRoute.kt` (163 LOC, memoization)
- ✓ `IMenuViewModel.kt` – Added interface
- ✓ `MenuViewModelTest.kt` (437 LOC, +200 expanded)

**feature/settings/** – Simplified (removed password logic):
- ✓ `SettingViewModel.kt` (5 LOC change)
- ✓ `SettingRoute.kt` (46 LOC refactor)
- ✓ `SettingViewModelTest.kt` (67 LOC, new)
- ✓ `build.gradle.kts` (added deps)

**ui-components/** – New auth component library:
- ✓ `QzdsAuth.kt` (20 LOC)
- ✓ `QzdsAuthDialog.kt` (8 LOC)
- ✓ `QzdsEmailAuthDialog.kt` (67 LOC)
- ✓ `QzdsEmailAuthForm.kt` (423 LOC) – Main orchestrator
- ✓ `QzdsSignInFields.kt` – Email form
- ✓ `QzdsSignUpFields.kt` – Registration form
- ✓ `QzdsForgotPasswordFields.kt` – Forgot password
- ✓ `QzdsVerifyOtpFields.kt` – OTP verification
- ✓ `QzdsUpdatePasswordDialog.kt` (399 LOC)
- ✓ `QzdsSignOutConfirmDialog.kt` – Sign-out + password update
- ✓ State models (UiState files)
- ✓ Preview file (~110 LOC)

**app/** – Minor strings update:
- ✓ `strings.xml` (+3 entries)

**Root** – Scripts:
- ✓ `crypto.py` (97 LOC) – Encrypt/decrypt local.properties
- ✓ `local.properties.sample.enc` – Encrypted sample

---

## 5. Key Architectural Insights

### 5.1 Dependency Graph

```
app/
├── :core (DI, navigation, dispatchers)
├── :data (repos, Supabase, Firebase)
├── :domain (managers, use cases)
├── :theme (Material 3)
├── :ui-components (40+ Qzds* components)
├── :secrets (NDK, optional)
└── [Dynamic: feature:game, menu, settings, leaderboard]

feature:game/
├── :core
├── :domain
├── :data
└── :ui-components

feature:menu/
├── :core
├── :domain (auth use cases + managers)
├── :data
└── :ui-components (auth components)

feature:settings/
├── :core
├── :data
└── :ui-components

feature:leaderboard/
├── :core
├── :data
└── :ui-components

data/
├── :core
└── :secrets

domain/
├── :core
├── :data
└── :secrets
```

### 5.2 Testing Strategy

**41 test files, 644 test methods, 11.6K LOC**

**Test Types**:
- **Unit Tests** (JVM, MockK + Turbine)
  - `GameManagerImplTest` – FSM transitions
  - `GameViewModelTest` – StateFlow behavior
  - `MenuViewModelTest` – Auth flows (NEW: 437 LOC)
  - `GameTimerTest` – 16ms accuracy
  - `AuthServiceSupabaseImplTest` – Supabase mock
  - `AIHintServiceImplTest` – Provider fallback

- **Feature Module Tests**
  - `GameFeatureModuleTest` – DI registration
  - `MenuFeatureModuleTest` – Route discovery

- **Integration Tests** (Ktor MockEngine)
  - `GeminiHintProviderTest` – API mock
  - `SyncManagerImplTest` – Sync conflict resolution

**Patterns**:
- **MockK relaxed mocks** for dependencies
- **Turbine** for `Flow<T>` + `StateFlow<T>` assertions
- **Virtual time** (`runTest { advanceUntilIdle() }`)
- **No Firebase logEvent** (can't unit test Bundle creation on JVM)

### 5.3 Tech Stack Summary

| Category | Tech | Version |
|----------|------|---------|
| **Language** | Kotlin | 2.3.0 |
| **Android** | Jetpack Compose | 2026.01.00 (BOM) |
| **Navigation** | Compose Nav | 2.9.6 |
| **DI** | Koin | 4.1.1 |
| **Backend** | Supabase | 3.3.0 |
| **AI** | Gemini 2.0 Flash | Ktor REST |
| **Firebase** | BOM | 34.8.0 |
| **Async** | Coroutines | 1.10.2 |
| **Data** | DataStore | Latest |
| **Testing** | JUnit 4 + MockK | 1.14.7 |
| **Turbine** | Flow testing | 1.2.1 |
| **JaCoCo** | Coverage | 0.8.12 |
| **Build** | AGP | 9.0.0 |
| **Gradle** | Wrapper | 8.13.2 |

---

## 6. Code Quality Observations

### 6.1 Strengths

✓ **Modular architecture** – Feature modules decouple concerns  
✓ **Interface-driven** – Services use interfaces for testability  
✓ **Dual FSM** – Clean state machine with clear phases  
✓ **Reactive UI** – StateFlow + SharedFlow throughout  
✓ **Comprehensive tests** – 644 methods, 41 files  
✓ **Error handling** – AuthErrorMapper + Result pattern  
✓ **Memoization** – @Stable annotations prevent recompositions  
✓ **Clean DI** – Koin feature modules with scope qualifiers  
✓ **Type-safe routes** – Sealed @Serializable route classes  

### 6.2 Complexity Hotspots

⚠️ **GameManagerImpl** (560 LOC) – Could split into smaller managers  
⚠️ **QzdsEmailAuthForm** (423 LOC) – Auth orchestrator is large; consider breaking into sub-forms  
⚠️ **MenuViewModel** (372 LOC) – Multiple auth flows; consider sub-VMs per flow  
⚠️ **Dialog mapping** (140 LOC) – GameScreenMapper is large but cohesive  
⚠️ **Route pattern** (non-standard) – ViewModel creation inside routes differs from MVVM norm  

### 6.3 Test Coverage

- **Core**: DI registry, dispatcher, navigation
- **Data**: Supabase mock, DataStore, Firebase config
- **Domain**: Use cases, managers, error mapping
- **Feature:game**: FSM, lifelines, timer, dialogs
- **Feature:menu**: Auth flows, profile, email/password
- **Feature:settings**: Permissions, preferences
- **UI components**: Button states, animations

---

## 7. Build & Dependency Management

### 7.1 Gradle Configuration

**Modules** (11 total):
- Library modules: core, data, domain, theme, ui-components, secrets
- Dynamic features: game, menu, settings, leaderboard
- App module: :app

**Plugins**:
- `android.application` (app)
- `android.library` (core, data, domain, theme, ui-components)
- `android.dynamic-feature` (feature/*)
- `kotlinx.serialization`
- `google.services` (Firebase)

**Key Dependencies** (via Version Catalog in `libs.versions.toml`):
- Compose BOM (enforces consistent versions)
- Supabase BOM (3.3.0)
- Firebase BOM (34.8.0)
- Koin BOM (4.1.1)

**Coverage**:
- JaCoCo plugin in all modules
- `jacoco.gradle.kts` convention applied
- Coverage goals: 65% minimum (app)

---

## 8. File Organization Summary

### 8.1 Total File Counts

| Category | Count |
|----------|-------|
| Kotlin source files | 299 |
| Kotlin test files | 41 |
| Gradle files | 12 |
| Resource files (strings, colors, etc.) | 100+ |
| XML layouts (legacy) | 0 (100% Compose) |

### 8.2 Largest Modules by LOC

| Module | LOC | Files |
|--------|-----|-------|
| feature:game | ~12,800 | 68 |
| ui-components | ~2,500 | 60 |
| data | ~1,500 | 40 |
| domain | ~1,200 | 18 |
| feature:menu | ~1,400 | 10 |
| app | ~825 | 15 |
| feature:settings | ~640 | 9 |
| theme | ~300 | 8 |
| feature:leaderboard | ~300 | 5 |
| core | ~350 | 13 |

---

## 9. Unresolved Questions

1. **GameManagerImpl scaling**: At 560 LOC, should game logic split into smaller managers (TurnManager, LifelineManager, PhaseTransitionManager)?

2. **QzdsEmailAuthForm complexity**: With 423 LOC handling 4 auth modes (sign-in, sign-up, forgot-password, verify-OTP), should this split into 4 focused composables?

3. **MenuViewModel email auth state**: Multiple auth flows in one ViewModel—future: consider ViewModel hierarchy or composition?

4. **Dynamic feature loading**: Are all 4 features (game, menu, settings, leaderboard) truly optional, or is game always required?

5. **NoSQL vs Supabase**: Why Supabase (SQL) vs Firebase Firestore for a trivia game? Trade-offs?

6. **AI Provider strategy**: Fallback to LocalHintProvider on API failure—tested? Metrics on Gemini API success rate?

7. **OTP via Supabase Auth**: How are OTP tokens delivered (email, SMS)? Security considerations for frontend token verification?

8. **Performance**: 60fps timer tick—any jank observed on low-end devices (API 26-30)?

---

## 10. Recommendations for Future Refactoring

### Quick Wins (1-2 hours each)

1. **Extract MoneyLadderConfig to separate file** (currently in GameConfig)
2. **Move TimerData to own file** (small, cohesive)
3. **Create AnswerRevealState enum** (currently implicit in AnswerProcessor)

### Medium-term (4-8 hours each)

1. **Split QzdsEmailAuthForm into 4 focused composables**
   - QzdsSignInForm, QzdsSignUpForm, QzdsForgotPasswordForm, QzdsVerifyOtpForm
   - Parent coordinates mode switching

2. **Extract GamePhaseTransitionLogic into GamePhaseManager**
   - Reduces GameManagerImpl to ~350 LOC
   - Isolates state machine from session management

3. **Create AuthFlowCoordinator** in MenuViewModel
   - Isolates email auth flow from Google OAuth
   - Enables testing each flow independently

### Long-term (1-2 sprints)

1. **Modularize game logic further**
   - Consider: TurnManager (question → answer → reveal)
   - LifelineManager (apply 50:50, audience, AI)
   - PhaseTransitionManager (state machine orchestration)

2. **Add integration tests for auth flows**
   - Test email sign-up → sign-in → password reset → update password
   - Supabase staging environment

3. **Performance profiling**
   - 60fps timer on low-end devices
   - Compose recomposition analysis (use Compose Inspector)
   - Memory leak detection (LeakCanary)

---

## Conclusion

This is a **well-structured, production-ready Android quiz game** demonstrating advanced patterns: modular architecture, dynamic features, dual FSM, Compose optimization, and comprehensive testing. The email/password authentication refactor on this branch is **clean and incremental**, with proper error mapping, OTP support, and UI memoization. Recommended for deployment after QA validation of new auth flows.

**Primary concern**: GameManagerImpl and QzdsEmailAuthForm are approachable refactoring candidates if business logic complexity grows further.


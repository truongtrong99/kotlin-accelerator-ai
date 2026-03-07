# AI Quiz Android Codebase Scout Report

**Date**: March 7, 2026  
**Project**: Kotlin Accelerator AI (Android Quiz Game)  
**Scope**: Complete source code audit across all 11 Gradle modules  
**Total LOC**: 31,827 (source + test)

---

## Module Inventory

### 1. Core Infrastructure (1,124 LOC across 5 modules)

#### `:app` (19 files, 1,086 LOC)
**Purpose**: Entry point, navigation host, WorkManager sync, notifications

**Key Classes**:
- `LauncherActivity.kt` — Activity entry point
- `App.kt` — Application class, FeatureRegistry initialization
- `AppNavHost.kt` — Compose navigation host
- `AppContent.kt` — Main content wrapper
- `AppModule.kt` — App-level Koin DI module
- `SplashRoute.kt`, `SplashScreen.kt`, `SplashViewModel.kt` — Splash screen flow
- `DailyQuizWorker.kt` — WorkManager worker for daily quiz notifications
- `DailyNotificationScheduler.kt` — Schedules WorkManager jobs
- `ChargingSyncWorker.kt`, `ScheduleChargingSyncUseCase.kt` — Device charging sync
- `NotificationChannelManager.kt`, `NotificationPermissionHandler.kt` — Notification setup

**Key Insights**:
- Two-phase initialization: splash → feature registry → app content
- WorkManager scheduling integrated for notifications and charging sync
- Notification permissions handled at runtime

#### `:core` (17 files, 751 LOC)
**Purpose**: Infrastructure abstractions, DI, navigation, dispatchers

**Key Classes**:
- `CoreModule.kt` — DI module (Koin setup)
- `FeatureRegistry.kt` — Dynamic feature module discovery
- `FeatureModuleInitializer.kt` — Interface for feature modules to register
- `FeatureNavigationRegistry.kt` — Route discovery across modules
- `Routes.kt` — Route definitions
- `QzDispatchers.kt`, `QzDispatchersImpl.kt` — Dispatcher abstraction
- `UseCase.kt`, `FlowUseCase.kt` — Base classes for business logic
- `ScopeQualifier.kt` — Koin qualifiers (SINGLETON vs FACTORY)
- `DeviceIdProvider.kt` — Device ID abstraction
- `BadgeType.kt` — User badge definitions
- `NumberFormatting.kt` — Utility functions

**Key Patterns**:
- `UseCase<Input, Output>` for suspend operations
- `FlowUseCase<Input, Output>` for reactive streams
- `ScopeQualifier` enum to distinguish coroutine scope lifetimes
- `QzDispatchers` injected everywhere (no direct `Dispatchers.IO` usage)

#### `:domain` (30 files, 1,317 LOC)
**Purpose**: Business logic, managers, use cases

**Key Classes**:
- `GameManagerImpl.kt` — Core FSM for game state orchestration
- `CurrentGameSession.kt`, `SessionData.kt` — Game session state model
- `UserProfileManager.kt`, `UserProfileManagerImpl.kt` — User profile management
- `UserProfile.kt` — User profile domain model (@Stable)
- `AuthErrorMapper.kt` — Maps Supabase errors to user-friendly strings
- **Auth Use Cases**:
  - `SignInWithEmailUseCase.kt`
  - `SignInWithGoogleUseCase.kt`
  - `SignUpWithEmailUseCase.kt`
  - `SignOutUseCase.kt`
  - `ResetPasswordUseCase.kt`
  - `UpdatePasswordUseCase.kt`
  - `VerifyRecoveryOtpUseCase.kt`
- `ObserveAuthStateUseCase.kt`, `ObserveUserProfileUseCase.kt` — Reactive use cases
- `SyncUserProfileUseCase.kt` — User profile sync
- `NotificationPermissionChecker.kt`, `NotificationScheduler.kt` — Notification interfaces
- `RankConfig.kt` — 13-tier rank system configuration
- `DomainModule.kt` — Koin DI for domain layer

---

### 2. Data Layer (66 files, 4,701 LOC)

**Purpose**: Repositories, external service integration, local storage

#### Services

**Auth** (`AuthService.kt`, `AuthServiceSupabaseImpl.kt`):
- Email/password sign-up, sign-in, sign-out
- Google OAuth integration (via Credential Manager)
- Password reset with OTP verification
- Email provider detection (`AuthUser.hasEmailProvider`)

**User** (`UserService.kt`, `UserServiceSupabaseImpl.kt`):
- Upsert user profiles to Supabase
- User data models: `AppUser.kt`, `SupabaseUser.kt`, `UpsertUserRequest.kt`

**AI/Hints** (AI service layer):
- `AIHintService.kt`, `AIHintServiceImpl.kt` — Service interface
- `AIHintProvider.kt` — Provider pattern abstraction
- `GeminiHintProvider.kt` — Gemini 2.0 Flash API integration
- `LocalHintProvider.kt` — Fallback hints
- `AIHintConfig.kt`, `AIHintResponse.kt` — Request/response models
- `GeminiApiModels.kt` — Gemini API DTOs
- `AIHintProviderType.kt` — Enum for provider selection

**Analytics** (Firebase):
- `AnalyticsManager.kt`, `FirebaseAnalyticsManager.kt` — Event logging
- `AnalyticsEvent.kt` — Event enum (game_started, game_completed, answer_submitted, etc.)

**Remote Config** (Firebase):
- `RemoteConfigManager.kt`, `FirebaseRemoteConfigManager.kt` — Config management
- `RemoteConfigKey.kt` — Config key definitions
- `GeminiConfig.kt`, `GameConfig.kt` — Typed config access

**Sync**:
- `SyncManager.kt`, `SyncManagerImpl.kt` — Sync orchestration
- `SyncState.kt` — Sync state enum

**Audio**:
- `AudioManager.kt`, `SoundPoolAudioManager.kt` — Audio playback abstraction
- `AudioType.kt` — Audio file enum (music, sfx)

#### Repositories

- `QuestionRepository.kt`, `MockQuestionRepository.kt` — Quiz questions
- `QuizData.kt` — Quiz data model
- `LeaderboardRepository.kt`, `LeaderboardRepositoryImpl.kt` — Rankings
- `LeaderboardEntry.kt` — Leaderboard entry model
- `TextContentRepository.kt`, `LocalTextContentRepositoryImpl.kt` — UI text content
- Dialog content models:
  - `ConfirmExitGameContent.kt`
  - `ConfirmWalkAwayContent.kt`
  - `GameEndedContent.kt`
  - `WatchAdContent.kt`

#### Local Storage

- `LocalDataManager.kt` — DataStore abstraction
- `LocalDataStoreManagerImpl.kt` — DataStore implementation
- `UserProfileLocal.kt` — Cached user profile
- `UserSettingLocal.kt` — Settings persistence

#### Config

- `LevelConfig.kt` — Game level configuration

#### Infrastructure

- `SupabaseClientFactory.kt` — Supabase HTTP client setup
- `DataModule.kt` — Koin DI for data layer

#### Auth State

- `AuthState.kt` — Auth state model (Authenticated, Unauthenticated, Loading)

---

### 3. Theme & UI Components (6,691 LOC combined)

#### `:theme` (5 files, 371 LOC)
**Purpose**: Material 3 design system

**Key Classes**:
- `Theme.kt` — Main theme composable
- `Colors.kt` — Color palette
- `Typography.kt`, `TextTypos.kt` — Text styles
- `Dimens.kt` — Dimension constants

#### `:ui-components` (58 files, 6,320 LOC)
**Purpose**: 55+ reusable Qzds* composables

**Component Categories**:

**Buttons**:
- `QzdsActionButton.kt` — Primary action button
- `QzdsGameButton.kt` — Game-specific button

**Text Components**:
- `QzDigit.kt` — Single digit display
- `QzDsAnimatedText.kt`, `QzDsAnimatedTextCounter.kt` — Animated text transitions
- `QzDsAnimatedMoneyCounter.kt` — Money counter animation

**Avatars & Profiles**:
- `QzdsAvatar.kt` — User avatar display
- `QzdsAvatarLevel.kt` — Avatar with level badge
- `MenuProfile.kt` — Menu profile card

**Game UI**:
- `AnswerOption.kt`, `AnswerOptionUiState.kt` — Answer choice button
- `AnswerState.kt` — Answer reveal state model
- `GameCountDownTimer.kt`, `GameCountDownTimerUiState.kt` — Timer display
- `GameFeatureButton.kt`, `GameFeatureButtonUiState.kt` — Lifeline buttons
- `GameMoneyAmount.kt`, `GameMoneyAmountUiState.kt` — Money ladder display
- `QuestionPanel.kt`, `QuestionPanelUiState.kt` — Question text display

**Menu UI**:
- `MenuTopCompose.kt` — Top bar
- `MenuUserPanel.kt`, `MenuUserPanelUiState.kt` — User stats section
- `TotalRewardAmount.kt`, `TotalEarnedRewardUiState.kt` — Reward display
- `TotalGamePlayed.kt`, `TotalGamePlayedUiState.kt` — Game count display
- `UserProfileUiState.kt` — Profile state model

**Leaderboard**:
- `LeaderBoardTopBar.kt` — Leaderboard header
- `LeaderBoardProfile.kt` — Leaderboard entry item

**Auth Components** (15+ classes):
- `QzdsAuth.kt` — Auth dialog host
- `QzdsAuthDialog.kt` — Dialog wrapper
- `QzdsAuthUiState.kt` — Auth state model
- `QzdsEmailAuthDialog.kt`, `QzdsEmailAuthForm.kt` — Email form
- `QzdsEmailAuthUiState.kt` — Email auth state
- `QzdsSignInFields.kt`, `QzdsSignUpFields.kt` — Field sets
- `QzdsVerifyOtpFields.kt`, `QzdsForgotPasswordFields.kt` — Recovery fields
- `QzdsResetPasswordFields.kt` — Reset password form
- `QzdsUpdatePasswordDialog.kt`, `QzdsUpdatePasswordUiState.kt` — Password update
- `QzdsSignOutConfirm.kt`, `QzdsSignOutConfirmDialog.kt` — Sign-out confirmation
- `QzdsEmailAuthDialogPreview.kt` — Compose preview

**Other Components**:
- `QzdsInfoDialog.kt` — Info dialog
- `QzdsLinearProgress.kt` — Progress bar
- `QzdsGlitchEffect.kt` — Glitch animation effect
- `RadioSelectableItem.kt`, `TimeFilter.kt` — Radio selection
- `QzdsSyncIndicator.kt` — Sync status indicator
- `DialogScaffold.kt` — Dialog container
- `UniversalBackground.kt` — Background composable
- `HazeUtils.kt` — Blur effect utilities
- `progressBorder.kt`, `dpUtils.kt` — UI utilities

**Key Patterns**:
- UiState data classes for composable parameters (immutable/stable)
- `@Composable` functions take UiState + callbacks
- `Qzds` prefix for all custom components (design system branding)

---

### 4. Feature Modules (Dynamic Features)

Feature modules implement `FeatureModuleInitializer` and `FeatureNavigationProvider` for autonomous registration.

#### `:feature:game` (68 files, 12,837 LOC)
**Purpose**: Game FSM, lifelines, dialogs, game flow

**Core FSM**:
- `GameManager.kt`, `GameManagerImpl.kt` — FSM orchestrator
- `GamePhase.kt` — 6 logic states (NotStarted → Loaded → Playing → Answered → GameOver/Victory)
- `UIOverlay.kt` — 8 presentation states (None, MoneyLadder, Dialogs, etc.)
- `GamePhaseTransitions.kt` — State transition logic
- `OverlayController.kt` — UI overlay state control
- `OverlayQueueManager.kt` — Queue for sequential dialogs
- `QueuedOverlay.kt` — Queued overlay model

**Game Data**:
- `CurrentGameSession.kt` — Active game state container
- `SessionData.kt` — Serializable game data
- `TimerData.kt` — Timer state model
- `AnswerRevealState.kt` — Answer reveal progression

**Lifelines** (3 types):
- `Lifeline.kt` — Base interface
- `LifelineHelper.kt`, `DefaultLifelineHelper.kt` — Lifeline logic
- 50:50, Audience Poll, AI Assistant

**Game Logic**:
- `AnswerProcessor.kt` — Answer submission logic
- `MoneyCalculator.kt` — Prize calculation
- `GameConfig.kt` — Game configuration
- `GameTimer.kt` — 60fps timer with reactive updates

**Money Ladder**:
- `MoneyLadderLevel.kt` — Level definition
- `MoneyLadderConfig.kt` — 15-level configuration

**AI Assistant**:
- `AIAssistantData.kt` — AI response data

**Screen/UI**:
- `GameRoute.kt` — Navigation route
- `GameScreen.kt` — Main composable
- `GameScreenCompose.kt` — Screen implementation
- `GameScreenMapper.kt` — Maps FSM states to dialog models
- `GameScreenUiState.kt` — Screen state (@Immutable)
- `GameViewModel.kt`, `IGameViewModel.kt` — ViewModel (StateFlow-based)
- `GameEvent.kt` — ViewModel events

**Dialogs** (8 types):
- `GameDialog.kt`, `GameDialogListener.kt` — Base dialog interface
- `GameDialogHost.kt` — Dialog renderer
- Dialog content classes in `dialog/content/`:
  - `AIAssistantContent.kt`, `AIExplanationContent.kt`
  - `ConfirmExitGameContent.kt`, `ConfirmWalkAwayContent.kt`
  - `GameEndedContent.kt`, `GameVictoryContent.kt`
  - `MoneyLadderContent.kt`, `WatchAdContent.kt`

**Popup Dialogs** (implementation detail):
- `AIAssistantDialog.kt`, `AIExplanationDialog.kt`
- `AudiencePollDialog.kt` — Audience help popup
- `ConfirmExitGame.kt`, `ConfirmWalkAway.kt`
- `GameEnded.kt`, `GameVictory.kt`
- `MoneyLadderDialog.kt` — Money ladder display
- `WatchAdToContinueDialog.kt` — Ad prompt
- Supporting files:
  - `AudienceHelp.kt`, `AudienceHelpItem.kt`, `AudienceHelpUiState.kt`
  - `MoneyLadderGrandItem.kt`, `MoneyLadderList.kt`, `MoneyLadderNormalItem.kt`

**DI & Navigation**:
- `GameFeatureModule.kt` — Koin module
- `GameNavigation.kt` — Route provider

**Key Patterns**:
- Dual FSM: `GamePhase` (logic) + `UIOverlay` (presentation)
- Dialog state queuing (sequential dialog display)
- Lifeline direct state modification
- StateFlow with 60fps reactive updates

#### `:feature:menu` (10 files, 1,914 LOC)
**Purpose**: Home screen, quiz selection, authentication

**Screen**:
- `MenuRoute.kt` — Navigation route
- `MenuScreen.kt` — Main menu display
- `MenuUiState.kt` — Screen state
- `MenuDialogState.kt` — Dialog state (auth, quiz selection)

**ViewModel**:
- `MenuViewModel.kt`, `IMenuViewModel.kt` — State management
- `MenuUiEvent.kt` — User actions

**Navigation**:
- `MenuNavigation.kt` — Route provider

**DI**:
- `MenuFeatureModule.kt` — Koin module

**Key Patterns**:
- Google OAuth + email auth dialogs
- Quiz selection with dynamic feature loading
- Profile preview display

#### `:feature:settings` (14 files, 1,794 LOC)
**Purpose**: User preferences, notifications, permissions

**Screen**:
- `SettingRoute.kt` — Navigation route
- `SettingScreen.kt` — Settings list
- `SettingScreenUiState.kt` — Screen state

**Settings Items**:
- `SettingItem.kt` — Base item
- `SettingItemSwitch.kt` — Toggle setting
- `SettingItemTimePicker.kt` — Time selection

**Custom Components**:
- `WheelPicker.kt` — Custom wheel picker for time selection

**Dialogs**:
- `NotificationTimePickerDialog.kt` — Time picker dialog
- `TimePickerDialogUiState.kt` — Dialog state

**ViewModel**:
- `SettingViewModel.kt` — Settings state management

**Navigation**:
- `SettingsNavigation.kt` — Route provider

**Utilities**:
- `SettingType.kt` — Settings enum

**DI**:
- `SettingsFeatureModule.kt` — Koin module

**Key Patterns**:
- Auto-dismiss dialog pattern with 1500ms delay after success
- WheelPicker component for time selection

#### `:feature:leaderboard` (5 files, 303 LOC)
**Purpose**: Global rankings display

**Screen**:
- `LeaderBoardScreen.kt` — Leaderboard display
- `LeaderBoardList.kt` — Rank list
- `LeaderBoardListUiState.kt` — List state

**Navigation**:
- `LeaderboardNavigationProvider.kt` — Route provider

**DI**:
- `LeaderboardFeatureModule.kt` — Koin module

---

### 5. Secrets Module (6 files, 92 LOC)

**Purpose**: NDK-based API key obfuscation

**Kotlin**:
- `SecretManager.kt`, `SecretManagerImpl.kt` — API key access
- `NativeSecretBridge.kt` — JNI bridge
- `NativeSecretProvider.kt` — Provider interface
- `StaticSecretKey.kt` — Static key definitions

**Native** (C++):
- `secrets.cpp` — XOR-obfuscated key storage

**Key Patterns**:
- JNI bridge to native C++ XOR decryption
- RemoteConfigManager-driven secret fallback

---

### 6. Build Logic Convention Plugins (4 files, 303 LOC)

**NEW ADDITION** (Recently migrated from script-based Gradle)

**Purpose**: Gradle convention plugins for consistent module configuration

**Plugins**:

1. **AndroidLibraryConventionPlugin.kt**
   - Applies `com.android.library`
   - Sets compileSdk 36, minSdk 26
   - JVM target 17
   - Kotlin JVM target 17

2. **AndroidFeatureConventionPlugin.kt**
   - Applies `com.android.dynamic-feature`
   - Extends AndroidLibraryConventionPlugin
   - Feature module-specific setup

3. **AndroidComposeConventionPlugin.kt**
   - Applies `kotlin.plugin.compose`
   - Compose compiler configuration
   - Stability annotations

4. **JacocoConventionPlugin.kt**
   - JaCoCo code coverage setup
   - AGP 9 compatibility (runtime_library_classes_jar, runtime_app_classes_jar)
   - jacocoTestReport + jacocoVerification tasks
   - Default 80% coverage threshold
   - Proper exclusion list for generated code

**Key Patterns**:
- Replaces script-based `apply(from = ...)` approach
- Proper `afterEvaluate` blocks for JaCoCo AGP 9 support
- Convention plugins registered in `build-logic/build.gradle.kts`
- Plugins available via `alias()` in module `build.gradle.kts`

---

## Dependency Versions (Mar 2026)

| Category | Library | Version |
|----------|---------|---------|
| **Kotlin** | kotlin | 2.3.0 |
| **Compose** | compose-bom | 2026.01.00 |
| **AGP** | agp | 9.0.0 |
| **Gradle** | gradle | 8.13.2 |
| **Koin** | koin-bom | 4.1.1 |
| **Supabase** | supabase-bom | 3.3.0 |
| **Firebase** | firebase-bom | 34.8.0 |
| **Ktor** | ktor | 3.4.0 |
| **Navigation** | navigation-compose | 2.9.6 |
| **Coroutines** | coroutines | 1.10.2 |
| **Testing** | mockk | 1.14.7 |
| **Testing** | turbine | 1.2.1 |
| **Testing** | jacoco | 0.8.12 |
| **Material 3** | material3 | 1.4.0 |
| **Coil** | coil-compose | 3.3.0 |
| **Haze** | haze | 1.7.1 |
| **Credential Manager** | credentials | 1.5.0 |
| **WorkManager** | work | 2.11.0 |
| **DataStore** | datastore | 1.2.0 |
| **Serialization** | kotlinx-serialization | 1.10.0 |
| **Timber** | timber | 5.0.1 |

**SDK**: Min 26 (Android 8) | Target/Compile 36 (Android 15) | JVM 17

---

## Key Structural Changes & New Files (Since Last Audit)

### Build System Modernization
- **NEW**: `build-logic/` module with 4 convention plugins
  - Migrated from script-based `gradle/*.gradle.kts` approach
  - Proper AGP 9 support for JaCoCo coverage paths
  - AndroidLibraryConventionPlugin, AndroidFeatureConventionPlugin
  - AndroidComposeConventionPlugin, JacocoConventionPlugin
- **Modified**: `settings.gradle.kts` includes `build-logic` via `includeBuild()`
- **Modified**: Module `build.gradle.kts` files use `alias()` instead of inline plugins

### Data Layer Enhancements
- **Enhanced**: AI hint service with provider pattern
  - GeminiHintProvider (Gemini 2.0 Flash)
  - LocalHintProvider (fallback)
  - Remote config-driven parameters
- **Enhanced**: Firebase integration (BOM 34.8.0)
  - Analytics events tracking
  - Remote config for Gemini tuning
- **Added**: Sync state management (SyncManager, SyncState)

### Auth & User Management
- **Enhanced**: Supabase auth (v3, auth-kt)
  - Email/password sign-up with confirmPassword param
  - Google OAuth via Credential Manager
  - OTP verification for password recovery
- **Enhanced**: UserProfileManager with reactive sync
  - ObserveUserProfileUseCase (StateFlow)
  - SyncUserProfileUseCase (one-shot)

### Audio Integration
- **NEW**: AudioManager abstraction
  - SoundPoolAudioManager implementation
  - AudioType enum (music, sfx)
  - 10 production MP3 files (1.8MB)

### UI/Components Expansion
- **Added**: Email auth components (15+ classes)
  - QzdsEmailAuthDialog, QzdsEmailAuthForm
  - Sign-up, sign-in, forgot password, OTP verification
  - Reset password, update password dialogs
- **Added**: WheelPicker component for time selection
- **Added**: QzdsSyncIndicator for sync status
- **Enhanced**: Animation components
  - QzDsAnimatedMoneyCounter, QzDsAnimatedText, QzDsAnimatedTextCounter

### Settings Feature
- **NEW**: Customizable notification time picker
  - NotificationTimePickerDialog
  - WheelPicker component
  - Auto-dismiss pattern (1500ms delay)

### Testing Infrastructure
- **Status**: 47 test files, 644+ test methods
- **Coverage**: JaCoCo with 80% threshold (app module 65%)
- **Tools**: JUnit 4, MockK 1.14.7, Turbine 1.2.1
- **Notable Pattern**: Result<T> inline class cannot be mocked in abstract UseCase; use real UseCase instances with mocked services

---

## Summary Statistics

| Metric | Count |
|--------|-------|
| **Gradle Modules** | 11 (10 source + 1 build-logic) |
| **Source Files (.kt)** | 292 |
| **Test Files (.kt)** | 47 |
| **Total Source LOC** | ~17,600 |
| **Total Test LOC** | ~14,200 |
| **Composable Components** | 55+ (Qzds*) |
| **Feature Modules** | 4 dynamic features |
| **Auth Methods** | Email + Google OAuth |
| **Lifelines** | 3 (50:50, Audience Poll, AI Assistant) |
| **Audio Files** | 10 MP3s (1.8MB) |
| **Money Ladder Levels** | 15 |
| **User Rank Tiers** | 13 |
| **Remote Config Keys** | ~10+ |
| **Firebase Events** | 7+ (game_started, completed, etc.) |

---

## File Organization by Directory

```
app/src/main/java/com/creative/aiquiz/
├── App.kt
├── LauncherActivity.kt
├── AppContent.kt
├── di/AppModule.kt
├── ui/
│   ├── launcher/
│   │   ├── AppSplashLogo.kt
│   │   └── splash/
│   │       ├── SplashRoute.kt
│   │       ├── SplashScreen.kt
│   │       ├── SplashViewModel.kt
│   │       └── SplashNavigationEvent.kt
│   └── navigation/
│       ├── AppNavHost.kt
│       └── SplashNavigation.kt
├── notification/
│   ├── NotificationChannelManager.kt
│   ├── NotificationPermissionHandler.kt
│   ├── DailyQuizWorker.kt
│   └── DailyNotificationScheduler.kt
└── sync/
    ├── ChargingSyncWorker.kt
    └── ScheduleChargingSyncUseCase.kt

core/src/main/kotlin/com/creative/aiquiz/core/
├── di/
│   ├── CoreModule.kt
│   ├── FeatureRegistry.kt
│   ├── FeatureModuleInitializer.kt
│   └── ScopeQualifier.kt
├── dispatchers/
│   ├── QzDispatchers.kt
│   └── QzDispatchersImpl.kt
├── navigation/
│   ├── FeatureNavigationRegistry.kt
│   └── Routes.kt
├── usecase/
│   ├── UseCase.kt
│   └── FlowUseCase.kt
└── util/
    ├── NumberFormatting.kt
    ├── DeviceIdProvider.kt
    └── ui/BadgeType.kt

data/src/main/kotlin/com/creative/aiquiz/data/
├── di/
│   ├── DataModule.kt
│   └── AIHintProviderType.kt
├── local/
│   ├── LocalDataManager.kt
│   ├── LocalDataStoreManagerImpl.kt
│   ├── UserProfileLocal.kt
│   └── UserSettingLocal.kt
├── repo/
│   ├── audio/
│   │   ├── AudioManager.kt
│   │   ├── AudioType.kt
│   │   └── SoundPoolAudioManager.kt
│   ├── question/
│   │   ├── QuestionRepository.kt
│   │   ├── QuizData.kt
│   │   └── MockQuestionRepository.kt
│   ├── leaderboard/
│   │   ├── LeaderboardRepository.kt
│   │   ├── LeaderboardRepositoryImpl.kt
│   │   └── LeaderboardEntry.kt
│   └── message/
│       ├── TextContentRepository.kt
│       ├── LocalTextContentRepositoryImpl.kt
│       └── data/
│           ├── ConfirmExitGameContent.kt
│           ├── ConfirmWalkAwayContent.kt
│           ├── GameEndedContent.kt
│           └── WatchAdContent.kt
├── service/
│   ├── analytics/
│   │   ├── AnalyticsManager.kt
│   │   ├── FirebaseAnalyticsManager.kt
│   │   └── AnalyticsEvent.kt
│   ├── ai/
│   │   ├── AIHintService.kt
│   │   ├── AIHintServiceImpl.kt
│   │   ├── AIHintConfig.kt
│   │   ├── AIHintResponse.kt
│   │   ├── GeminiApiModels.kt
│   │   └── provider/
│   │       ├── AIHintProvider.kt
│   │       ├── GeminiHintProvider.kt
│   │       └── LocalHintProvider.kt
│   ├── auth/
│   │   ├── AuthService.kt
│   │   ├── AuthServiceSupabaseImpl.kt
│   │   └── AuthState.kt
│   ├── config/
│   │   ├── RemoteConfigManager.kt
│   │   ├── FirebaseRemoteConfigManager.kt
│   │   ├── RemoteConfigKey.kt
│   │   ├── GeminiConfig.kt
│   │   ├── GameConfig.kt
│   │   └── LevelConfig.kt
│   ├── sync/
│   │   ├── SyncManager.kt
│   │   ├── SyncManagerImpl.kt
│   │   └── SyncState.kt
│   └── user/
│       ├── UserService.kt
│       ├── UserServiceSupabaseImpl.kt
│       ├── AppUser.kt
│       ├── SupabaseUser.kt
│       └── UpsertUserRequest.kt
├── supabase/
│   └── SupabaseClientFactory.kt
└── config/
    └── LevelConfig.kt

domain/src/main/kotlin/com/creative/aiquiz/domain/
├── di/DomainModule.kt
├── manage/
│   └── user/
│       ├── UserProfileManager.kt
│       ├── UserProfileManagerImpl.kt
│       └── UserProfile.kt
├── level/RankConfig.kt
├── notification/
│   ├── NotificationPermissionChecker.kt
│   └── NotificationScheduler.kt
└── usecase/
    ├── auth/
    │   ├── SignInWithEmailUseCase.kt
    │   ├── SignInWithGoogleUseCase.kt
    │   ├── SignUpWithEmailUseCase.kt
    │   ├── SignOutUseCase.kt
    │   ├── ResetPasswordUseCase.kt
    │   ├── UpdatePasswordUseCase.kt
    │   ├── VerifyRecoveryOtpUseCase.kt
    │   └── AuthErrorMapper.kt
    ├── profile/
    │   ├── ObserveUserProfileUseCase.kt
    │   └── SyncUserProfileUseCase.kt
    └── state/
        └── ObserveAuthStateUseCase.kt

theme/src/main/kotlin/com/creative/aiquiz/theme/
├── Theme.kt
├── Colors.kt
├── Typography.kt
├── TextTypos.kt
└── Dimens.kt

ui-components/src/main/kotlin/com/creative/aiquiz/ui/
├── component/
│   ├── QzdsLinearProgress.kt
│   ├── QzdsAvatar.kt
│   ├── QzdsInfoDialog.kt
│   ├── avatar/
│   │   ├── MenuProfile.kt
│   │   └── QzdsAvatarLevel.kt
│   ├── button/
│   │   ├── QzdsActionButton.kt
│   │   └── QzdsGameButton.kt
│   ├── effect/QzdsGlitchEffect.kt
│   ├── dialog/QzdsInfoDialog.kt
│   ├── game/
│   │   ├── answer/
│   │   │   ├── AnswerOption.kt
│   │   │   ├── AnswerOptionUiState.kt
│   │   │   └── AnswerState.kt
│   │   ├── countdown/
│   │   │   ├── GameCountDownTimer.kt
│   │   │   └── GameCountDownTimerUiState.kt
│   │   ├── lifeline/
│   │   │   ├── GameFeatureButton.kt
│   │   │   └── GameFeatureButtonUiState.kt
│   │   ├── money/
│   │   │   ├── GameMoneyAmount.kt
│   │   │   └── GameMoneyAmountUiState.kt
│   │   └── question/
│   │       ├── QuestionPanel.kt
│   │       └── QuestionPanelUiState.kt
│   ├── menu/
│   │   ├── MenuTopCompose.kt
│   │   ├── MenuUserPanel.kt
│   │   ├── MenuUserPanelUiState.kt
│   │   ├── TotalGamePlayed.kt
│   │   ├── TotalGamePlayedUiState.kt
│   │   ├── TotalRewardAmount.kt
│   │   ├── TotalEarnedRewardUiState.kt
│   │   └── UserProfileUiState.kt
│   ├── leaderboard/
│   │   ├── LeaderBoardTopBar.kt
│   │   └── LeaderBoardProfile.kt
│   ├── auth/
│   │   ├── QzdsAuth.kt
│   │   ├── QzdsAuthDialog.kt
│   │   ├── QzdsAuthUiState.kt
│   │   ├── QzdsEmailAuthDialog.kt
│   │   ├── QzdsEmailAuthDialogPreview.kt
│   │   ├── QzdsEmailAuthForm.kt
│   │   ├── QzdsEmailAuthUiState.kt
│   │   ├── QzdsForgotPasswordFields.kt
│   │   ├── QzdsResetPasswordFields.kt
│   │   ├── QzdsSignInFields.kt
│   │   ├── QzdsSignUpFields.kt
│   │   ├── QzdsVerifyOtpFields.kt
│   │   ├── QzdsSignOutConfirm.kt
│   │   ├── QzdsSignOutConfirmDialog.kt
│   │   ├── QzdsSignOutConfirmUiState.kt
│   │   ├── QzdsUpdatePasswordDialog.kt
│   │   └── QzdsUpdatePasswordUiState.kt
│   ├── radio/
│   │   ├── RadioSelectableItem.kt
│   │   └── TimeFilter.kt
│   ├── sync/QzdsSyncIndicator.kt
│   └── text/
│       ├── QzDigit.kt
│       ├── QzDsAnimatedMoneyCounter.kt
│       ├── QzDsAnimatedText.kt
│       └── QzDsAnimatedTextCounter.kt
├── launcher/
│   ├── UniversalBackground.kt
│   └── popup/
│       ├── DialogScaffold.kt
│       └── HazeUtils.kt
└── util/
    ├── dpUtils.kt
    └── progressBorder.kt

feature/game/src/main/kotlin/com/creative/aiquiz/feature/game/
├── di/GameFeatureModule.kt
├── domain/
│   ├── level/MoneyLadderConfig.kt
│   ├── lifeline/
│   │   ├── Lifeline.kt
│   │   ├── LifelineHelper.kt
│   │   └── DefaultLifelineHelper.kt
│   ├── manage/
│   │   ├── GameManager.kt
│   │   ├── GameManagerImpl.kt
│   │   ├── GamePhase.kt
│   │   ├── GamePhaseTransitions.kt
│   │   ├── UIOverlay.kt
│   │   ├── OverlayController.kt
│   │   ├── OverlayQueueManager.kt
│   │   ├── QueuedOverlay.kt
│   │   ├── CurrentGameSession.kt
│   │   ├── SessionData.kt
│   │   ├── TimerData.kt
│   │   ├── AIAssistantData.kt
│   │   ├── AnswerProcessor.kt
│   │   ├── AnswerRevealState.kt
│   │   └── MoneyLadderLevel.kt
│   └── util/
│       ├── GameConfig.kt
│       ├── GameTimer.kt
│       └── MoneyCalculator.kt
├── dialog/
│   ├── GameDialog.kt
│   ├── GameDialogListener.kt
│   ├── GameDialogHost.kt
│   └── content/
│       ├── AIAssistantContent.kt
│       ├── AIExplanationContent.kt
│       ├── ConfirmExitGameContent.kt
│       ├── ConfirmWalkAwayContent.kt
│       ├── GameEndedContent.kt
│       ├── GameVictoryContent.kt
│       ├── MoneyLadderContent.kt
│       └── WatchAdContent.kt
├── navigation/GameNavigation.kt
├── popup/
│   ├── ai_assistant/AIAssistantDialog.kt
│   ├── ai_explan/AIExplanationDialog.kt
│   ├── audience_help/
│   │   ├── AudiencePollDialog.kt
│   │   ├── AudienceHelp.kt
│   │   ├── AudienceHelpItem.kt
│   │   └── AudienceHelpUiState.kt
│   ├── confirm_exit_game/ConfirmExitGame.kt
│   ├── confirm_walkaway/ConfirmWalkAway.kt
│   ├── game_ended/GameEnded.kt
│   ├── game_victory/GameVictory.kt
│   ├── money_ladder/
│   │   ├── MoneyLadderDialog.kt
│   │   ├── MoneyLadderList.kt
│   │   ├── MoneyLadderGrandItem.kt
│   │   └── MoneyLadderNormalItem.kt
│   └── watchad/WatchAdToContinueDialog.kt
├── screen/
│   ├── GameRoute.kt
│   ├── GameScreen.kt
│   ├── GameScreenCompose.kt
│   ├── GameScreenMapper.kt
│   └── GameScreenUiState.kt
└── viewmodel/
    ├── GameViewModel.kt
    ├── IGameViewModel.kt
    └── GameEvent.kt

feature/menu/src/main/kotlin/com/creative/aiquiz/feature/menu/
├── di/MenuFeatureModule.kt
├── navigation/MenuNavigation.kt
├── screen/
│   ├── MenuRoute.kt
│   ├── MenuScreen.kt
│   ├── MenuUiState.kt
│   └── MenuDialogState.kt
└── viewmodel/
    ├── MenuViewModel.kt
    ├── IMenuViewModel.kt
    └── MenuUiEvent.kt

feature/settings/src/main/kotlin/com/creative/aiquiz/feature/settings/
├── SettingType.kt
├── di/SettingsFeatureModule.kt
├── navigation/SettingsNavigation.kt
├── dialog/
│   ├── NotificationTimePickerDialog.kt
│   └── TimePickerDialogUiState.kt
└── screen/
    ├── SettingRoute.kt
    ├── SettingScreen.kt
    ├── SettingScreenUiState.kt
    ├── SettingItem.kt
    ├── SettingItemSwitch.kt
    ├── SettingItemTimePicker.kt
    └── WheelPicker.kt

feature/leaderboard/src/main/kotlin/com/creative/aiquiz/feature/leaderboard/
├── di/LeaderboardFeatureModule.kt
├── navigation/LeaderboardNavigationProvider.kt
└── screen/
    ├── LeaderBoardScreen.kt
    ├── LeaderBoardList.kt
    └── LeaderBoardListUiState.kt

secrets/src/main/
├── java/com/creative/aiquiz/secrets/
│   ├── SecretManager.kt
│   ├── SecretManagerImpl.kt
│   ├── NativeSecretBridge.kt
│   ├── NativeSecretProvider.kt
│   └── StaticSecretKey.kt
└── cpp/
    └── secrets.cpp

build-logic/convention/src/main/kotlin/
├── AndroidLibraryConventionPlugin.kt
├── AndroidFeatureConventionPlugin.kt
├── AndroidComposeConventionPlugin.kt
└── JacocoConventionPlugin.kt
```

---

## Unresolved Questions

None at this time. Audit complete and comprehensive.

---

**Report Generated**: March 7, 2026  
**Scout Agent**: AI Codebase Scout  
**Status**: COMPLETE

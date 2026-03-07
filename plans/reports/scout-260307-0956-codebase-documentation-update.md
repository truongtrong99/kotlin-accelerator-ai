# Codebase Scout Report: Documentation Update Assessment

**Date:** March 7, 2026 | **Scope:** Complete codebase structure & recent features
**Work Context:** /Users/dan/Desktop/Development/Android-Kotlin/ai-quiz

---

## Executive Summary

Multi-module Android Kotlin project (11 modules, 250 source files, ~17.6K LOC) with significant recent changes in settings UI/UX, notification scheduling, and data layer thread safety. Recent 30 commits show active feature development in notification scheduling, AI integration, Supabase auth, and background sync.

---

## Metrics Overview

| Metric | Count |
|--------|-------|
| **Total Gradle Modules** | 11 |
| **Source Kotlin Files** | 250 |
| **Test Kotlin Files** | 48 |
| **Total Source LOC** | ~17,569 |
| **Total Test LOC** | ~23,988 |
| **Feature Modules** | 4 (dynamic features) |
| **Compose Components (Qzds)** | 55+ |
| **Documentation Files** | 7 |

---

## Module Breakdown

### Core Infrastructure Modules

#### **app** (Entry Point, WorkManager)
- **Source:** 17 files | 1,848 LOC
- **Tests:** 2 files | 324 LOC
- **Key Classes:**
  - `LauncherActivity.kt` — Activity entry point
  - `App.kt` — Application bootstrapping, FeatureRegistry initialization
  - `AppModule.kt` — Core DI configuration
  - `AppNavHost.kt`, `NavRoutes.kt` — Navigation orchestration
  - `SplashRoute.kt`, `SplashScreen.kt`, `SplashViewModel.kt` — Splash screen (with StateFlow-based lifecycle)
  - `DailyNotificationScheduler.kt` — WorkManager scheduling for daily quizzes
  - `DailyQuizWorker.kt` — WorkManager worker implementation
  - `NotificationChannelManager.kt` — Android notification channels setup
  - `NotificationPermissionHandler.kt` — Notification permission gating
  - `ChargingSyncWorker.kt` — WorkManager background sync on charging
  - `ScheduleChargingSyncUseCase.kt` — Usecase wrapper for sync scheduling

#### **core** (Infrastructure & DI)
- **Source:** 13 files | 428 LOC
- **Tests:** 4 files | 1,074 LOC
- **Key Classes:**
  - `CoreModule.kt` — DI root module
  - `FeatureModuleInitializer.kt` — Interface for dynamic feature DI registration
  - `FeatureRegistry.kt` — Dynamic feature discovery & initialization
  - `QzDispatchers.kt`, `QzDispatchersImpl.kt` — Abstraction for `IO`/`Main` dispatchers
  - `ScopeQualifier.kt` — Koin enum distinguishing `SINGLETON` vs `FACTORY` CoroutineScope
  - `Routes.kt` — Route definitions
  - `BadgeType.kt` — Enum for user badge tiers
  - `UseCase.kt`, `FlowUseCase.kt` — Base classes for usecases
  - `DeviceIdProvider.kt`, `NumberFormatting.kt` — Utilities

#### **theme** (Material 3 Design System)
- **Source:** 5 files | 742 LOC
- **Tests:** 0 files
- **Key Classes:**
  - Color tokens, typography, spacing constants
  - `BeVietnamPro` font definition
  - Material 3 theme configuration

#### **secrets** (NDK C++ XOR Obfuscation)
- **Source:** 5 files | 86 LOC
- **Tests:** 1 file | 49 LOC
- **Key Classes:**
  - JNI bridge to C++ native layer
  - XOR-obfuscated API keys for Supabase, Gemini, Firebase

---

### Business Logic & Data Modules

#### **domain** (Managers & Usecases)
- **Source:** 18 files | 646 LOC
- **Tests:** 12 files | 1,988 LOC
- **Key Classes:**
  - **Game Engine:** `GameManagerImpl.kt` (FSM orchestration with GamePhase + UIOverlay)
  - **Game Models:** `GamePhase.kt` (6 states), `UIOverlay.kt` (8 states)
  - **Session Management:** `CurrentGameSession.kt` (non-nullable, `isInitialized()` pattern)
  - **Auth Error Mapping:** `AuthErrorMapper.kt` (Supabase error → user-friendly strings)
  - **User Management:** `UserProfileManager.kt`, `UserManager.kt` (profile + ranking logic)
  - **Usecases:** Various in feature-specific packages (auth, leaderboard, etc.)

#### **data** (Repositories, Services, DataStore)
- **Source:** 50 files | 4,368 LOC
- **Tests:** 16 files | 4,944 LOC
- **Key Services & Repositories:**
  - **Auth Service:** `AuthService.kt` (interface), `AuthServiceSupabaseImpl.kt` (Supabase email/Google OAuth)
  - **Analytics:** `AnalyticsManager.kt` (interface), `FirebaseAnalyticsManager.kt` (Firebase events)
  - **Remote Config:** `FirebaseRemoteConfigManager.kt` (Gemini params, timings, feature flags)
  - **AI Hint System:** `AIHintService.kt`, `AIHintServiceImpl.kt`, provider pattern (`AIHintProvider.kt`)
    - `GeminiHintProvider.kt` — Gemini 2.0 Flash API integration
    - `LocalHintProvider.kt` — Fallback hints
  - **Repositories:** `QuestionRepository.kt`, `LeaderboardRepository.kt`
  - **Local Storage:** `LocalDataStoreManagerImpl.kt` (DataStore preferences) — **RECENTLY UPDATED with QzDispatchers for IO thread safety**
  - **Audio Manager:** `SoundPoolAudioManager.kt` (low-latency SFX)
  - **Message Content:** `LocalTextContentRepositoryImpl.kt` (dialog messages)
  - **DataModule.kt** — Dependency binding

---

### UI Modules

#### **ui-components** (Qzds Design System Library)
- **Source:** 58 files | 12,640 LOC
- **Tests:** 0 files
- **Component Categories:**
  - **Dialog Components:** `QzdsDialog`, `QzdsCustomDialog`
  - **Button Components:** `QzdsButton`, `QzdsIconButton`, `QzdsOutlinedButton`, `QzdsTextButton`
  - **Card Components:** `QzdsCard`, `QzdsElevatedCard`
  - **Input Components:** `QzdsTextField`, `QzdsOutlinedTextField`
  - **List Components:** `QzdsList`, `QzdsLazyColumn`
  - **Progress Components:** `QzdsProgressBar`, `QzdsLinearProgressIndicator`, `QzdsCircularProgressIndicator`
  - **Navigation Components:** `QzdsNavigationBar`, `QzdsNavigationRail`
  - **Layout Components:** `QzdsBox`, `QzdsColumn`, `QzdsRow`, `QzdsScaffold`
  - **Text Components:** `QzdsText`, `QzdsHeading`, `QzdsSubheading`
  - **Badge Components:** `QzdsBadge`, `QzdsSmallBadge`
  - **Chip Components:** `QzdsChip`, `QzdsFilterChip`
  - **Icon Components:** `QzdsIcon`, `QzdsImage`
  - **Animation Components:** `QzdsAnimation`, `QzdsTransition`
  - **Divider & Spacer:** `QzdsDivider`, `QzdsSpacer`
  - **Switch & Toggle:** `QzdsSwitch`, `QzdsCheckbox`, `QzdsRadioButton`
  - **Slider:** `QzdsSlider`
  - **Time Picker:** `QzdsTimePicker`

---

### Feature Modules (Dynamic Features)

#### **feature/game** (Game FSM, Lifelines, Dialogs)
- **Source:** 57 files | 11,042 LOC
- **Tests:** 11 files | 14,632 LOC
- **Key Classes:**
  - **Screen:** `GameRoute.kt` (ViewModel creation), `GameScreen.kt` (UI layout)
  - **ViewModel:** `GameViewModel.kt` (state management, timer, lifeline logic)
  - **State Mapper:** `GameScreenMapper.kt` (maps GamePhase + UIOverlay → GameDialog)
  - **Game Dialogs:** Money ladder, confirm exit, confirm walk-away, watch ad, explanation, audience poll results, AI hints
  - **Question State:** `QuestionState.kt` (mutable question with lifeline tracking)
  - **Lifeline Logic:** 50:50, Audience Poll, AI Assistant (direct modification pattern)
  - **Timer:** Reactive 16ms tick → StateFlow (60fps smooth progress)
  - **Navigation:** `GameNavigation.kt`, `GameFeatureModule.kt` (FeatureModuleInitializer)
  - **DI:** Feature-scoped module with Koin

#### **feature/menu** (Quiz Selection, Auth)
- **Source:** 9 files | 2,008 LOC
- **Tests:** 1 file | 910 LOC
- **Key Classes:**
  - **Screen:** `MenuRoute.kt`, `MenuScreen.kt`, `MenuViewModel.kt`
  - **Auth Dialogs:** Sign-up, sign-in, forgot password, OTP recovery
  - **Quiz Selection:** Quiz list with difficulty/length filters
  - **Navigation:** `MenuNavigation.kt`, `MenuFeatureModule.kt`
  - **Load Game Usecase:** Initializes game session (phase 1 of two-phase init)

#### **feature/settings** (Preferences, Permissions)
- **Source:** 13 files | 2,730 LOC
- **Tests:** 1 file | 67 LOC
- **Key Classes:**
  - **Screen:** `SettingRoute.kt`, `SettingScreen.kt`, `SettingViewModel.kt`
  - **Recent Updates (Mar 5-7):**
    - **Notification Time Picker:** `NotificationTimePickerDialog.kt` (custom Qzds wheel picker)
    - **Wheel Picker Component:** `WheelPicker.kt` (vertical scroll with snap-to-center, smooth animations)
    - **Time Picker State:** `TimePickerDialogUiState.kt` (moved to ViewModel for proper lifecycle)
    - **Switch Items:** `SettingItemSwitch.kt` (with animated icon gradient colors)
    - **UI Items:** `SettingItem.kt`, `SettingItemTimePicker.kt`
    - **UI State:** `SettingScreenUiState.kt`
  - **String Resources:** Extracted hardcoded strings to `strings.xml`
  - **Navigation:** `SettingsNavigation.kt`, `SettingsFeatureModule.kt`
  - **DI:** Feature-scoped Koin module

#### **feature/leaderboard** (Global Rankings)
- **Source:** 5 files | 606 LOC
- **Tests:** 0 files
- **Key Classes:**
  - **Screen:** `LeaderboardRoute.kt`, `LeaderboardScreen.kt`, `LeaderboardViewModel.kt`
  - **Time Filters:** Last day, week, month, all-time rankings
  - **Navigation:** `LeaderboardNavigation.kt`, `LeaderboardFeatureModule.kt`

---

## Recent Features (Last 30 Commits)

### **March 5-7, 2026: Settings UI & Data Layer Refactoring**
1. **Refactor(settings):** Move time picker dialog state to ViewModel (clean UI layer separation)
2. **Refactor(data):** Add `QzDispatchers` to `LocalDataStoreManagerImpl` (IO thread safety)
3. **Refactor(notification):** Remove debug delay build config
4. **Feat(settings):** Animate icon gradient color transition in switch items
5. **Refactor(settings):** Extract WheelPicker to separate file
6. **Feat(settings):** Add smooth animation to wheel picker center item
7. **Feat(settings):** Replace M3 TimePicker with custom Qzds wheel picker dialog

### **Earlier Feb-Mar: Major Features**
- **Email Authentication:** Supabase email/password + OTP-based password reset flow
- **WorkManager Sync:** Auto-sync on device charging with network connectivity checks
- **Gemini AI Hints:** Integrated Gemini 2.0 Flash API with provider pattern & Remote Config-driven parameters
- **Audio System:** 10 production MP3 files (1.8MB) with low-latency SoundPool playback
- **Notification Scheduling:** WorkManager-based daily quiz notifications with customizable time picker

---

## Dependency Versions (Current)

| Technology | Version |
|------------|---------|
| **Kotlin** | 2.3.0 |
| **AGP** | 9.0.0 |
| **Compose BOM** | 2026.01.00 |
| **Koin** | 4.1.1 |
| **Supabase** | 3.3.0 |
| **Firebase BOM** | 34.8.0 |
| **Ktor** | 3.4.0 |
| **Coroutines** | 1.10.2 |
| **Material 3** | 1.4.0 |
| **Navigation** | 2.9.6 |
| **WorkManager** | 2.11.0 |
| **DataStore** | 1.2.0 |
| **MockK** | 1.14.7 |
| **Turbine** | 1.2.1 |
| **JaCoCo** | 0.8.12 |

**SDK:** Min 26 (Android 8.0) | Target/Compile 36 (Android 15) | JVM 17

---

## Documentation Status

### Existing Docs (7 files)
1. **system-architecture.md** (25.2K) — Complete technical design, dual FSM, module interactions
2. **code-standards.md** (26.5K) — Conventions, error handling, Compose patterns
3. **codebase-summary.md** (12.9K) — File organization, module breakdown
4. **project-overview-pdr.md** (25.9K) — Product requirements, features, XP/badge system
5. **design-guidelines.md** (17.0K) — UI/UX patterns, Qzds component library
6. **deployment-guide.md** (17.9K) — Build, release, ProGuard, Play Store
7. **project-roadmap.md** (15.7K) — Development phases, milestones, progress

**Total Docs:** ~141K words

### INDEX.md (25.9K)
- Comprehensive file index with descriptions

### AUDIO_SYSTEM.md (3.2K)
- Audio architecture & file inventory

### remote-config-parameters.md (9.3K)
- Firebase Remote Config parameter definitions

---

## Structural Insights

### **No New Modules**
All 11 modules stable since modularization PR #10 (Jan-Feb).

### **Key Architectural Patterns**
1. **Dynamic Feature Modules:** 4 feature modules (game, menu, settings, leaderboard) use `FeatureModuleInitializer` pattern
2. **Dual FSM:** GamePhase (6 states) + UIOverlay (8 states) for game logic/presentation separation
3. **Non-nullable Session:** `CurrentGameSession.empty()` + `isInitialized()` checks
4. **Two-Phase Game Init:** Load (Menu) → navigate → Start (GameRoute LaunchedEffect)
5. **Route Pattern:** NavController → ViewModel (via `koinViewModel()`) → Screen
6. **QzDispatchers Injection:** Thread safety throughout (recently added to DataStore layer)

### **Testing Coverage**
- **Test Files:** 48 (45 Kotlin test, 3 Java)
- **Test Methods:** 644+ documented
- **Test LOC:** ~24K
- **Test Patterns:** JUnit 4 + MockK + Turbine (StateFlow testing)
- **Gap:** UI-components (55+ composables) have 0 test files; game feature has 11 tests (highest)

---

## Recent Changes Requiring Documentation Updates

### 1. **Settings Module Refactoring** (3 commits)
**Impact:** UI/UX enhancements with new `WheelPicker` component
- **Files Changed:** 12 files (notification dialog, time picker, switch items, ViewModel)
- **New Component:** `WheelPicker.kt` — custom vertical scroll picker with snap-to-center + animations
- **ViewModel Enhancement:** `TimePickerDialogUiState` moved from Composable state to ViewModel
- **String Extraction:** Hardcoded strings moved to `strings.xml`
- **Documentation Needs:**
  - `design-guidelines.md` — Add WheelPicker component documentation & animation specs
  - `codebase-summary.md` — Update settings module section with new dialog state management pattern
  - `code-standards.md` — Add example of moving composable state to ViewModel (lifecycle best practice)

### 2. **Data Layer Thread Safety** (1 commit)
**Impact:** QzDispatchers added to LocalDataStoreManagerImpl
- **File Changed:** `LocalDataStoreManagerImpl.kt` (21 lines modified)
- **Pattern Established:** IO dispatcher injection for DataStore operations
- **Documentation Needs:**
  - `code-standards.md` — Reinforce QzDispatchers pattern in data layer
  - `system-architecture.md` — Update data layer section with dispatcher usage

### 3. **Notification Scheduler Cleanup** (1 commit)
**Impact:** Removed debug delay build config
- **File Changed:** `DailyNotificationScheduler.kt` (5 lines removed)
- **Documentation Needs:** No major update needed; cleanup only

### 4. **Feature Modules Pattern Reinforcement**
Current docs mention pattern but could be clearer:
- **Documentation Needs:**
  - `codebase-summary.md` — Expand feature module section with concrete examples
  - `system-architecture.md` — Add section on FeatureModuleInitializer DI discovery flow

---

## Testing Gaps & Observations

### High-Coverage Modules
- **game:** 11 test files, 14,632 LOC tests (ratio: 1.32 test:source)
- **data:** 16 test files, 4,944 LOC tests (ratio: 1.13 test:source)
- **domain:** 12 test files, 1,988 LOC tests

### Zero-Test Modules
- **ui-components** (55+ composables, 0 tests) — Compose UI testing is complex; consider Compose testing library
- **theme** — Design tokens; minimal test value
- **leaderboard** — Small feature; could benefit from integration tests
- **secrets** — JNI bridge; requires Android device/emulator

---

## Unresolved Questions

1. **Compose UI Testing Strategy:** How should 55+ Qzds* components be tested? Recommended framework/patterns?
2. **WheelPicker Customization:** Is WheelPicker a reusable component for other modules, or settings-specific?
3. **AI Hint Provider Expansion:** Are there plans for additional hint providers beyond Gemini + Local fallback?
4. **Notification Time Persistence:** Is notification time setting stored in DataStore? Confirm in `LocalDataStoreManagerImpl`
5. **Feature Module Performance:** Are dynamic feature modules loaded on-demand or at app startup?
6. **Remote Config Defaults:** Are all Gemini parameters documented in `remote-config-parameters.md`?

---

## Recommendations for Documentation

### Priority 1 (Critical)
1. Update `design-guidelines.md` with WheelPicker component specs & animation timing
2. Add "State Management Best Practices" section to `code-standards.md` with ViewModel state examples
3. Expand `codebase-summary.md` settings module section with dialog state management pattern

### Priority 2 (Important)
4. Document QzDispatchers usage in data layer (`system-architecture.md`)
5. Create subsection in `system-architecture.md` on FeatureModuleInitializer discovery flow with code example
6. Update notification scheduling architecture in `system-architecture.md` with WorkManager diagram

### Priority 3 (Nice-to-have)
7. Add testing strategy section to `code-standards.md` addressing Compose UI testing gap
8. Document RemoteConfig parameter bindings in `remote-config-parameters.md` (Gemini model, temperature, tokens)
9. Create visual diagram showing two-phase game init (Menu → GameRoute → startGame)

---

## File Organization Summary

```
ai-quiz/ (11 modules, 250 src files, 48 test files)
├── app/                    (17 src, 2 test)
├── core/                   (13 src, 4 test)
├── data/                   (50 src, 16 test) ← Largest module
├── domain/                 (18 src, 12 test)
├── theme/                  (5 src, 0 test)
├── ui-components/          (58 src, 0 test) ← Most Composables
├── secrets/                (5 src, 1 test)
├── feature/game/           (57 src, 11 test) ← Highest test:source ratio
├── feature/menu/           (9 src, 1 test)
├── feature/settings/       (13 src, 1 test) ← Recent refactoring
└── feature/leaderboard/    (5 src, 0 test)
```

**Total:** 250 source + 48 test = 298 Kotlin files, ~17.6K source LOC, ~24K test LOC

---

Generated: March 7, 2026 | Status: Clean workspace

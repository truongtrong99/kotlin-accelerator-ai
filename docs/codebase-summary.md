# AI Quiz - Codebase Summary

**Last Updated**: March 28, 2026 | **Status**: Screen Transitions + Game History + Category Picker + Vietnamese i18n + Accessibility, 12 modules, 298 source files
**Metrics**: 12 Gradle modules | 298 source files + 48 test files | ~17.8K LOC source + ~13K LOC tests
**Architecture**: Modular MVVM + Clean Architecture with dynamic feature loading | **Pattern**: Dual FSM (GamePhase + UIOverlay)
**Stack**: Kotlin 2.3.0 | Compose BOM 2026.01.00 | Koin 4.1.1 | Supabase 3.3.0 | Firebase BOM 34.8.0 | WorkManager 2.11.0 | AGP 9.0.0 | Gradle 8.13.2
**Status**: Fully modularized with DI composition, cross-module navigation, email/password auth, charging sync, qualified coroutine scopes, convention plugins for Gradle, JaCoCo, Compose

---

## 1. Module Architecture

### 1.1 Module Dependency Graph

```
build-logic/ (Convention plugins for Gradle configuration)
  └─ convention/ (Android, Compose, JaCoCo, Kotlin configs)
app/ (Entry point, bootstraps all modules)
  ├─ core/ (Infrastructure - no deps)
  ├─ data/ (Data layer → core)
  ├─ domain/ (Business logic → core, data)
  ├─ theme/ (Design system - no deps)
  ├─ ui-components/ (Components → core, theme)
  └─ feature/* (Dynamic features → core, data, domain, theme, ui-components)
      ├─ game/
      ├─ menu/ (includes settings subpackage)
      └─ leaderboard/
```

### 1.2 Build Logic Module (:build-logic - convention plugins, ~303 LOC)

**Responsibility**: Gradle convention plugins for shared build configuration across modules

| Component | Purpose |
|-----------|---------|
| **AndroidApplicationConventionPlugin** | Shared Android app config (SDK versions, compileSdk, minSdk) |
| **AndroidComposeConventionPlugin** | Compose compiler configuration (metrics, strong skipping) |
| **JacocoConventionPlugin** | JaCoCo coverage setup with AGP 9/Gradle 9 compatibility |
| **KotlinAndroidProjectExtension** | Shared Kotlin compiler configuration across all Android modules |

**Files**: `src/main/kotlin/convention/` with plugin registrations in `build.gradle.kts`

### 1.3 Core Module (:core - 17 files, 795 LOC)

**Responsibility**: Cross-cutting infrastructure, reusable across all modules

| Component | Purpose |
|-----------|---------|
| **FeatureRegistry** | Reflection-based discovery of feature DI initializers |
| **FeatureModuleInitializer** | Contract for feature modules to provide Koin modules |
| **FeatureNavigationRegistry** | Discovers feature navigation providers at runtime |
| **FeatureNavigationProvider** | Contract for feature navigation route registration |
| **Routes** | Serializable route data classes (MenuRoute, GameRoute, etc) |
| **QzDispatchers** | Testable coroutine dispatcher abstraction |
| **ScopeQualifier** | Enum for SINGLETON vs FACTORY CoroutineScope qualification (NEW - Mar 1) |
| **UseCase / FlowUseCase** | Base classes for business logic |
| **Utilities** | DeviceIdProvider, NumberFormatting, BadgeType |

### 1.4 Data Module (:data - 72 files, 4,680 LOC)

**Responsibility**: Remote (Supabase) and local (DataStore) data access, Firebase services, AI hints, game history

| Component | Purpose |
|-----------|---------|
| **Repositories** | Question, Leaderboard, Audio, Haptic, AI Hint, **GameHistory** repositories |
| **GameHistory** | GameHistoryEntry model, GameHistoryRepository interface, LocalGameHistoryRepository (DataStore backed) |
| **Supabase Client** | API client configuration, REST endpoints |
| **DataStore Manager** | Local encrypted preferences (profiles, history, streaks) |
| **Models** | Data transfer objects, API responses |
| **Analytics Service** | AnalyticsManager, FirebaseAnalyticsManager, AnalyticsEvent enum |
| **Remote Config Service** | RemoteConfigManager, FirebaseRemoteConfigManager, RemoteConfigKey constants |
| **AI Hint Service** | AIHintServiceImpl, GeminiHintProvider (Ktor REST), LocalHintProvider fallback |
| **AI Models** | GeminiHintRequest, GeminiHintResponse with token counting & usage metadata |

### 1.5 Domain Module (:domain - 30 files, ~1,500 LOC)

**Responsibility**: Business logic, use cases, auth error handling

| Component | Purpose |
|-----------|---------|
| **GameManager** | Core game orchestration (GamePhase FSM, state coordination) |
| **UserProfileManager** | Profile, XP, levels, ranks |
| **AuthService** | Google OAuth + Supabase integration (Google + email/password) |
| **SyncManager** | Local/remote profile synchronization |
| **LifelineHelper** | 50:50, Audience Poll, AI Assistant logic |
| **AuthErrorMapper** | Maps Supabase errors to user-friendly strings |
| **Email Auth Use Cases** | SignInWithEmailUseCase, SignUpWithEmailUseCase, ResetPasswordUseCase, VerifyRecoveryOtpUseCase, UpdatePasswordUseCase |

### 1.6 Theme Module (:theme - 5 files, 373 LOC)

**Responsibility**: Material 3 design system, reusable across all modules

| Component | Purpose |
|-----------|---------|
| **Colors** | Material 3 color scheme |
| **Typography** | Text styles, fonts |
| **Dimens** | Spacing, padding, sizes |
| **Compose Theme** | Application theme setup |

### 1.7 UI Components Module (:ui-components - 58 files, ~5,800 LOC)

**Responsibility**: 55+ reusable Qzds* components used by all features

| Category | Count | Examples |
|----------|-------|----------|
| **Buttons** | 3 | QzdsGameButton, QzdsActionButton, QzdsIconButton |
| **Avatars** | 2 | QzdsAvatar, QzdsAvatarLevel |
| **Cards** | 2 | QzdsCard, QzdsOptionCard |
| **Text** | 3 | QzdsAnimatedText, QzdsMoneyCounter, QzdsTimer |
| **Effects** | 5 | QzdsGlitchEffect, animations, sync indicator |
| **Auth Components** | 15+ | QzdsEmailAuthForm, QzdsSignInFields, QzdsSignUpFields, QzdsVerifyOtpFields, QzdsUpdatePasswordDialog, QzdsForgotPasswordFields, QzdsResetPasswordFields, QzdsEmailAuthDialog, QzdsSignOutConfirmDialog |
| **Leaderboard** | 2 | QzdsSkeletonRow (shimmer row), LeaderBoardProfile (Crossfade skeleton-in-frame) |
| **Other** | 24+ | Modal, overlay, dialog, utility components |

### 1.8 Feature Modules (feature/game|menu|settings|leaderboard)

Each feature module follows a consistent pattern with autonomous DI & navigation:

| Feature | Files | Key Responsibility |
|---------|-------|-------------------|
| **game** | ~72 | Game orchestration, FSM (GamePhase + UIOverlay), AI assistant dialog, 10+ dialogs, category display, tests |
| **menu** | ~40 | Quiz selection, Google OAuth + email auth, navigation hub, GameHistoryDialog, CategoryPickerDialog, BizData pattern (MenuBizData → contentState + dialogState), daily streak display, **Settings subpackage** (preferences, permissions, audio/notification toggles, app version display) |
| **leaderboard** | 5 | Rankings display, profile cards |

**Feature Module Pattern**:
- `FeatureModuleInitializer`: Provides Koin modules for feature dependencies
- `FeatureNavigationProvider`: Registers feature routes into AppNavHost
- `Route` composables: Create ViewModels via `koinViewModel<T>()` (never as parameter)
- `ViewModel` classes: StateFlow-based state management
- `Screen` composables: Pure UI rendering (no business logic)

### 1.9 App Module (:app - 17 files, 950 LOC)

**Responsibility**: Application entry point, bootstrap, global routing, background sync

| Component | Purpose |
|-----------|---------|
| **LauncherActivity** | Android entry point, SplashScreen API, lifecycle management |
| **App.kt** | Koin DI bootstrap, feature discovery via FeatureRegistry, sync scheduling |
| **AppNavHost** | Master route registry, feature discovery, navigation callbacks |
| **NavTransitions.kt** | Screen transition animations with design tokens (NEW - Mar 28) |
| **SplashRoute/ViewModel** | Loading screen, auth check, feature initialization |
| **Notifications** | WorkManager daily quiz notifications, BigTextStyle formatting |
| **ChargingSyncWorker** | 24h periodic sync on device charging |
| **ScheduleChargingSyncUseCase** | Schedules charging sync with network check |

---

## 2. Key Architectural Patterns

### 2.1 Route Pattern (Compose Integration Layer)

**Pattern**: Route composable acts as integration point between navigation and features

```kotlin
@Composable
fun GameRoute(navController: NavController) {
    // Create ViewModel inside route via Koin
    val gameViewModel: GameViewModel = koinViewModel()

    // Collect state with lifecycle awareness
    val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()

    // Handle navigation events
    LaunchedEffect(Unit) {
        gameViewModel.navigationEvent.collect { event ->
            navController.navigate(event.route)
        }
    }

    // Render UI
    GameScreen(uiState, onAnswerSelected = { gameViewModel.answerQuestion(it) })
}
```

**Key**: ViewModel created INSIDE Route via `koinViewModel()`, never as parameter.

### 2.2 Feature Module Discovery

**Dynamic loading** at app startup (App.kt):

```kotlin
// App.kotlin
startKoin {
    modules(
        coreModule,
        dataModule,
        domainModule,
        viewModelModule,
        notificationModule,
        // Dynamic feature loading:
        *FeatureRegistry.discoverFeatureModules().toTypedArray()
    )
}

// Navigation discovery in AppNavHost:
val featureNavigationProviders = FeatureNavigationRegistry
    .discoverFeatureNavigationProviders()
```

**Implementation**: Manual class loading via reflection:
- `FeatureRegistry` attempts to load hardcoded class names (GameFeatureInitializer, MenuFeatureInitializer, etc)
- Graceful error handling if module not installed
- Enables dynamic feature toggling

### 2.3 Dual FSM (State Management)

**GamePhase** (6 states):
```
NotStarted → Loaded → Playing → Answered(selectedAnswer, isCorrect, revealState) → GameOver(finalAmount) | Victory(totalAmount)
```

**UIOverlay** (8 states):
```
None, MoneyLadder, ConfirmWalkAway, ConfirmExitGame, WatchAdPrompt, Explanation, AudiencePollResults, AIAssistantHint
```

**Benefit**: Decouples game logic (GamePhase) from UI presentation (UIOverlay).

### 2.4 Non-Nullable Session Pattern

```kotlin
val session: CurrentGameSession = _currentSession.value
// Always safe because session = empty() when uninitialized
if (!session.isInitialized()) return  // Check instead of null
```

---

## 3. Koin Multi-Module DI Setup

**Module Loading Order** (in App.kt):

```
1. coreModule (QzDispatchers, navigation, utilities)
2. dataModule (Repositories, Supabase client)
3. domainModule (Managers, services)
4. viewModelModule (Splash ViewModel)
5. notificationModule (WorkManager)
6. Feature modules (discovered via FeatureRegistry)
   - GameModule (GameViewModel, GameManagerImpl)
   - MenuModule (MenuViewModel, SettingsViewModel)
   - LeaderboardModule (LeaderboardViewModel)
```

**Key Pattern**: Each module declares only its own dependencies. No circular references.

---

## 4. Key Files Reference

### 4.1 Core Infrastructure

| File | Purpose | LOC |
|------|---------|-----|
| core/di/FeatureRegistry.kt | Dynamic feature discovery | 50 |
| core/di/FeatureModuleInitializer.kt | Feature DI contract | 3 |
| core/navigation/FeatureNavigationRegistry.kt | Navigation provider discovery | 60 |
| core/navigation/Routes.kt | Serializable route objects | 15 |
| core/dispatchers/QzDispatchers.kt | Dispatcher abstraction | 8 |

### 4.2 App Bootstrapping

| File | Purpose | LOC |
|------|---------|-----|
| app/LauncherActivity.kt | Entry point | 40 |
| app/App.kt | Koin setup, feature discovery | 30 |
| app/AppNavHost.kt | Route registry, feature integration | 80 |
| app/di/AppModule.kt | ViewModel factories | 25 |

### 4.3 Feature Game

| File | Purpose | LOC |
|------|---------|-----|
| feature/game/screen/GameRoute.kt | Integration layer | 80 |
| feature/game/screen/GameScreen.kt | UI rendering | 120 |
| feature/game/screen/GameViewModel.kt | State management | 150 |
| feature/game/domain/manage/GameManagerImpl.kt | FSM orchestrator | 560 |
| feature/game/domain/game/AnswerProcessor.kt | Answer validation | 119 |
| feature/game/dialog/GameDialog.kt | Sealed dialog interface | 50 |

---

## 5. Testing Architecture

| Test File | Focus | Test Count |
|-----------|-------|-----------|
| GameManagerImplTest | FSM, lifelines, state | 85+ |
| GameViewModelTest | ViewModel lifecycle, timer | 35+ |
| MenuViewModelTest | UI state, navigation | 42+ |
| SyncManagerImplTest | Data sync, conflicts | 38+ |
| UserProfileManagerImplTest | Level calc, XP, ranks | 28+ |
| **Total** | Comprehensive coverage | **644** |

---

## 6. Metrics (Mar 4, 2026)

| Metric | Value |
|--------|-------|
| **Gradle Modules** | 12 (build-logic, app, core, data, domain, theme, ui-components, feature/*, secrets) |
| **Kotlin Files** | 298 source + 48 test files |
| **Total LOC** | ~17.8K source + ~13K test |
| **Feature Modules** | 4 (game, menu, settings, leaderboard) |
| **Qzds Components** | 55+ (includes 15+ email auth components, 2 new dialog components) |
| **Test Files** | 48 files (710+ test methods) |
| **Audio Files** | 10 production files (1.8 MB) |
| **Haptic Feedback** | 3 files (HapticManager + VibratorHapticManager + HapticType) |
| **WorkManager Tasks** | 2 (DailyQuizWorker + ChargingSyncWorker) |
| **Localization** | 6 modules with Vietnamese (values-vi/strings.xml in app, data, domain, feature/game, feature/menu, ui-components) |
| **Accessibility** | 30+ contentDescription attributes on AsyncImage components |
| **Compile Target** | Android 36, Min SDK 26, JVM 17 |

---

## 7. AI & Notification Features

### AI Hint System
- **Gemini Integration**: Primary provider via Ktor REST client with 1 retry, model=gemini-2.0-flash
- **Fallback**: LocalHintProvider with pre-defined hints if Gemini fails
- **Config**: Remote Config drive (api key, model, confidence ranges, retry logic, prompt template)
- **Metadata**: Token counting (prompt/candidate/total), usage tracking
- **UI**: AIAssistantDialog with loading state, confidence badge, error handling
- **Dispatcher**: Injectable coroutine dispatcher for testability

### Notifications
- **WorkManager**: Daily quiz reminders, daily restart, reschedule on boot
- **Format**: BigTextStyle with question preview, tap to open
- **Settings**: Toggle in Settings screen, respects user preference

## 8. Game History & Category System (NEW - Mar 28)

### Game History Tracking
- **Model**: `GameHistoryEntry` with timestamp, final amount, questions answered, category, streak
- **Repository**: `GameHistoryRepository` interface + `LocalGameHistoryRepository` (DataStore backed)
- **Persistence**: DataStore-based local storage with JSON serialization
- **Display**: GameHistoryDialog showing recent 20 games with filters
- **Stats**: Best score + daily streak display on menu screen

### Category System
- **Categories**: 6 available (General, Science, History, Sports, Entertainment, Technology)
- **Selection**: CategoryPickerDialog shown before game initialization
- **Display**: Category shown on game screen during gameplay
- **Integration**: Category influences question set and difficulty distribution

## 9. Known Limitations

- Mock Vietnamese questions (needs real data from Supabase)
- Feature modules not yet fully dynamic (always compiled in)
- i18n infrastructure ready (English + Vietnamese complete)

---

**See Also**: [System Architecture](system-architecture.md) | [Code Standards](code-standards.md) | [Project Roadmap](project-roadmap.md)

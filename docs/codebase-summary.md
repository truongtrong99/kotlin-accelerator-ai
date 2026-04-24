# AI Quiz - Codebase Summary

**Last Updated**: April 19, 2026 | **Status**: DRE-KT Migration + Paywall Feature + 7 Side Effect Handlers + Detekt, 12 modules, ~300 source files
**Metrics**: 12 Gradle modules | ~300 source files + 48 test files | ~18K LOC source + ~13K LOC tests
**Architecture**: Modular MVVM + Clean Architecture with DRE-KT pure reducer pattern | **Pattern**: GameStateMachine (pure reducer) + 7 SideEffectHandlers + Dual FSM
**Stack**: Kotlin 2.3.0 | Compose BOM 2025.12.01 | Koin 4.1.1 | Supabase 3.2.6 | Firebase BOM 34.8.0 | DRE-KT (dev.drekt) | WorkManager 2.11.0 | AGP 9.0.0 | Gradle 8.13.2 | Detekt
**Status**: Fully modularized DRE-KT architecture, cross-module navigation, email auth, charging sync, 7 handlers, convention plugins, Detekt static analysis, paywall feature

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

**Responsibility**: Gradle convention plugins for shared build configuration, Detekt static analysis integration

| Component | Purpose | LOC |
|-----------|---------|-----|
| **AndroidApplicationConventionPlugin** | Shared Android app config (SDK versions, compileSdk, minSdk) | 30 |
| **AndroidComposeConventionPlugin** | Compose compiler configuration (metrics, strong skipping) | 25 |
| **AndroidLibraryConventionPlugin** | Library config + auto-applies Detekt | 20 |
| **AndroidFeatureConventionPlugin** | Feature module config + auto-applies Detekt | 20 |
| **DetektConventionPlugin** (NEW) | Detekt static analysis (warning-only, ignores compose & complexity rules) | 57 |
| **JacocoConventionPlugin** | JaCoCo coverage setup with AGP 9/Gradle 9 compatibility | 40 |
| **KotlinAndroidProjectExtension** | Shared Kotlin compiler configuration across all Android modules | 35 |

**Detekt Config**: `config/detekt/detekt.yml` (118 lines) + Compose rules plugin (`io.nlopez.compose.rules`). Auto-applied to all library & feature modules, warning-only enforcement.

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

### 1.8 Feature Modules (feature/game|menu|paywall)

Each feature module follows a consistent pattern with autonomous DI & navigation:

| Feature | Files | Key Responsibility |
|---------|-------|-------------------|
| **game** | ~72 | Game FSM (GameStateMachine pure reducer + 7 handlers), GamePhase + GameUiOverlay, AI assistant dialog, 10+ dialogs, category display, tests |
| **menu** | ~55 | Quiz selection, Google OAuth + email auth, navigation hub, GameHistoryDialog, CategoryPickerDialog, **Settings subpackage** (preferences, permissions, audio toggles), **Leaderboard subpackage** (rankings display, profile cards) |
| **paywall** | 6 | Premium subscription UI, PaywallViewModel, PaywallScreen, DI setup (NEW) |

**Feature Module Pattern**:
- `FeatureModuleInitializer`: Provides Koin modules for feature dependencies
- `FeatureNavigationProvider`: Registers feature routes into AppNavHost
- `Route` composables: Create ViewModels via `koinViewModel<T>()` (never as parameter)
- `ViewModel` classes: StateFlow-based state management (or DreStoreViewModel for game)
- `Screen` composables: Pure UI rendering (no business logic)

**Note**: Settings and Leaderboard are subpackages within menu module, not separate dynamic features.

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

### 4.3 Feature Game (DRE-KT Architecture)

| File | Purpose | LOC |
|------|---------|-----|
| feature/game/viewmodel/GameViewModel.kt | DreStoreViewModel dispatcher | 257 |
| feature/game/domain/manage/GameStateMachine.kt | Pure reducer (Reducer trait) | 544 |
| feature/game/domain/manage/GameAsyncOpExecutor.kt | Async operations executor | 85 |
| feature/game/domain/manage/handler/TimerSideEffectHandler.kt | Timer side effects | 30 |
| feature/game/domain/manage/handler/FeedbackSideEffectHandler.kt | Audio/haptics | 33 |
| feature/game/domain/manage/handler/AnalyticsSideEffectHandler.kt | Event tracking | 15 |
| feature/game/domain/manage/handler/NavigationSideEffectHandler.kt | Navigation events | 19 |
| feature/game/domain/manage/handler/OverlaySideEffectHandler.kt | Overlay queue management | 40 |
| feature/game/domain/manage/handler/GameStatsSideEffectHandler.kt | Game stats tracking | 33 |
| feature/game/domain/manage/GameState.kt | DreState data class | 40 |
| feature/game/domain/manage/GameAction.kt | DreAction sealed interface | 60 |
| feature/game/domain/manage/GameSideEffect.kt | DreEffect sealed interface | 55 |
| feature/game/domain/manage/GameAsyncOp.kt | DreAsyncOp sealed interface | 20 |
| feature/game/screen/GameScreenMapper.kt | Dialog mapping | 291 |
| feature/game/domain/util/AnswerProcessor.kt | Answer validation | 119 |
| feature/game/dialog/GameDialog.kt | Sealed dialog interface | 50 |

---

## 5. Testing Architecture

| Test File | Focus | Test Count |
|-----------|-------|-----------|
| GameStateMachineTest | Pure reducer logic, state transitions | 48+ |
| GameViewModelTest | Dispatcher, async operations | 35+ |
| AnalyticsSideEffectHandlerTest | Event tracking | 12+ |
| FeedbackSideEffectHandlerTest | Audio/haptics | 14+ |
| NavigationSideEffectHandlerTest | Navigation events | 10+ |
| TimerSideEffectHandlerTest | Timer management | 16+ |
| MenuViewModelTest | UI state, navigation | 42+ |
| SyncManagerImplTest | Data sync, conflicts | 38+ |
| UserProfileManagerImplTest | Level calc, XP, ranks | 28+ |
| **Total** | Comprehensive coverage | **710+** |

**Note**: GameManagerImplTest (1842 lines), GamePhaseTransitionsTest (618 lines), OverlayControllerTest (505 lines) deleted after DRE-KT migration. Replaced with GameStateMachineTest + handler-specific tests.

---

## 6. Metrics (Apr 19, 2026)

| Metric | Value |
|--------|-------|
| **Gradle Modules** | 12 (build-logic, app, core, data, domain, theme, ui-components, feature/game, feature/menu, feature/paywall, secrets) |
| **Kotlin Files** | ~300 source + 48 test files |
| **Total LOC** | ~18K source + ~13K test |
| **Feature Modules** | 3 (game, menu, paywall) |
| **Side Effect Handlers** | 7 (Timer, Feedback, Analytics, Navigation, Overlay, GameStats, AsyncOpExecutor) |
| **Qzds Components** | 55+ (includes 15+ email auth components) |
| **Test Files** | 48 files (710+ test methods) |
| **Audio Files** | 10 production files (1.8 MB) |
| **Haptic Feedback** | 3 files (HapticManager + VibratorHapticManager + HapticType) |
| **WorkManager Tasks** | 2 (DailyQuizWorker + ChargingSyncWorker) |
| **Localization** | 6 modules with Vietnamese (values-vi/strings.xml) |
| **Accessibility** | 30+ contentDescription attributes |
| **Compile Target** | Android 36, Min SDK 26, JVM 17 |
| **Static Analysis** | Detekt (118-line config, warning-only, Compose rules plugin) |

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

## 9. Build Optimization (R8/ProGuard - Apr 22, 2026)

### R8 Code & Resource Shrinking

**Configuration**:
- Release builds enable `isMinifyEnabled = true` + `isShrinkResources = true`
- ProGuard rules files: app/, core/, data/, domain/, secrets/

**Size Impact**:
- Debug APK: 33 MB
- Release APK (with R8): 7.2 MB (78% reduction)

**Critical Rules**:
- Feature module discovery classes (FeatureModuleInitializer, NavigationProvider) kept via reflection
- Kotlin serialization serializers kept ($$serializer classes)
- Third-party library compatibility (Ktor, Supabase, Koin, DRE-KT)
- NDK/JNI secret bridge classes preserved for runtime loading

---

## 10. Known Limitations

- Mock Vietnamese questions (needs real data from Supabase)
- Feature modules not yet fully dynamic (always compiled in)
- i18n infrastructure ready (English + Vietnamese complete)

---

**See Also**: [System Architecture](system-architecture.md) | [Code Standards](code-standards.md) | [Project Roadmap](project-roadmap.md)

# Codebase Summary

## Module Overview

10 modules + 1 build-logic convention set. Dependency graph:

```
:app (entry point)
├── :feature:game (dynamic) → :domain, :data, :core, :ui-components, :theme
├── :feature:menu (dynamic) → :domain, :data, :core, :ui-components, :theme
├── :feature:paywall (dynamic) → :domain, :core, :ui-components, :theme
├── :domain → :core, :data
├── :data → :core
├── :core → (no upstream deps)
├── :ui-components → :theme
├── :theme → (no upstream deps)
└── :secrets (NDK bridge)
```

| Module | Files | Type | Purpose |
|--------|-------|------|---------|
| :app | 21 | App | Entry point, LauncherActivity, SplashScreen, AppNavHost, WorkManager, RevenueCat init |
| :core | 22 | Library | UseCase/FlowUseCase bases, QzDispatchers, FeatureRegistry, config gates, navigation |
| :data | 84 | Library | Repositories (5), Services (6), Koin dataModule, models |
| :domain | 40 | Library | Use cases (20+), Managers (3), AuthErrorMapper, Koin domainModule |
| :theme | 27 | Library | QzdsTheme, 40+ token providers (color, spacing, typography, elevation, shape, motion) |
| :ui-components | 70 | Library | 69 Qzds* composables (auth, button, dialog, avatar, text, radio, menu, leaderboard, game, effect, sync) |
| :feature:game | 74 | Dynamic Feature | GameViewModel (DRE-KT), GameStateMachine, 6 handlers, 1 async executor, 8 dialogs, lifelines |
| :feature:menu | 70 | Dynamic Feature | 4 ViewModels (DRE-KT), 7 side-effect handlers, auth dialogs, settings, leaderboard |
| :feature:paywall | 7 | Dynamic Feature | PaywallViewModel (simple StateFlow), RevenueCat UI, tier display + purchase |
| :secrets | N/A | NDK | XOR-obfuscated keys via JNI bridge (libkta-secrets.so) |
| build-logic | 7 | Convention Plugins | kta.android.library, kta.android.feature, kta.android.compose, kta.jacoco, kta.detekt |

---

## Layer Structure

### Presentation Layer (:app, :feature:*)
- **Entry:** app/src/main/kotlin/com/creative/kta/LauncherActivity.kt
- **App Setup:** app/src/main/kotlin/com/creative/kta/App.kt (Koin + Timber + RevenueCat + FeatureRegistry)
- **Root Scaffold:** app/src/main/kotlin/com/creative/kta/AppContent.kt
- **Navigation Host:** app/src/main/kotlin/com/creative/kta/navigation/AppNavHost.kt
- **Splash Screen:** app/src/main/kotlin/com/creative/kta/ui/launcher/splash/SplashRoute.kt (SplashScreen + SplashViewModel)
- **Dynamic Features:** Each feature module (game, menu, paywall) provides a Route entry point:
  - feature/game/src/main/kotlin/com/creative/kta/feature/game/ui/screen/GameRoute.kt
  - feature/menu/src/main/kotlin/com/creative/kta/feature/menu/ui/screen/MenuRoute.kt
  - feature/paywall/src/main/kotlin/com/creative/kta/feature/paywall/ui/screen/PaywallRoute.kt

**ViewModels:**
- All use DRE-KT `DreStoreViewModel<State, Action, Effect, AsyncOp>` base (except PaywallViewModel which uses simple StateFlow)
- Located in `{module}/ui/viewmodel/{Name}ViewModel.kt`
- Thin dispatchers (200-300 LOC), reducer logic separated into domain managers/state machines

**Routes (Screen Integration):**
- Suffix: `*Route.kt`
- Create ViewModel via `koinViewModel<MyViewModel>()`
- Never pass ViewModel as parameter
- Connect NavController → ViewModel → Screen

**Composables:**
- Screen composables: `{Name}Screen.kt` (root content composable)
- Dialog composables: `dialog/{Name}Dialog.kt`
- Reusable components: `:ui-components` module (Qzds* prefix)

### Domain Layer (:domain)
- **Location:** domain/src/main/kotlin/com/creative/kta/domain/

**Use Cases (20+ total):**
- Pattern: `{Domain}UseCase.kt` extends `UseCase<Input, Output>` or `FlowUseCase<Input, Output>`
- Wrap single service/repository calls
- For `Result<T>`: Real UseCase backed by injected service/repository

**Grouped by Domain:**
- **Auth (7):** SignInWithGoogle, SignInWithEmail, SignUpWithEmail, SignOut, ResetPassword, VerifyRecoveryOtp, UpdatePassword
- **Achievements (2):** GetAchievements, CheckAchievements
- **Daily Challenges (3):** GetDailyChallengeStatus, SubmitDailyChallenge, GetDailyLeaderboard
- **Subscriptions (4):** GetOfferings, CheckPremiumStatus, PurchasePackage, RestorePurchases

**Managers (3):**
- UserProfileManager — UserService, user preferences, session lifecycle
- AchievementManager — AchievementRepository, badge criteria evaluation
- SubscriptionManager — RevenueCat integration, isPremium Flow + offerings

**Models:**
- AppUser (name, email, avatar, stats, joinDate)
- QuizData (question, options, correctAnswer, explanation)
- LifelineState (audience, fifty50, phone usages)
- MoneyLadderLevel (amount, difficulty)
- LeaderboardEntry (rank, username, score, timestamp)
- DailyChallengeScore (date, score, completed)
- GameHistoryEntry (id, score, duration, timestamp)

**Error Handling:**
- AuthErrorMapper.kt — Maps auth exceptions to user-friendly messages
- All Result<T> returns from use cases

### Data Layer (:data)
- **Location:** data/src/main/kotlin/com/creative/kta/data/

**Repositories (5):**
- QuestionRepository — Supabase + local cache
- GameHistoryRepository — Supabase + DataStore sync
- AchievementRepository — Supabase
- DailyChallengeRepository — Supabase + local refresh logic
- LeaderboardRepository — Supabase with caching + refresh throttling

**Services (6):**
- **AuthService (Supabase)** — Email/password, Google OAuth, session recovery, password reset
- **UserService (Supabase)** — Fetch profile, upsert profile on sync
- **SubscriptionService (RevenueCat)** — IAP, entitlements, offerings, purchase/restore
- **AIHintService (Primary: Gemini via Ktor, Fallback: Local)** — HTTP POST to Gemini API with chat history
- **AnalyticsManager (Firebase)** — Event logging (game_start, game_end, achievement_unlocked, etc.)
- **RemoteConfigManager (Firebase)** — Feature flags, question pool version, paywall messages

**Audio & Haptic:**
- AudioManager — SoundPool-backed playback (correct/wrong/victory sounds, background music)
- HapticManager — Vibration patterns for game events

**Sync:**
- SyncManager — Triggered on auth state changes, syncs profile + achievements to Supabase
- ChargingSyncWorker — WorkManager job, syncs on device charging (background)

**Models (DTOs):**
- Entities for Supabase (questions, scores, leaderboard)
- DataStore Proto models for local cache
- Ktor JSON models for Gemini API responses

**DI Module (dataModule):**
- Provider singleton instances for all repos + services
- Qualifier: AIHintProviderType.GEMINI vs AIHintProviderType.LOCAL

### Core Layer (:core)
- **Location:** core/src/main/kotlin/com/creative/kta/core/

**UseCase Bases:**
- `UseCase<Input, Output>` — `suspend operator fun invoke(input): Output`
- `FlowUseCase<Input, Output>` — `operator fun invoke(input): Flow<Output>`

**QzDispatchers:**
- Interface abstracting `Dispatchers.IO`, `Dispatchers.Main`, `Dispatchers.Default`
- Inject everywhere; never use `Dispatchers.IO` directly
- Tests: Use `TestDispatchers(testScheduler)`

**Feature Discovery:**
- FeatureModuleInitializer — Interface each feature implements (provides Koin module)
- FeatureNavigationProvider — Interface each feature implements (provides routes)
- FeatureRegistry — App discovers + registers all dynamic features at startup

**ScopeQualifier:**
- Enum: SINGLETON (app-wide, survives process death) vs FACTORY (caller-owned)
- Used when injecting CoroutineScope for different lifecycle needs

**Config Gates:**
- PremiumGateConfig — Checks isPremium before enabling features
- DailyChallengeGateConfig — Checks if daily challenge available today
- LevelConfig — Money ladder, difficulty progression, payouts

**Navigation:**
- Routes enum — All app routes (splash, game, menu, paywall)
- FeatureNavigationRegistry — Dynamic feature route registration

**DI Module (coreModule):**
- Provides UseCase/FlowUseCase as open singletons
- Provides QzDispatchers impl, ScopeQualifier, config gates

### Theme Layer (:theme)
- **Location:** theme/src/main/kotlin/com/creative/kta/theme/

**QzdsTheme Composable:**
- Entry point for all theme state
- Handles light/dark mode + system theme detection

**Token Providers (40+):**
- QzdsColorTokens — Primary, secondary, tertiary, surface, error, background
- QzdsGameColorTokens — Game-specific (correct green, wrong red, neutral gray)
- QzdsTypographyTokens — Display, headline, title, body, label styles
- QzdsSpacingTokens — 4, 8, 12, 16, 20, 24, 32, 40, 48, 56, 64dp
- QzdsShapeTokens — Small (4dp), medium (8dp), large (16dp) corner radius
- QzdsElevationTokens — Level 0-5 (0, 1, 3, 6, 8, 12dp)
- QzdsBorderTokens — Stroke width + color
- QzdsIconSizeTokens — Small (16dp), medium (24dp), large (32dp), xlarge (48dp)
- QzdsMotionTokens — Animation presets (spring, tween with durations)
- QzdsOpacityTokens — Disabled (38%), hover (8%), press (12%)
- **Component-Specific Tokens:** Dialog, BottomSheet, Card, Snackbar, Tooltip

**CompositionLocal Providers:**
- QzdsTheme object — Static access (QzdsTheme.colors, .spacing, etc.)
- All tokens exposed via @Composable receiver

### UI Components Layer (:ui-components)
- **Location:** ui-components/src/main/kotlin/com/creative/kta/ui/component/

**69 Qzds* Composables Organized by Category:**

| Category | Components | Count |
|----------|-----------|-------|
| Auth | QzdsTextInput, QzdsPasswordInput, QzdsEmailInput, QzdsOtpInput, QzdsGoogleSignInButton, QzdsEmailAuthButton, QzdsLoadingButton, QzdsCheckbox, QzdsSwitch, QzdsChip | 10+ |
| Button | QzdsButton (filled, outlined, text variants), QzdsIconButton | 2+ |
| Dialog | QzdsDialog, QzdsAlertDialog, QzdsBottomSheet | 3+ |
| Avatar | QzdsAvatar, QzdsAvatarStack, QzdsAvatarGroup | 3+ |
| Text | QzdsText, QzdsHeadline, QzdsBodyText, QzdsLabel | 4+ |
| Radio | QzdsRadio, QzdsRadioGroup | 2+ |
| Menu | QzdsMenu, QzdsMenuItem, QzdsDropdown, QzdsDropdownItem | 4+ |
| Leaderboard | QzdsLeaderboardRow, QzdsLeaderboardList, QzdsLeaderboardHeader | 3+ |
| Game | QzdsAnswerOption, QzdsQuestion, QzdsCountdown, QzdsMoneyLadder, QzdsLifeline, QzdsWinnerDialog | 6+ |
| Effect | QzdsShimmer, QzdsParticleEffect, QzdsConfetti, QzdsGlowEffect, QzdsBlurBehind | 5+ |
| Sync | QzdsOfflineBanner | 1+ |
| Utility | QzdsLinearProgress, dpUtils, progressBorder, HazeUtils | 4+ |
| Shared | UniversalBackground, DialogScaffold | 2+ |

**Patterns:**
- All prefixed with Qzds (Quiz Design System)
- Stability annotations on data classes (@Stable/@Immutable)
- Callback memoization in parent routes
- Animation mandatory for state transitions

---

## Game Feature Detail (:feature:game)

**State Machine:**
- GameStateMachine.kt — Pure reducer, 544 LOC, 19 action handlers
- GamePhase — 5 states: NotStarted, Playing, Answered(selectedAnswer, isCorrect, revealState), GameOver(finalAmount), Victory(totalAmount)
- GameUiOverlay — 8 states: None, MoneyLadder, ConfirmWalkAway, ConfirmExitGame, Explanation, AudiencePollResults, AIAssistantHint, GameEnded

**ViewModel:**
- GameViewModel.kt — 257 LOC, extends DreStoreViewModel
- Thin dispatcher, no game logic (lives in GameStateMachine)

**Side Effect Handlers (6):**
- TimerSideEffectHandler — Countdown management
- FeedbackSideEffectHandler — Audio + haptic playback
- AnalyticsSideEffectHandler — Firebase event logging
- NavigationSideEffectHandler — Route transitions
- OverlaySideEffectHandler — Dialog state management
- GameStatsSideEffectHandler — Game history persistence

**Async Operations:**
- GameAsyncOpExecutor.kt — Executes LoadGame, ProcessAnswer, RequestLifelines
- Separate from side effects (allows parallel processing)

**Game Session:**
- CurrentGameSession.kt — Non-nullable (use empty()), isInitialized() check before access

**Dialogs (8):**
- GameDialog sealed interface (mapper: GameScreenMapper.kt, 291 LOC)
- Eight dialog types for game overlays

**Two-Phase Init:**
1. MenuViewModel.loadNewGame() → navigate to GameRoute
2. GameRoute LaunchedEffect → startGame() (timer starts here)

**DI:**
- GameFeatureInitializer.kt — Provides GameViewModel, managers, handlers via Koin

---

## Menu Feature Detail (:feature:menu)

**4 DRE-KT ViewModels:**
1. MenuViewModel — Quiz selection, game launch, leaderboard toggle
2. SettingViewModel — Audio/haptic toggles, time picker
3. LeaderboardViewModel — Fetch + cache, pull-to-refresh
4. MenuOnboardingViewModel — Multi-step flow, Google sign-in

**Subpackages:**
- ui/viewmodel/ — All 4 ViewModels
- ui/screen/ — MenuRoute, MenuScreen
- ui/dialog/ — MenuDialogLayer, DialogHazeBox, NotificationTimePickerDialog; auth dialogs are provided by `:ui-components` (`QzdsEmailAuthDialog`, `QzdsUpdatePasswordDialog`)
- domain/manage/ — 7 side-effect handlers

**7 Side-Effect Handlers:**
- AuthSideEffectHandler, NavigationSideEffectHandler, AudioSideEffectHandler, HapticSideEffectHandler, AnalyticsSideEffectHandler, LeaderboardSideEffectHandler, NotificationSideEffectHandler

**DI:**
- MenuFeatureInitializer.kt

---

## Paywall Feature Detail (:feature:paywall)

**Simple Architecture:**
- PaywallViewModel.kt — Basic StateFlow (not DRE-KT), ~100 LOC
- PaywallUiState — isLoading, isPurchasing, isPremium, offerings, errorMessage, selectedTier

**RevenueCat Integration:**
- Uses SubscriptionManager + PurchasePackageUseCase + RestorePurchasesUseCase
- Displays available tiers + price
- Handles purchase flow + error messages

**UI:**
- PaywallRoute — Composable route, DialogProperties(usePlatformDefaultWidth=false, decorFitsSystemWindows=false)
- PaywallScreen — Content layout

**DI:**
- PaywallFeatureInitializer.kt

---

## App Entry Point Detail (:app)

**App.kt:**
- Koin initialization (startKoin with appModule + dataModule + domainModule + coreModule)
- Timber setup (debug logging)
- RevenueCat init (build-flag PREMIUM_GATE_ENABLED gated)
- FeatureRegistry discovery (loads all dynamic features)

**LauncherActivity.kt:**
- SplashScreen API setup
- Daily notification scheduling on pause, cancellation on resume
- Background music lifecycle management

**AppContent.kt:**
- Root scaffold wrapper
- NavController setup

**AppNavHost.kt:**
- Navigation graph
- Splash + feature routes

---

## Testing Strategy

**Framework:** JUnit 4 + MockK + Turbine + kotlinx-coroutines-test

**Test File Locations:**
- {module}/src/test/kotlin/.../{TestClass}.kt

**Key Patterns:**
- Dispatchers.setMain(testDispatcher) in @Before
- Turbine .test {} BEFORE triggering actions (WhileSubscribed requirement)
- MockK + Result<T>: Real UseCase + mocked service (not MockK.mockk<UseCase>)
- TestDispatchers(testScheduler) from :core test sources
- advanceUntilIdle() after actions for virtual time advance

**Coverage:**
- Target: 65%+ on :app module (JacocoVerification)
- Aggregated: ./gradlew jacocoTestReportAll
- Per-module: ./gradlew :feature:game:jacocoTestReport

---

## Build Automation

**Convention Plugins (:build-logic):**
- kta.android.library — Kotlin, Compose compiler, Koin, Material 3
- kta.android.feature — Dynamic feature setup
- kta.android.compose — Compose compiler + Detekt compose rules
- kta.jacoco — Code coverage setup
- kta.detekt — Static analysis (warning-only)

**Gradle Commands:**
- `./gradlew assembleDebug` — Build APK
- `./gradlew test` — All unit tests
- `./gradlew jacocoTestReportAll` — Coverage
- `./gradlew detekt` — Static analysis

---

## Key Files Reference

| File | Path | LOC | Purpose |
|------|------|-----|---------|
| Pure Reducer | feature/game/domain/manage/GameStateMachine.kt | 544 | FSM logic, 19 handlers |
| ViewModel (Game) | feature/game/ui/viewmodel/GameViewModel.kt | 257 | Dispatcher only |
| Async Executor | feature/game/domain/manage/GameAsyncOpExecutor.kt | 85 | LoadGame, ProcessAnswer, lifelines |
| Dialog Mapper | feature/game/ui/screen/GameScreenMapper.kt | 291 | Phase + overlay → dialog |
| Auth Service | data/service/auth/AuthService.kt | 50 | Supabase OAuth, email auth |
| Error Mapper | domain/usecase/auth/AuthErrorMapper.kt | 40 | Exception → user message |
| Core DI | core/di/CoreModule.kt | 30 | UseCase singletons, QzDispatchers |
| Data DI | data/di/DataModule.kt | 40 | Repos + services |
| Domain DI | domain/di/DomainModule.kt | 30 | Use cases + managers |
| Feature Registry | core/di/FeatureRegistry.kt | 50 | Dynamic feature discovery |
| Theme Setup | theme/QzdsTheme.kt | 60 | Token providers, mode detection |
| Entry Point | app/App.kt | 30 | Koin setup, RevenueCat init |
| Launcher | app/LauncherActivity.kt | 40 | SplashScreen API, notifications |

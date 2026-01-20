# Scout Report: UI/Presentation Layer Architecture

**Date**: 2026-01-22 | **Scope**: Android Kotlin AI Quiz UI Architecture | **Status**: Complete

---

## Executive Summary

100% Compose UI (12,835 LOC) across 113 files. Route pattern integrates NavController→ViewModel→Screen. 40+ Qzds* components (Quiz Design System prefix), 5 screens (Splash/Menu/Game/Settings/Leaderboard), 12+ dialogs, dual theme/dimension system. MVVM + StateFlow/SharedFlow state management. Haze glass-morphism effects, SoundPool audio triggers, Koin DI per-screen.

---

## 1. Screen Structure & Navigation Flow

### 1.1 Navigation Architecture (AppNavHost.kt)

**Pattern**: Typed routes via Route objects (SplashRouteData, MenuRoute, etc.)

```
SplashRoute (entry)
├── MenuRoute
│   ├── GameRoute
│   ├── SettingRoute
│   └── LeaderboardRoute
```

**Flow**:
- `AppNavHost` creates NavController with startDestination = SplashRouteData
- Each screen defined via extension (splashScreen(), menuScreen(), gameScreen(), etc.)
- Navigation callbacks passed as lambdas to Route composables
- Back navigation via navController.navigateUp()

**Key Files**:
- `/ui/navigation/AppNavHost.kt` - Main NavHost setup
- `/ui/navigation/*.Navigation.kt` - Route definitions (5 files)

---

### 1.2 Screen Details (Route Pattern)

**Route Pattern**: Route composable creates ViewModel inside via `koinViewModel()`, never as parameter.

#### Splash Screen
- **File**: `ui/launcher/splash/SplashRoute.kt` + `SplashScreen.kt`
- **ViewModel**: `SplashViewModel`
- **State**: 
  - `loadingProgress: StateFlow<Float>` - Progress indicator (0-1)
  - `navigationEvent: SharedFlow<SplashNavigationEvent>` - LaunchedEffect collector
- **Navigation**: On navigation event → EmitMenuEvent → SplashRoute callback → NavHost navigates to Menu
- **Features**: Timber logging, pre-load game state

#### Menu Screen
- **File**: `ui/launcher/menu/MenuRoute.kt` + `MenuScreen.kt`
- **ViewModel**: `MenuViewModel`
- **State**:
  - `menuUiState: StateFlow<MenuUiState>` - Combined profile + auth + loading + dialog state
  - `menuUiEvents: SharedFlow<MenuUiEvent>` - Navigation/message events
- **Dialogs**: 
  - `QzdsAuthDialog` - Sign-in
  - `QzdsSignOutConfirmDialog` - Sign-out confirmation
- **Auth Integration**: Google OAuth via `SignInWithGoogleUseCase`
- **Components**: MenuTopCompose, MenuUserPanel, ProfileCard

#### Game Screen
- **File**: `ui/launcher/game/GameRoute.kt` + `GameScreenCompose.kt`
- **ViewModel**: `GameViewModel`
- **State**:
  - `gameScreenUiState: StateFlow<GameScreenUiState>` - Question, answers, money ladder, current level
  - `timerUiState: StateFlow<GameCountDownTimerUiState?>` - Separate 60fps timer flow (optimization)
  - `gameEvents: SharedFlow<GameEvent>` - Snackbar messages, navigation
- **Dialogs**: `GameDialogHost` - FIFO queue of overlays (12+ dialog types)
- **Two-Phase Init**:
  - Phase 1: MenuViewModel.loadNewGame() → navigate to GameRoute
  - Phase 2: GameRoute LaunchedEffect → gameViewModel.startNewGame() → timer starts
- **Components**: QuestionPanel, AnswerOption (4x), GameMoneyAmount, GameFeatureButton (3x lifelines), GameCountDownTimer

#### Settings Screen
- **File**: `ui/launcher/setting/SettingRoute.kt` + `SettingScreen.kt`
- **ViewModel**: `SettingViewModel`
- **Features**: Sound toggle, notification toggle, DataStore persistence

#### Leaderboard Screen
- **File**: `ui/launcher/leaderboard/LeaderBoardScreen.kt`
- **ViewModel**: `LeaderboardViewModel` (to be added)
- **Features**: Time filters (Today/Week/All-Time), global rankings, player profiles

---

## 2. Component Naming Conventions (Qzds Prefix Pattern)

**System**: Quiz Design System (Qzds prefix identifies custom components)

### Naming Convention
- **Qzds* Components**: Custom branded components
  - `QzdsGameButton` - Main CTA button with radial gradient + inner shadow
  - `QzdsAvatar` - Profile avatar with animated progress border (tier-based colors)
  - `QzdsActionButton` - Secondary action button
  - `QzdsGameButton` - Answer buttons, lifeline buttons
  - `QzdsAuthDialog` / `QzdsSignOutConfirmDialog` - Auth dialogs
  - `QzdsGlitchEffect` - Visual effect for error states
  - `QzdsLinearProgress` - Custom progress bar
  - `QzdsSyncIndicator` - Data sync status
  - `QzDsAnimatedText` / `QzDsAnimatedMoneyCounter` / `QzDsAnimatedTextCounter` - Animated text components
  - `QzDigit` - Single digit display

### Component Organization
```
ui/component/
├── button/              → QzdsGameButton, QzdsActionButton (state machines)
├── avatar/              → QzdsAvatar, QzdsAvatarLevel (profile display)
├── auth/                → QzdsAuth, QzdsAuthDialog, QzdsSignOut (auth flows)
├── game/                → answer/, countdown/, lifeline/, money/, question/
│   ├── answer/          → AnswerOption (selectable, correct/wrong states)
│   ├── countdown/       → GameCountDownTimer (16ms tick updates, 60fps)
│   ├── lifeline/        → GameFeatureButton (50:50, Audience, AI Assistant)
│   ├── money/           → GameMoneyAmount (clickable ladder)
│   └── question/        → QuestionPanel (category + text display)
├── dialog/              → QzdsInfoDialog (generic info popup)
├── effect/              → QzdsGlitchEffect (visual feedback)
├── menu/                → MenuUserPanel, TotalGamePlayed, TotalRewardAmount
├── leaderboard/         → LeaderBoardProfile, LeaderBoardTopBar
├── radio/               → RadioSelectableItem, TimeFilter (Leaderboard filters)
├── sync/                → QzdsSyncIndicator (DataStore/remote sync status)
└── text/                → QzDigit, QzDsAnimatedText, QzDsAnimatedMoneyCounter
```

### UI State Pattern
Each component has corresponding UiState class:
- `AnswerOptionUiState` → `AnswerOption` component
- `GameCountDownTimerUiState` → `GameCountDownTimer` component
- `GameFeatureButtonUiState` → `GameFeatureButton` component
- `MenuUserPanelUiState` → `MenuUserPanel` component
- etc.

**Benefit**: Clear separation of state from rendering, enables testing without Compose preview.

---

## 3. ViewModel Patterns & State Management

### 3.1 ViewModel Design Pattern

**4 ViewModels** (factories defined in `viewModelModule`):
1. **SplashViewModel** - Loading progress, navigation event
2. **MenuViewModel** - Auth, profile sync, game start
3. **GameViewModel** - Game orchestration, lifeline triggers, overlay handling
4. **SettingViewModel** - User preferences, audio/notification toggles

### 3.2 State Management Strategy

**Pattern**: StateFlow + SharedFlow with Koin DI

**StateFlow** (observables, UI state):
- Reactive, lifecycle-aware via `collectAsStateWithLifecycle()`
- Combined flows for complex state (e.g., MenuViewModel combines 4 flows)
- Initial value required (prevents null)

**SharedFlow** (events, one-time actions):
- No replay (transient events)
- LaunchedEffect collectors in Route composables
- Example: GameEvent.NavigateToMenu, MenuUiEvent.NavigateToGame

### 3.3 Example: GameViewModel

```kotlin
class GameViewModel(
    private val gameManager: GameManager,
    private val textContentRepository: TextContentRepository,
    private val audioManager: AudioManager,
) : ViewModel(), IGameViewModel {

    // Main state (triggers full screen recomposition)
    override val gameScreenUiState: StateFlow<GameScreenUiState> = combine(
        gameManager.currentSession,
        _isLoading
    ) { session, isLoading ->
        session.toGameScreenUiState(textContentRepository, isLoading)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GameScreenUiState.empty)

    // Separate timer flow (60fps updates, minimal recomposition)
    override val timerUiState: StateFlow<GameCountDownTimerUiState?> = gameManager.timerData
        .map { timerData ->
            if (timerData.isInitialized()) {
                GameCountDownTimerUiState(totalTime, remainingTime)
            } else null
        }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Navigation/debug events
    override val gameEvents: SharedFlow<GameEvent> = _gameEvents.asSharedFlow()

    // Methods: startNewGame(), submitAnswer(), toggleMoneyLadder(), handleGameFeatureClick(), etc.
}
```

**Key Insights**:
- **Separate timer flow**: 16ms tick updates don't trigger full GameScreenUiState recomposition → 60fps smooth
- **distinctUntilChanged()**: Prevents unnecessary recompositions
- **SharingStarted.WhileSubscribed(5_000)**: Shares flow for 5s after last subscriber leaves
- **to*UiState() mappers**: Convert domain models to UI models in flow transforms

### 3.4 Example: MenuViewModel

```kotlin
override val menuUiState: StateFlow<MenuUiState> = combine(
    observeUserProfileUseCase(Unit),
    observeAuthStateUseCase(Unit),
    _isLoading,
    _dialogState
) { profile, auth, loading, dialogState ->
    MenuUiState(
        userProfile = profile,
        authStatus = auth.toMenuAuthStatus(),
        dialogState = dialogState,
        isLoading = loading,
    )
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuUiState.empty)
```

**Pattern**: 4-way combine → Reactive to auth/profile changes + loading spinner + dialog state

### 3.5 Interface Pattern (Testability)

ViewModels implement interfaces:
- `IGameViewModel` - Decouples Route from concrete GameViewModel
- `IMenuViewModel` - Allows mock implementations in tests
- `ISplashViewModel` - Future-proofs against refactoring

Routes inject via interface:
```kotlin
val viewModel: IMenuViewModel = koinViewModel<MenuViewModel>()
```

---

## 4. Theme & Styling Approach

### 4.1 Theme Structure (ui/theme/)

**Files**:
- `Theme.kt` - Material3 AppTheme wrapper (dark mode only)
- `Colors.kt` - 168 color definitions (8 palettes × shades + custom)
- `Dimens.kt` - Spacing + icon sizes (standardized scale)
- `TextTypos.kt` - Material Typography bindings
- `Typos.kt` - Custom typography (alternative to Material3)

### 4.2 Color System

**Palettes** (8 main + custom):
- **Purple** (brand): Purple900-Purple50 + Purple100 (light glow)
- **Grey**, **Black**, **White** (neutrals)
- **Blue**, **Mint**, **Green**, **Red**, **Yellow** (accents)
- **Milestone** (special): MilestoneOrange, MilestoneGold, Silver

**Design**: Material 3 color tokens + custom gradients for glass morphism

```kotlin
// Theme Application
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Purple80,
            secondary = PurpleGrey80,
            tertiary = Pink80
        ),
        typography = AppTypography,
        content = content
    )
}
```

### 4.3 Dimension System (Dimens.kt)

**Standardized Scales**:

| Category | Values | Purpose |
|----------|--------|---------|
| **Radius** | XS(2dp) → XXXLarge(50dp) → Full(999dp) | Corners, round buttons |
| **Spacing** | XXXS(1dp) → Massive(120dp) | Padding/margins |
| **Icon Sizes** | XXS(8dp) → Enormous(120dp) | Component sizing |

**Usage**: `Modifier.padding(SpaceMedium)` → 16dp, `Modifier.size(IconSizeLarge)` → 32dp

### 4.4 Typography (TextTypos.kt)

**Material 3 bindings**:
- `typographyDisplay` - Headline 1 style
- `typographyHeadline` - Headline 2-3 styles
- `typographyTitle` - Title styles
- `typographyBody` - Body text
- `typographyLabel` - Labels
- `typographySubtitle1` / `typographySubtitle2` - Subtitles (common in buttons)

### 4.5 Visual Effects

**Haze Glass-Morphism** (dev.chrisbanes:haze):
- Used in dialogs for frosted glass background blur
- `rememberHazeState()` in Route composables
- `Box.hazeSource(hazeState)` on background
- `QzdsAuthDialog` uses hazeState for blur effect

**Custom Shaders**:
- `QzdsGameButton` - RadialGradientShader for button shine
- `QzdsAvatar` - Border gradient based on tier

**Effects Library**:
- `QzdsGlitchEffect` - Visual error feedback
- `dropShadow()` / `innerShadow()` - Material shadows

---

## 5. DI Setup (Koin Configuration)

### 5.1 Module Organization (AppModule.kt)

**6 Modules** (loaded in App.kt):

1. **coreModule** - Base infrastructure
   - `QzDispatchers` (Dispatchers.Main/IO/Default abstractions)

2. **appModule** - Singletons (15+ definitions)
   - Repositories: QuestionRepository, TextContentRepository, LeaderboardRepository
   - Managers: LocalDataManager, UserProfileManager, AudioManager, SyncManager
   - Services: AuthService, UserService
   - Client: SupabaseClient (singleton)

3. **domainModule** - Business logic
   - GameManager, GameTimer, LifelineHelper
   - AnswerProcessor, OverlayController, OverlayQueueManager

4. **useCaseModule** - Use cases (factory pattern)
   - SignInWithGoogleUseCase, SignOutUseCase
   - ObserveUserProfileUseCase, SyncUserProfileUseCase
   - ObserveAuthStateUseCase

5. **viewModelModule** - ViewModel factories
   - SplashViewModel, MenuViewModel, GameViewModel, SettingViewModel
   - Koin injects dependencies into ViewModel constructors

6. **notificationModule** - WorkManager integration
   - DailyQuizWorker, DailyNotificationScheduler

### 5.2 Koin Injection in Routes

```kotlin
@Composable
fun MenuRoute(...) {
    val viewModel: IMenuViewModel = koinViewModel<MenuViewModel>()
    // ViewModel automatically created with dependencies injected
}
```

**Injection Points**:
- `@inject()` in Activities (LauncherActivity)
- `koinViewModel()` in Route composables (Compose integration)
- Constructor injection in ViewModels (dependency chain)

---

## 6. Entry Point & Initialization

### 6.1 LauncherActivity.kt

```kotlin
class LauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()                  // AndroidX SplashScreen API
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()                     // Full-screen display
        setContent {
            AppTheme {
                AppContent()                   // NavHost setup
            }
        }
    }
    
    override fun onPause() {
        super.onPause()
        scheduleNotificationIfEnabled()        // WorkManager scheduling
    }
}
```

**Key Features**:
- SplashScreen API (cold start optimization)
- Edge-to-edge display
- Notification scheduling on pause

### 6.2 App.kt (Koin Initialization)

```kotlin
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())       // Logging
        startKoin {
            androidLogger(Level.INFO)
            androidContext(this@App)
            workManagerFactory()               // WorkManager DI
            modules(coreModule, appModule, domainModule, useCaseModule, viewModelModule, notificationModule)
        }
        NotificationChannelManager.createChannels(this)
    }
}
```

---

## 7. Key Architectural Decisions

| Decision | Rationale | Impact |
|----------|-----------|--------|
| **Route Pattern** | ViewModel created inside Route, not parameter | Clean composition, no prop drilling |
| **Separate Timer Flow** | 16ms tick updates in isolated StateFlow | 60fps smooth without full recomposition |
| **Qzds* Prefix** | Branded component naming | Instant recognition of custom components in IDE |
| **Interface-based VMs** | IGameViewModel, IMenuViewModel, etc. | Testability, mock implementations |
| **Two-Phase Game Init** | Menu loads game, GameRoute starts timer | Proper lifecycle, no premature starts |
| **Haze Glass-Morphism** | Dev.chrisbanes library | Premium visual feel, blur effects on dialogs |
| **6-Module DI** | Separated concerns (core, app, domain, useCase, viewModel, notification) | Maintainability, clear dependencies |
| **SharedFlow + StateFlow** | Distinct event/state semantics | Type safety, no accidental replays |

---

## 8. Files Inventory

### Screens & Routes (5 total)
```
ui/launcher/
├── splash/
│   ├── SplashRoute.kt               [Route pattern entry]
│   ├── SplashScreen.kt              [Screen UI]
│   ├── SplashViewModel.kt           [ViewModel - loading progress]
│   └── SplashNavigationEvent.kt     [Navigation event]
├── menu/
│   ├── MenuRoute.kt                 [Route pattern, LaunchedEffect collectors]
│   ├── MenuScreen.kt                [Screen UI - profile, buttons, dialogs]
│   ├── MenuViewModel.kt             [ViewModel - auth, sync, navigation]
│   ├── MenuUiState.kt               [State model]
│   ├── MenuUiEvent.kt               [Event model]
│   └── MenuDialogState.kt           [Dialog state enum]
├── game/
│   ├── GameRoute.kt                 [Route pattern, dialog/snackbar handling]
│   ├── GameScreenCompose.kt         [Screen UI - question, answers, money, timer]
│   ├── GameScreenUiState.kt         [State model]
│   ├── GameScreenMapper.kt          [Domain→UI state mapping]
│   └── dialog/                      [12+ dialog content types]
├── setting/
│   ├── SettingRoute.kt              [Route pattern]
│   ├── SettingScreen.kt             [Screen UI - toggles]
│   ├── SettingScreenUiState.kt      [State model]
│   └── SettingViewModel.kt          [ViewModel]
├── leaderboard/
│   ├── LeaderBoardScreen.kt         [Screen UI]
│   ├── LeaderBoardList.kt           [Profile list]
│   └── LeaderBoardTopBar.kt         [Time filter UI]
└── popup/
    ├── DialogScaffold.kt            [Generic dialog wrapper]
    ├── HazeUtils.kt                 [Glass-morphism utilities]
    └── [12+ specialized dialogs]    [AI, audience, money, etc.]
```

### Components (40+ Qzds*)
```
ui/component/
├── button/
│   ├── QzdsGameButton.kt            [Main CTA - radial gradient, inner shadow]
│   └── QzdsActionButton.kt          [Secondary action]
├── avatar/
│   ├── QzdsAvatar.kt                [Profile avatar - animated progress border]
│   ├── QzdsAvatarLevel.kt           [Level badge]
│   └── MenuProfile.kt               [Profile display]
├── auth/
│   ├── QzdsAuth.kt                  [Sign-in trigger]
│   ├── QzdsAuthDialog.kt            [Sign-in dialog]
│   ├── QzdsSignOutConfirm.kt        [Sign-out UI]
│   ├── QzdsSignOutConfirmDialog.kt  [Sign-out dialog]
│   └── [UiState classes]            [State models]
├── game/
│   ├── answer/
│   │   ├── AnswerOption.kt          [Selectable answer button]
│   │   ├── AnswerOptionUiState.kt   [Answer state]
│   │   └── AnswerState.kt           [Enum: Idle/Selected/Correct/Wrong]
│   ├── countdown/
│   │   ├── GameCountDownTimer.kt    [Timer display - 16ms tick]
│   │   └── GameCountDownTimerUiState.kt
│   ├── lifeline/
│   │   ├── GameFeatureButton.kt     [50:50/Audience/AI button]
│   │   └── GameFeatureButtonUiState.kt
│   ├── money/
│   │   ├── GameMoneyAmount.kt       [Money ladder amount]
│   │   └── GameMoneyAmountUiState.kt
│   └── question/
│       ├── QuestionPanel.kt         [Question display]
│       └── QuestionPanelUiState.kt
├── dialog/
│   └── QzdsInfoDialog.kt            [Generic info dialog]
├── effect/
│   └── QzdsGlitchEffect.kt          [Error visual effect]
├── menu/
│   ├── MenuTopCompose.kt            [Top bar]
│   ├── MenuUserPanel.kt             [User profile panel]
│   ├── TotalGamePlayed.kt           [Stats display]
│   ├── TotalRewardAmount.kt         [Money display]
│   └── [UiState classes]
├── leaderboard/
│   ├── LeaderBoardProfile.kt        [Profile entry]
│   └── LeaderBoardTopBar.kt         [Filter bar]
├── radio/
│   ├── RadioSelectableItem.kt       [Radio button option]
│   └── TimeFilter.kt                [Time filter selector]
├── sync/
│   └── QzdsSyncIndicator.kt         [Sync status indicator]
├── text/
│   ├── QzDigit.kt                   [Single digit]
│   ├── QzDsAnimatedText.kt          [Animated text]
│   ├── QzDsAnimatedMoneyCounter.kt  [Animated money]
│   └── QzDsAnimatedTextCounter.kt
└── QzdsLinearProgress.kt            [Custom progress bar]
```

### ViewModels (4 total)
```
ui/viewmodel/
├── game/
│   ├── GameViewModel.kt             [Game orchestration]
│   ├── IGameViewModel.kt            [Interface]
│   ├── GameEvent.kt                 [Event model]
│   └── [other game-specific classes]
├── menu/
│   ├── MenuViewModel.kt             [Menu orchestration]
│   ├── IMenuViewModel.kt            [Interface]
│   ├── MenuUiEvent.kt               [Event model]
│   └── [other menu-specific classes]
└── SettingViewModel.kt              [Settings orchestration]
```

### Theme & Resources (6 files)
```
ui/theme/
├── Theme.kt                         [AppTheme wrapper - Material3 dark mode]
├── Colors.kt                        [168 colors - 8 palettes]
├── Dimens.kt                        [Spacing/icon sizes - standardized scale]
├── TextTypos.kt                     [Material Typography]
├── Typos.kt                         [Alternative typography]
└── [Resource definitions]
```

### Navigation (6 files)
```
ui/navigation/
├── AppNavHost.kt                    [Main NavHost - 5 screens]
├── SplashNavigation.kt              [Splash screen route]
├── MenuNavigation.kt                [Menu screen route]
├── GameNavigation.kt                [Game screen route]
├── SettingsNavigation.kt            [Settings screen route]
└── LeaderboardNavigation.kt         [Leaderboard screen route]
```

### DI & Entry Points
```
di/
└── AppModule.kt                     [6 Koin modules - 148 LOC]

Root:
├── LauncherActivity.kt              [App entry - SplashScreen API, NavHost]
├── App.kt                           [Koin initialization]
└── AppContent.kt                    [NavHost wrapper]
```

---

## 9. Performance Optimizations

| Technique | Implementation | Benefit |
|-----------|----------------|---------|
| **Separate Timer Flow** | `timerUiState` isolated from `gameScreenUiState` | 60fps timer updates without full screen recomposition |
| **distinctUntilChanged()** | Prevents duplicate emissions | Reduces unnecessary recompositions |
| **WhileSubscribed(5_000)** | Shares flow for 5s after unsubscribe | Reduces resource churn in configuration changes |
| **Memoization** | `remember {}` blocks in composables | Stable references, prevents recreation |
| **Key blocks** | `key(id) { Item() }` in lists | Proper identity preservation |
| **Haze off-screen** | Glass-morphism only on dialogs, not entire screen | GPU memory efficient |
| **SoundPool** | Low-latency audio with pooled resources | Smooth SFX during gameplay |

---

## 10. Testing & Quality

**Test Coverage** (40 test files, 736+ methods, 11,922 LOC):
- GameViewModelTest (450+ LOC) - ViewModel lifecycle, state changes
- GameScreenMapperTest - Domain→UI state mapping
- MenuViewModelTest (566 LOC) - Auth, navigation, loading states
- Game dialog tests - Dialog type mapping, overlay queue ordering

**Testing Patterns**:
- Mock ViewModels via Koin test modules
- StateFlow/SharedFlow collection in tests (Turbine library)
- UI state assertion (no Compose recomposition needed)

---

## 11. Unresolved Questions

1. **LeaderboardViewModel**: Implementation status? (File structure exists but ViewModel code not provided)
2. **Game dialogs (12+)**: Complete list of GameDialog implementations?
3. **Audio integration**: How SoundPool tied into button clicks/lifecycle? (References in ViewModel but full audio flow unclear)
4. **Compose Resources** (new in 2024): Is `@Composable` resource inlining used, or traditional strings.xml?

---

## Summary Table

| Area | Count | Key Pattern |
|------|-------|-------------|
| **Screens** | 5 | Route composable + ViewModel inside |
| **ViewModels** | 4 | StateFlow/SharedFlow with Koin DI |
| **Components** | 40+ | Qzds* prefix, UiState classes, no mocks |
| **Dialogs** | 12+ | GameDialog sealed interface, FIFO queue |
| **DI Modules** | 6 | Core, App, Domain, UseCase, ViewModel, Notification |
| **Color Palettes** | 8 | Purple (brand), Grey, Blue, Mint, Green, Red, Yellow + custom |
| **Dimension Scales** | 3 | Radius, Spacing, Icon sizes |
| **Navigation** | Typed routes | Route objects, navOptions for back stack |
| **State Management** | Dual flow | StateFlow (observable) + SharedFlow (events) |
| **Performance** | Optimized | Separate timer flow, distinctUntilChanged, Haze glass-morphism |

---

**Generated**: Scout agent 2026-01-22 13:13 UTC | **Tokens**: Optimized for context | **Next Steps**: Implement feature or refactor guidance


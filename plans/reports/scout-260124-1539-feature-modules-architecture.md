# Feature Modules Architecture Scout Report

**Date**: 2026-01-24  
**Scanned**: `feature/game/`, `feature/menu/`, `feature/leaderboard/`, `feature/settings/`  
**Total Files**: 83 Kotlin files  
**Total LOC**: ~6,857 lines  

---

## Executive Summary

This Android app implements a **4-feature modular architecture** using dynamic feature modules with Koin DI and Jetpack Compose. Each feature is independently organized with Route-based navigation, ViewModel state management, and feature-specific DI registration via `FeatureModuleInitializer`.

**Architecture Pattern**: **Route → ViewModel → StateFlow/SharedFlow → Composable**

---

## Feature Overview

| Feature | Status | Files | Pattern | Key Files |
|---------|--------|-------|---------|-----------|
| **Game** | Stable (Dynamic Module) | 49 | Complex state machine | GameRoute, GameViewModel, GameManagerImpl |
| **Menu** | Stable | 9 | Navigation hub, auth | MenuRoute, MenuViewModel |
| **Settings** | Stable | 9 | Preferences, toggles | SettingRoute, SettingViewModel |
| **Leaderboard** | Under Development | 5 | Static UI, sample data | LeaderBoardScreen, (no ViewModel yet) |

---

## 1. Game Feature (`feature/game/`)

**Status**: Fully implemented dynamic feature module with complex game logic.

### 1.1 Package Structure

```
feature/game/src/main/kotlin/com/creative/aiquiz/feature/game/
├── screen/               # Route & UI composition (5 files)
│   ├── GameRoute.kt      # Route pattern integrator
│   ├── GameScreenUiState.kt
│   ├── GameScreenCompose.kt
│   ├── GameScreenMapper.kt
│   └── GameUiEvent.kt
├── viewmodel/            # State management (4 files)
│   ├── GameViewModel.kt
│   ├── IGameViewModel.kt
│   └── GameEvent.kt
├── domain/               # Game logic (18 files)
│   ├── manage/           # Core game orchestration
│   │   ├── GameManager.kt (interface)
│   │   ├── GameManagerImpl.kt (~450 LOC)
│   │   ├── CurrentGameSession.kt
│   │   ├── GamePhase.kt (10 sealed states)
│   │   ├── OverlayController.kt
│   │   ├── OverlayQueueManager.kt
│   │   ├── AnswerProcessor.kt
│   │   └── [TimerData, SessionData, UIOverlay, etc.]
│   ├── lifeline/         # Lifeline helpers (3 files)
│   │   ├── LifelineHelper.kt (interface)
│   │   ├── DefaultLifelineHelper.kt
│   │   └── Lifeline.kt
│   ├── level/            # Difficulty config (1 file)
│   └── util/             # Utilities (3 files)
│       ├── GameTimer.kt
│       ├── GameConfig.kt
│       └── MoneyCalculator.kt
├── dialog/               # Dialog system (12 files)
│   ├── GameDialogHost.kt
│   ├── GameDialog.kt (sealed interface)
│   ├── GameDialogListener.kt
│   ├── content/          # Dialog contents (8 files)
│   │   ├── AIAssistantContent.kt
│   │   ├── AIExplanationContent.kt
│   │   ├── ConfirmExitGameContent.kt
│   │   ├── GameVictoryContent.kt
│   │   ├── WatchAdContent.kt
│   │   └── [others]
├── popup/                # Popup dialogs (9 files)
│   ├── ai_assistant/
│   ├── ai_explan/
│   ├── audience_help/
│   ├── confirm_exit_game/
│   ├── game_victory/
│   ├── money_ladder/
│   └── watchad/
├── navigation/           # Feature routing (1 file)
│   └── GameNavigation.kt
├── di/                   # Feature DI (1 file)
│   └── GameFeatureModule.kt
└── test/                 # Tests (2 files)
    ├── GameViewModelTest.kt
    └── GameDialogMapperTest.kt
```

### 1.2 Route Pattern Implementation

**GameRoute** demonstrates the canonical route pattern:

```kotlin
@Composable
fun GameRoute(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
) {
    // ViewModel created INSIDE route via koinViewModel()
    val gameViewModel: IGameViewModel = koinViewModel<GameViewModel>()
    val uiState by gameViewModel.gameScreenUiState.collectAsStateWithLifecycle()
    val timerUiState by gameViewModel.timerUiState.collectAsStateWithLifecycle()
    
    // Two-phase game init:
    // Phase 1: LaunchedEffect calls startNewGame()
    // Phase 2: GameManager starts timer
    LaunchedEffect(Unit) {
        gameViewModel.startNewGame()
        gameViewModel.gameEvents.collect { event ->
            when (event) {
                is GameEvent.NavigateToMenu -> onNavigateBack()
                // ...
            }
        }
    }
    
    Box(modifier) {
        GameScreenCompose(...)
        GameDialogHost(...)  // Dialog layer
        SnackbarHost(...)
    }
}
```

**Key Pattern Characteristics**:
- ViewModel created INSIDE route via `koinViewModel<T>()`
- Never passed as parameter
- Multiple StateFlow/SharedFlow subscriptions with `collectAsStateWithLifecycle()`
- Separate timer flow for 60fps updates without full recomposition

### 1.3 ViewModel → Screen Data Flow

**GameViewModel** state management:

```kotlin
class GameViewModel(
    private val gameManager: GameManager,
    private val textContentRepository: TextContentRepository,
    private val audioManager: AudioManager,
) : ViewModel(), IGameViewModel {
    
    // Main game UI state - combines multiple sources
    override val gameScreenUiState: StateFlow<GameScreenUiState> = combine(
        gameManager.currentSession,
        _isLoading
    ) { session, isLoading ->
        session.toGameScreenUiState(textContentRepository, isLoading)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameScreenUiState.empty
    )
    
    // Separate timer flow - 16ms ticks, independent recomposition
    override val timerUiState: StateFlow<GameCountDownTimerUiState?> = gameManager.timerData
        .map { timerData -> /* ... */ }
        .distinctUntilChanged()
        .stateIn(/* ... */)
    
    // Event stream for navigation
    override val gameEvents: SharedFlow<GameEvent> = _gameEvents.asSharedFlow()
    
    // Action methods - all delegate to GameManager
    override fun submitAnswer(answer: String) = viewModelScope.launch {
        audioManager.playSoundEffect(AudioType.SoundEffect.AnswerSelected)
        gameManager.submitAnswer(answer)
    }
}
```

**State Flow Pattern**:
- `gameScreenUiState` combines `GameManager.currentSession + loading`
- Separate `timerUiState` flow for timer updates (60fps efficiency)
- `gameEvents` SharedFlow for one-time navigation events
- All state ultimately derives from `GameManager`

### 1.4 Game Manager - Orchestration Core

**GameManagerImpl** state machine (450 LOC):

```kotlin
class GameManagerImpl(
    private val questionRepository: QuestionRepository,
    private val lifelineHelper: LifelineHelper,
    private val answerProcessor: AnswerProcessor,
    private val overlayController: OverlayController,
    private val dispatchers: QzDispatchers,
    private val gameTimer: GameTimer,
    private val userProfileManager: UserProfileManager
) : GameManager {
    
    // Internal state flows
    private val _gamePhase = MutableStateFlow<GamePhase>(GamePhase.NotStarted)
    private val _sessionData = MutableStateFlow(SessionData.empty())
    private val _timerData = MutableStateFlow(TimerData.empty())
    
    // Composite session - combines all state
    override val currentSession: Flow<CurrentGameSession> = combine(
        _gamePhase, overlayController.currentOverlay, _sessionData
    ) { phase, overlay, session -> /* ... */ }
    
    // Two-phase initialization
    override suspend fun startGame() {
        resetGameInternal()
        loadNewGame(GameConfig.Default)  // Phase 1: Load
        startGameInternal()                // Phase 2: Start timer
    }
    
    // Answer processing with state transitions
    override suspend fun submitAnswer(answer: String = "") {
        /* Complex logic: process answer, update session, manage overlays */
    }
}
```

**Game State Machine** (10 sealed states in `GamePhase.kt`):
- `NotStarted` → `Loading` → `Playing` → `AnswerProcessing` → `AnswerRevealed` → `Victory`/`Ended`
- Lifeline states + Overlay states (MoneyLadder, AIAssistant, etc.)

### 1.5 Dialog System

**Sealed Interface Pattern** (`GameDialog.kt`):

```kotlin
sealed interface GameDialog {
    data object Hidden : GameDialog
    data class ConfirmWalkAway(...) : GameDialog
    data class ConfirmExitGame(...) : GameDialog
    data class GameEnded(...) : GameDialog
    data class GameVictory(...) : GameDialog
    data class MoneyLadder(...) : GameDialog
    data class AIAssistant(...) : GameDialog
    // ... 9 dialog types
}
```

**Dialog Host** manages rendering:
```kotlin
GameDialogHost(
    dialog = uiState.dialog,
    hazeState = hazeState,
    listener = gameViewModel  // Implements GameDialogListener
)
```

### 1.6 Feature DI Registration

**GameFeatureModule.kt** - Koin setup:

```kotlin
internal val gameFeatureModule = module {
    factory { GameTimer(get()) }
    single<LifelineHelper> { DefaultLifelineHelper(get()) }
    factory { AnswerProcessor() }
    factory { OverlayQueueManager() }
    factory { OverlayController(get()) }
    factory<GameManager> {
        GameManagerImpl(
            questionRepository = get(),
            lifelineHelper = get(),
            answerProcessor = get(),
            overlayController = get(),
            dispatchers = get(),
            gameTimer = get(),
            userProfileManager = get()
        )
    }
    viewModel {
        GameViewModel(
            gameManager = get(),
            textContentRepository = get(),
            audioManager = get()
        )
    }
}

class GameFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(gameFeatureModule)
}
```

### 1.7 Navigation Integration

**GameNavigationProvider** (implements `FeatureNavigationProvider`):

```kotlin
class GameNavigationProvider : FeatureNavigationProvider {
    override val featureNavigationRegistrar: FeatureNavigationRegistrar = 
        object : FeatureNavigationRegistrar {
            override fun NavGraphBuilder.registerComposable(
                callbacks: FeatureNavigationCallbacks
            ) {
                composable<GameRouteData> {
                    GameRoute(
                        modifier = Modifier.fillMaxSize(),
                        onNavigateBack = callbacks::navigateBack,
                    )
                }
            }
        }
}
```

**Navigation Type Safety**: Uses `@Serializable` `GameRouteData` class for type-safe routing.

---

## 2. Menu Feature (`feature/menu/`)

**Status**: Stable navigation hub with authentication integration.

### 2.1 Package Structure

```
feature/menu/src/main/kotlin/com/creative/aiquiz/feature/menu/
├── screen/
│   ├── MenuRoute.kt           # Route integrator
│   ├── MenuScreen.kt          # Composable UI
│   ├── MenuUiState.kt         # Data class
│   └── MenuDialogState.kt     # Sealed class (Auth, SignOutConfirm, None)
├── viewmodel/
│   ├── MenuViewModel.kt       # ViewModel (135 LOC)
│   ├── IMenuViewModel.kt      # Interface
│   ├── MenuUiEvent.kt         # Sealed class (NavigateToGame, etc.)
├── navigation/
│   └── MenuNavigation.kt       # FeatureNavigationProvider
├── di/
│   └── MenuFeatureModule.kt    # Koin setup
└── test/
    └── MenuViewModelTest.kt
```

### 2.2 Route Pattern

**MenuRoute.kt** - Hub navigation with dialog management:

```kotlin
@Composable
fun MenuRoute(
    onNavigateToGame: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: IMenuViewModel = koinViewModel<MenuViewModel>()
    val menuUiState by viewModel.menuUiState.collectAsStateWithLifecycle()
    
    // Build dialog UI state from menuUiState.dialogState
    val authDialogUiState = if (menuUiState.dialogState is MenuDialogState.Auth) {
        QzdsAuthUiState(
            title = stringResource(R.string.sync_your_progress),
            isAuthenticating = menuUiState.isLoading,
            // ...
        )
    } else null
    
    Box(modifier.hazeSource(hazeState)) {
        MenuScreenContent(...)
    }
    
    QzdsAuthDialog(uiState = authDialogUiState, ...)
    QzdsSignOutConfirmDialog(uiState = signOutDialogUiState, ...)
    
    // Handle navigation events
    LaunchedEffect(Unit) {
        viewModel.menuUiEvents.collect { event ->
            when (event) {
                MenuUiEvent.NavigateToGame -> onNavigateToGame()
                MenuUiEvent.NavigateToSettings -> onNavigateToSettings()
                MenuUiEvent.NavigateToLeaderboard -> onNavigateToLeaderboard()
            }
        }
    }
}
```

### 2.3 ViewModel State Management

**MenuViewModel** (135 LOC) - Multi-source state combination:

```kotlin
class MenuViewModel(
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val signOutUseCase: SignOutUseCase,
    observeUserProfileUseCase: ObserveUserProfileUseCase,
    observeAuthStateUseCase: ObserveAuthStateUseCase,
    private val syncUserProfileUseCase: SyncUserProfileUseCase,
    private val audioManager: AudioManager
) : ViewModel(), IMenuViewModel {
    
    // Auto-sync on auth state change
    init {
        viewModelScope.launch {
            observeAuthStateUseCase(Unit).collect {
                if (it is AuthState.Authenticated) {
                    syncUserProfileUseCase(Unit)
                }
            }
        }
    }
    
    // Combine 4 sources into single UI state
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
    
    override val menuUiEvents: SharedFlow<MenuUiEvent> = _menuUiEvents.asSharedFlow()
    
    override fun startNewGame() = withButtonClick {
        _menuUiEvents.emit(MenuUiEvent.NavigateToGame)
    }
    
    override fun signIn(context: Context) = viewModelScope.launch {
        _isLoading.value = true
        signInWithGoogleUseCase(context).fold(
            { dismissDialog(); _menuUiEvents.emit(MenuUiEvent.Message("Signed in successfully")) },
            { e -> _menuUiEvents.emit(MenuUiEvent.Message("Sign in failed: ${e.message}")) }
        )
        _isLoading.value = false
    }
}
```

**State Sources**:
- `ObserveUserProfileUseCase` - User profile from data layer
- `ObserveAuthStateUseCase` - Auth state (Guest/Authenticated)
- `_isLoading` - Local loading state
- `_dialogState` - Dialog visibility (Auth/SignOutConfirm/None)

### 2.4 Event Model

**MenuUiEvent** (sealed class):
```kotlin
sealed class MenuUiEvent {
    data object NavigateToGame : MenuUiEvent()
    data object NavigateToSettings : MenuUiEvent()
    data object NavigateToLeaderboard : MenuUiEvent()
    data class Message(val message: String) : MenuUiEvent()
}
```

### 2.5 Feature DI

**MenuFeatureModule.kt**:
```kotlin
internal val menuFeatureModule = module {
    viewModel {
        MenuViewModel(
            signInWithGoogleUseCase = get(),
            signOutUseCase = get(),
            observeUserProfileUseCase = get(),
            observeAuthStateUseCase = get(),
            syncUserProfileUseCase = get(),
            audioManager = get()
        )
    }
}

class MenuFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(menuFeatureModule)
}
```

---

## 3. Settings Feature (`feature/settings/`)

**Status**: Stable settings management with permission handling.

### 3.1 Package Structure

```
feature/settings/src/main/kotlin/com/creative/aiquiz/feature/settings/
├── screen/
│   ├── SettingRoute.kt          # Route with permission launcher
│   ├── SettingScreen.kt         # UI composition
│   ├── SettingScreenUiState.kt  # Data class with immutable list
│   ├── SettingItem.kt           # Sealed class (SettingItemSwitch)
│   └── SettingItemSwitch.kt     # Switch component
├── viewmodel/
│   └── SettingViewModel.kt      # ViewModel (120 LOC)
├── navigation/
│   └── SettingsNavigation.kt     # FeatureNavigationProvider
├── di/
│   └── SettingsFeatureModule.kt  # Koin setup
├── SettingType.kt               # Enum (SOUND, MUSIC, NOTIFICATIONS)
└── test/
    └── [potentially under development]
```

### 3.2 Route Pattern with Permissions

**SettingRoute.kt** - Advanced pattern with permission launcher:

```kotlin
@Composable
fun SettingRoute(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: SettingViewModel = koinViewModel()
    val uiState by viewModel.settingUiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Permission launcher - Android 13+ only
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onNotificationPermissionResult(granted)
    }
    
    // Request permission from ViewModel
    LaunchedEffect(Unit) {
        viewModel.requestPermissionEvent.collectLatest {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onNotificationPermissionResult(true)
            }
        }
    }
    
    SettingScreen(
        modifier = modifier,
        uiState = uiState,
        onSettingToggle = { item -> viewModel.toggleSetting(item) },
        onSaveSettings = { viewModel.saveSettings() }
    )
    
    // Handle navigation events
    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collectLatest { event ->
            when (event) {
                SettingNavigationEvent.NavigateBack -> onNavigateBack()
            }
        }
    }
}
```

### 3.3 ViewModel with Multi-Source Composition

**SettingViewModel** (120 LOC):

```kotlin
class SettingViewModel(
    private val audioManager: AudioManager,
    private val localDataManager: LocalDataManager,
    private val notificationScheduler: NotificationScheduler,
    private val notificationPermissionChecker: NotificationPermissionChecker
) : ViewModel() {
    
    // Compose settings items from DataStore
    val settingUiState: StateFlow<SettingScreenUiState> = 
        localDataManager.userSetting.map { setting ->
            listOf(
                SettingItem.SettingItemSwitchUiState(
                    R.drawable.ic_speaker, "Sound", 
                    setting.soundEnabled, SettingType.SOUND
                ),
                SettingItem.SettingItemSwitchUiState(
                    R.drawable.ic_music, "Music", 
                    setting.musicEnabled, SettingType.MUSIC
                ),
                SettingItem.SettingItemSwitchUiState(
                    R.drawable.ic_bell_notification, "Notifications",
                    setting.notificationEnabled && notificationPermissionChecker.hasPermission(),
                    SettingType.NOTIFICATIONS
                ),
            )
        }.map { items ->
            SettingScreenUiState(listSettingItems = items.toImmutableList())
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            SettingScreenUiState(listSettingItems = persistentListOf())
        )
    
    private val _navigationEvents = MutableSharedFlow<SettingNavigationEvent>()
    val navigationEvents: SharedFlow<SettingNavigationEvent> = _navigationEvents.asSharedFlow()
    
    private val _requestPermissionEvent = MutableSharedFlow<Unit>()
    val requestPermissionEvent: SharedFlow<Unit> = _requestPermissionEvent.asSharedFlow()
    
    fun toggleSetting(item: SettingItem.SettingItemSwitchUiState) {
        viewModelScope.launch {
            val newValue = !item.isEnabled
            when (item.settingType) {
                SettingType.SOUND -> audioManager.setSoundEnabled(newValue)
                SettingType.MUSIC -> audioManager.setMusicEnabled(newValue)
                SettingType.NOTIFICATIONS -> {
                    if (newValue) {
                        if (notificationPermissionChecker.hasPermission()) {
                            notificationScheduler.scheduleDaily()
                            persistNotificationSetting(true)
                        } else {
                            _requestPermissionEvent.emit(Unit)
                        }
                    } else {
                        notificationScheduler.cancel()
                        persistNotificationSetting(false)
                    }
                }
            }
        }
    }
}
```

### 3.4 Feature DI

**SettingsFeatureModule.kt**:
```kotlin
internal val settingsFeatureModule = module {
    viewModelOf(::SettingViewModel)
}

class SettingsFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(settingsFeatureModule)
}
```

---

## 4. Leaderboard Feature (`feature/leaderboard/`)

**Status**: Under development, UI-only (no ViewModel yet).

### 4.1 Package Structure

```
feature/leaderboard/src/main/kotlin/com/creative/aiquiz/feature/leaderboard/
├── screen/
│   ├── LeaderBoardScreen.kt      # Main composable
│   ├── LeaderBoardList.kt        # List composition
│   └── LeaderBoardListUiState.kt # Data class + sample data
├── navigation/
│   └── LeaderboardNavigation.kt   # FeatureNavigationProvider
├── di/
│   └── LeaderboardFeatureModule.kt # Empty (no DI yet)
└── [No test files yet]
```

### 4.2 Current Implementation

**LeaderBoardScreen.kt** - Static UI with placeholder dialog:

```kotlin
@Composable
fun LeaderBoardScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
) {
    val hazeState = rememberHazeState()
    var showUnderDevDialog by remember { mutableStateOf(true) }
    
    Box(modifier.hazeSource(hazeState)) {
        UniversalBackground(Modifier.fillMaxWidth())
        // Header, title, background image
        LeaderBoardList(
            Modifier.padding(/* ... */),
            sampleLeaderBoardListUiState  // Sample data
        )
    }
    
    // "Coming Soon" dialog
    QzdsInfoDialog(
        content = if (showUnderDevDialog) {
            QzdsInfoDialogContent(
                title = "Coming Soon",
                message = "The Leaderboard feature is currently under development.",
                buttonText = "Got it"
            )
        } else null,
        hazeState = hazeState,
        onDismiss = onNavigateBack
    )
}
```

### 4.3 Data Model

**LeaderBoardListUiState.kt** - Sample data structure:

```kotlin
data class LeaderBoardListUiState(
    val myProfile: UserProfileUiState,
    val topProfiles: List<UserProfileUiState>,
)

// Sample data
val sampleLeaderBoardListUiState = LeaderBoardListUiState(
    myProfile = UserProfileUiState("You", "Lv.6", tier = "MY_PROFILE", totalMoney = "$750"),
    topProfiles = listOf(
        UserProfileUiState("Alice", "Lv.10", tier = "GOLD", totalMoney = "$1500"),
        // ... 20+ sample entries
    )
)
```

### 4.4 Feature DI

**LeaderboardFeatureModule.kt** - Empty, awaiting implementation:

```kotlin
internal val leaderboardFeatureModule = module {
    // Add leaderboard ViewModels and dependencies here
}

class LeaderboardFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(leaderboardFeatureModule)
}
```

---

## 5. Unified Navigation Integration

All features integrate through **FeatureNavigationProvider** pattern:

```
FeatureNavigationProvider
├── GameNavigationProvider
├── MenuNavigationProvider
├── SettingsNavigationProvider
└── LeaderboardNavigationProvider

Each implements:
- featureNavigationRegistrar: FeatureNavigationRegistrar
- registerComposable(callbacks: FeatureNavigationCallbacks)
- Uses composable<RouteData> { Route(...) }
```

**Navigation Callback Flow**:
```
Route(onNavigateBack = callbacks::navigateBack)
  ↓
callbacks::navigateToGame / navigateToLeaderboard / etc.
  ↓
App NavHost handles back stack
```

---

## 6. State Management Patterns

### 6.1 Pattern: StateFlow + Mapping + Composition

**GameViewModel Example**:
```kotlin
override val gameScreenUiState: StateFlow<GameScreenUiState> = combine(
    gameManager.currentSession,  // Flow<CurrentGameSession>
    _isLoading                   // StateFlow<Boolean>
) { session, isLoading ->
    session.toGameScreenUiState(textContentRepository, isLoading)
}.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = GameScreenUiState.empty
)
```

**Key Points**:
- `combine()` merges multiple sources
- Mapping transforms combined state to UI state
- `toGameScreenUiState()` mapper extracts only needed data
- `SharingStarted.WhileSubscribed(5_000)` - Share if any collector, cleanup after 5s idle
- `initialValue = GameScreenUiState.empty` - Safe default

### 6.2 Pattern: Separate Event Flows

```kotlin
// One-time navigation events
override val gameEvents: SharedFlow<GameEvent> = _gameEvents.asSharedFlow()

// In Route:
LaunchedEffect(Unit) {
    gameViewModel.gameEvents.collect { event ->
        when (event) {
            GameEvent.NavigateToMenu -> onNavigateBack()
        }
    }
}
```

### 6.3 Pattern: Permission Event Handling (Settings)

```kotlin
// ViewModel signals permission need
val requestPermissionEvent: SharedFlow<Unit> = _requestPermissionEvent.asSharedFlow()

// Route handles OS interaction
LaunchedEffect(Unit) {
    viewModel.requestPermissionEvent.collectLatest {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

// ViewModel receives result callback
fun onNotificationPermissionResult(granted: Boolean) { /* ... */ }
```

---

## 7. DI Module Registration Pattern

Each feature implements `FeatureModuleInitializer`:

```kotlin
class GameFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(gameFeatureModule)
}
```

**Core app dynamically loads all feature modules** (via ServiceLoader or manual registration):
```
Core AppModule
├── Loads GameFeatureInitializer → gameFeatureModule
├── Loads MenuFeatureInitializer → menuFeatureModule
├── Loads SettingsFeatureInitializer → settingsFeatureModule
└── Loads LeaderboardFeatureInitializer → leaderboardFeatureModule
```

---

## 8. Key Architectural Insights

### 8.1 Route Pattern (Non-Standard but Effective)

Unlike typical Android nav patterns:
- Routes create ViewModels INSIDE composable via `koinViewModel()`
- Never pass ViewModels as parameters
- Routes are integration points between NavHost and Screen
- Handles both state management (ViewModel) and navigation callbacks

**Advantages**:
- Clear separation: Route = integration, Screen = pure UI
- Lifecycle-aware ViewModel creation
- Testable screen composables (no ViewModel dependency)

### 8.2 Two-Phase Game Initialization

```
MenuViewModel.startNewGame()
  → Emit NavigateToGame event
  → MenuRoute passes callback

GameRoute LaunchedEffect
  → gameViewModel.startNewGame() (Phase 1: Load questions)
  → GameManagerImpl starts timer (Phase 2: Start game)
```

**Why**: Ensures proper Compose lifecycle and ViewModel scope.

### 8.3 Non-Nullable Session Model

Uses `CurrentGameSession.empty()` instead of nullable:
```kotlin
// Instead of: Flow<CurrentGameSession?>
override val currentSession: Flow<CurrentGameSession> = combine(...)
// Check before use: session.isInitialized()
```

### 8.4 Efficient Timer Updates

Separate `timerUiState` flow prevents full UI recomposition on 16ms timer ticks:
```kotlin
// Mapped independently from main UI state
override val timerUiState: StateFlow<GameCountDownTimerUiState?> = 
    gameManager.timerData
        .map { timerData -> /* ... */ }
        .distinctUntilChanged()  // Only emit if value changes
        .stateIn(/* ... */)
```

### 8.5 Direct Lifeline Modification

50:50 lifeline modifies `question.options` directly (no separate filtered state):
```kotlin
// In DefaultLifelineHelper
fun applyFiftyFifty(question: Question) {
    // Directly removes 2 wrong options from question.options
    // No FilteredQuestion wrapper or separate state
}
```

---

## 9. File Summary by Feature

### Game Feature (49 files, ~3200 LOC)
- **Screens**: 5 files (Route, UI, State, Mapper, Events)
- **ViewModels**: 4 files (ViewModel, Interface, Events)
- **Domain**: 18 files (GameManager impl, state models, lifelines, timers)
- **Dialogs**: 12 files (Host, sealed interface, 9 content files)
- **Popups**: 9 files (AI assistant, audience poll, money ladder, etc.)
- **Navigation**: 1 file
- **DI**: 1 file
- **Tests**: 2 files

### Menu Feature (9 files, ~480 LOC)
- **Screens**: 4 files (Route, Screen, UiState, DialogState)
- **ViewModels**: 3 files (ViewModel, Interface, Events)
- **Navigation**: 1 file
- **DI**: 1 file
- **Tests**: 1 file

### Settings Feature (9 files, ~520 LOC)
- **Screens**: 5 files (Route, Screen, UiState, Item, ItemSwitch)
- **ViewModels**: 1 file
- **Navigation**: 1 file
- **DI**: 1 file
- **Other**: 1 file (SettingType enum)

### Leaderboard Feature (5 files, ~180 LOC)
- **Screens**: 3 files (Screen, List, UiState)
- **Navigation**: 1 file
- **DI**: 1 file (Empty)

---

## 10. Unresolved Questions / Future Work

1. **Leaderboard Feature**: Needs ViewModel implementation for real data fetching from backend
2. **Navigation Initialization**: How are feature initializers discovered/registered in core app? (ServiceLoader? Manual?)
3. **Deep Linking**: Are route data classes annotated with `@Serializable` for deep link support?
4. **Testing**: Game and Menu have tests, Settings/Leaderboard lack unit tests
5. **Feature Modularity**: Is Game feature truly a dynamic feature module (loaded on-demand) or just organized as one?
6. **Dialog State Persistence**: Does dialog state survive configuration changes? (ViewModel scope suggests yes)

---

## 11. Recommendations

1. **Leaderboard ViewModel**: Implement LeaderboardViewModel with live leaderboard data flow from repository
2. **Permission Handling**: Generalize settings' permission pattern into reusable composable
3. **Error Handling**: Add error state to all StateFlow models (not just loading)
4. **Navigation Testing**: Add navigation tests for feature navigation providers
5. **Documentation**: Add KDoc to Route composables explaining pattern
6. **Code Organization**: Game feature dialogs could be split into separate `dialog-feature` submodule

---

**End of Report**

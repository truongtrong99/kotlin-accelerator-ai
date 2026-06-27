# Code Standards & Conventions

## File Naming

**Kotlin Files:**
- PascalCase for classes, interfaces, objects, sealed classes: `MyViewModel.kt`, `AuthService.kt`, `GameState.kt`
- PascalCase for composables: `MenuScreen.kt`, `QzdsButton.kt`
- Suffix conventions:
  - ViewModels: `{Domain}ViewModel.kt`
  - Screens: `{Name}Screen.kt`
  - Routes: `{Name}Route.kt`
  - Dialogs: `{Name}Dialog.kt`
  - UseCases: `{Action}UseCase.kt`
  - Services: `{Domain}Service.kt`
  - Repositories: `{Entity}Repository.kt`
  - Handlers: `{Concern}Handler.kt` or `{Concern}SideEffectHandler.kt`

**Resource Files:**
- Drawables: `ic_*.xml` (icons), `bg_*.xml` (backgrounds), `shape_*.xml` (shapes)
- Values: XML only, no dash naming — `colors.xml`, `dimens.xml`, `themes.xml`

**Test Files:**
- Mirror source structure: `src/test/kotlin/.../{SourceClass}Test.kt`
- Suffix: `Test` only, not `*Tests`

---

## DRE-KT State Management Pattern (Game Feature Primary)

**Pure Reducer (GameStateMachine.kt):**
- Extends `Reducer<State, Action, Effect>` interface
- Deterministic: given same state + action → same output always
- No I/O, no randomness, no time dependencies
- Pure functions: all data immutable
- Input: `(State, Action) → ReduceResult<State, Effect, AsyncOp>`
- Output: immutable result with new state, side effects, async operations

**Example Signature:**
```kotlin
class GameStateMachine : Reducer<GameState, GameAction, GameSideEffect> {
    override fun reduce(state: GameState, action: GameAction): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        return when (action) {
            is GameAction.StartGame -> // ... returns ReduceResult(newState, effects, asyncOps)
            is GameAction.SelectAnswer -> // ...
            // 17 more handlers
        }
    }
}
```

**ViewModel (GameViewModel.kt):**
- Extends `DreStoreViewModel<State, Action, Effect, AsyncOp>`
- 200-300 LOC, thin dispatcher
- Dispatches actions: `viewModel.dispatch(GameAction.SelectAnswer(...))`
- Observes state: `viewModel.state.collectAsState()`
- Never contains game logic (lives in reducer)

**Side Effect Handlers (6 per feature):**
- Each implements `SideEffectHandler<Effect>`
- Single concern (timer, audio, analytics, navigation, overlay, stats)
- Filters irrelevant effects via `fun filter(effect: SideEffect): Boolean`
- Processes: timer starts countdown, audio plays sound, analytics logs event
- No UI updates; effects passed to UI layer separately

**Async Operations (GameAsyncOpExecutor.kt):**
- Separate from side effects
- Executes LoadGame, ProcessAnswer, RequestLifelines
- Parallel execution allowed (all async ops run concurrently)
- Result callbacks dispatched as actions (new action → reducer → effects)

**State Design (Immutable Unions):**
- GamePhase sealed interface: NotStarted, Playing, Answered, GameOver, Victory
- GameUiOverlay sealed interface: None, MoneyLadder, Confirmation, Explanation, etc.
- Combined in GameState: `data class GameState(val phase: GamePhase, val overlay: GameUiOverlay, ...)`
- All changes flow through dispatcher → reducer → new state

---

## DRE-KT Benefits

| Concern | Benefit |
|---------|---------|
| **Testability** | Reducer is pure function; test with given state + action, assert output |
| **Determinism** | Same input always produces same output; easier to debug, replay |
| **Parallelism** | 6 effect handlers run in parallel; side effects don't block each other |
| **Separation** | Game logic (reducer) isolated from I/O (services, handlers); swap implementations |
| **Composition** | Chain actions: StartGame → LoadQuestions → PhaseChange → TimerStart |
| **Time Travel** | Store all (state, action) pairs; replay sequence for debugging |

---

## Compose Conventions

### Stability Annotations

**Apply @Stable/@Immutable:**
```kotlin
@Immutable
data class GameScreenUiState(
    val phase: GamePhase,
    val overlay: GameUiOverlay,
    val currentQuestion: QuizData
)

@Stable
data class UserProfile(
    val id: String,
    val name: String,
    val avatar: String
)
```

**Sealed interfaces with data class/object subtypes are inherently stable:**
```kotlin
sealed interface GamePhase {
    data object NotStarted : GamePhase
    data class Playing(val questionIndex: Int, val timeLeft: Int) : GamePhase
    // No annotation needed — sealed interface + data types = compiler infers stability
}
```

### Callback Memoization in Routes

**In Route composables, wrap method references in `remember`:**
```kotlin
@Composable
fun GameRoute(navController: NavController) {
    val viewModel = koinViewModel<GameViewModel>()
    
    val onSelectAnswer = remember { viewModel::selectAnswer }  // stable reference
    val onRequestLifeline = remember { viewModel::requestLifeline }
    val onWalkAway = remember { { viewModel.walkAway() } }  // stable lambda
    
    GameScreen(
        state = viewModel.state.collectAsState().value,
        onSelectAnswer = onSelectAnswer,
        onRequestLifeline = onRequestLifeline,
        onWalkAway = onWalkAway
    )
}
```

**DO NOT memoize already-stable references:**
```kotlin
// WRONG — viewModel is already stable singleton, no need to remember
val onAction = remember { viewModel::doAction }  // unnecessary

// RIGHT — direct reference
GameScreen(onAction = viewModel::doAction)
```

### Naming Conventions

| Type | Suffix | Example |
|------|--------|---------|
| Root screen content | *Screen.kt | GameScreen.kt, MenuScreen.kt |
| Route integration | *Route.kt | GameRoute.kt, MenuRoute.kt |
| Dialog | *Dialog.kt | QzdsUpdatePasswordDialog.kt, QzdsEmailAuthDialog.kt |
| Component | Qzds* prefix | QzdsButton.kt, QzdsAvatar.kt |

### Animation is Mandatory

**Rules:**
- All state transitions must animate (never snap)
- Micro-interactions: 150ms minimum (button press, toggle)
- Screen transitions: 300ms minimum (slide + fade)
- Element visibility: AnimatedVisibility + AnimatedContent
- Property changes: animateFloatAsState, animateDpAsState, animateColorAsState

**Examples:**
```kotlin
// State-driven visibility
AnimatedVisibility(
    visible = showMoneyLadder,
    enter = slideInHorizontally() + fadeIn(),
    exit = slideOutHorizontally() + fadeOut()
) {
    MoneyLadderContent()
}

// Property animation
val offsetX by animateDpAsState(
    targetValue = if (answered) 0.dp else 100.dp,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
)

// Navigation transitions
navController.navigate("game") {
    launchSingleTop = true
}
```

**Motion Presets (QzdsMotionTokens):**
- `spring(dampingRatio = Spring.DampingRatioMediumBouncy)` — Interactive, playful
- `tween<Int>(durationMillis = 300, easing = EaseInOutQuad)` — Precise timing
- `QzdsMotionPresets.fastEnter` — Compose-in animation
- `QzdsMotionPresets.slowExit` — Compose-out animation

---

## Error Handling

**Pattern: Result<T> Wrapper**
```kotlin
// Use case returns Result<T>
fun interface GetAchievementsUseCase : UseCase<Unit, Result<List<Achievement>>> {
    override suspend fun invoke(input: Unit): Result<List<Achievement>>
}

// In ViewModel, collect in try-catch or Result.onSuccess/onFailure
viewModel.scope.launch {
    val result = getAchievementsUseCase()
    result.onSuccess { achievements -> updateState(achievements) }
        .onFailure { exception -> showError(exception) }
}

// AuthErrorMapper normalizes auth errors
val userFacingMessage = AuthErrorMapper.mapToMessage(exception)
```

**Service Error Handling:**
- Services throw checked exceptions (AuthException, NetworkException, etc.)
- Use cases wrap in Result.success or Result.failure
- ViewModels display user-friendly messages via state

**Never Use Try-Catch for Flow Collection:**
```kotlin
// WRONG
try {
    userService.sessionFlow.collect { ... }
} catch (e: Exception) { }

// RIGHT — catches within scope
userService.sessionFlow
    .catch { exception -> handleError(exception) }
    .collect { session -> updateState(session) }
```

---

## Testing Patterns

### ViewModel Test Template

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val mockRepository: GameRepository = mockk()
    private val realUseCase = LoadGameUseCase(mockRepository)
    
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun testStartGame() = runTest {
        coEvery { mockRepository.getQuestion(any()) } returns QuizData(...)
        
        viewModel.state.test {
            val initial = awaitItem()
            viewModel.dispatch(GameAction.StartGame)
            advanceUntilIdle()
            val updated = awaitItem()
            assert(updated.phase is GamePhase.Playing)
        }
    }
}
```

### MockK + Result<T> Pitfall

**Problem:** MockK breaks with `Result` inline class. Cannot mock `UseCase<Input, Result<T>>`.

**Solution:** Instantiate real UseCase + mock its dependency:
```kotlin
private val mockAuthService: AuthService = mockk()
private val realSignInUseCase = SignInWithEmailUseCase(mockAuthService)

// Now stub the service
coEvery { mockAuthService.signIn(any(), any()) } returns Result.success(Unit)

// Test the use case
val result = realSignInUseCase(SignInInput("user@example.com", "password"))
assert(result.isSuccess)
```

### Turbine + WhileSubscribed Requirement

**Rule:** Must `.test {}` (subscribe) BEFORE triggering ViewModel actions.

```kotlin
// RIGHT
viewModel.uiState.test {
    val initial = awaitItem()  // Subscribe first
    viewModel.doAction()  // Then trigger
    advanceUntilIdle()
    val updated = awaitItem()  // Receive update
}

// WRONG — subscribes after action, misses updates
viewModel.doAction()
viewModel.uiState.test {
    val item = awaitItem()  // Gets stale initial only
}
```

### QzDispatchers in Tests

Use `TestDispatchers(testScheduler)` from `:core` test sources:
```kotlin
private val testScheduler = TestCoroutineScheduler()
private val testDispatchers = TestDispatchers(testScheduler)
private val viewModel = GameViewModel(
    useCase = mockk(),
    dispatchers = testDispatchers
)
```

---

## Dependency Injection (Koin)

**Module Registration Pattern:**
```kotlin
val gameModule = module {
    viewModel { GameViewModel(get(), get()) }
    single { GameStateMachine() }
    single { GameAsyncOpExecutor(get(), get()) }
    factory { TimerSideEffectHandler(get()) }
    // 5 more handlers...
}
```

**Inject via koinViewModel() in Routes:**
```kotlin
@Composable
fun GameRoute(navController: NavController) {
    val viewModel = koinViewModel<GameViewModel>()
    GameScreen(viewModel.state, viewModel::dispatch)
}
```

**Never pass ViewModel as parameter.**

**Feature Module Initialization:**
```kotlin
interface FeatureModuleInitializer {
    fun provideModule(): Module
}

class GameFeatureInitializer : FeatureModuleInitializer {
    override fun provideModule(): Module = gameModule
}
```

**ScopeQualifier (for CoroutineScope):**
- `SINGLETON` — app-wide scope, survives process death
- `FACTORY` — caller-owned scope, tied to lifecycle

```kotlin
single(ScopeQualifier.SINGLETON) { CoroutineScope(Dispatchers.Main + Job()) }
factory(ScopeQualifier.FACTORY) { CoroutineScope(Dispatchers.Main + Job()) }
```

---

## Security Practices

**No Hardcoded Secrets:**
- All API keys in `local.properties` (gitignored)
- NDK C++ XOR-obfuscation via `libkta-secrets.so`
- Access via JNI bridge: `NativeSecretBridge.getSupabaseUrl()`, etc.
- Build flag: `PREMIUM_GATE_ENABLED` for RevenueCat gating

**Firebase Rules (Analysis Only):**
```json
{
  "rules": {
    "analytics": {
      ".read": false,
      ".write": false
    }
  }
}
```

**Supabase RLS (Row-Level Security):**
- User profiles isolated by uid
- Leaderboard public read-only
- Game history: user can read own only

**No PII in Logging:**
- Hashed user IDs in analytics (no email/name)
- Debug logging disabled in release builds

---

## Code Quality

**Linting:**
- Detekt (warning-only, never fails build)
- Compose-specific rules via detekt-compose-rules
- Focus: readability, no strict style enforcement

**Coverage:**
- Target: 65% minimum on `:app` module (JacocoVerification)
- Pragmatic: not all code needs unit tests (UI glue layers)
- Priority: reducers, use cases, managers (business logic)

**Commit Standards:**
- Conventional commits: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`
- No AI references in messages
- One feature per commit when possible

---

## Common Pitfalls

| Pitfall | Solution |
|---------|----------|
| Snapping state changes | Always use AnimatedVisibility/Content or animateXAsState |
| ViewModels passed as parameters | Create via koinViewModel() in Route composables only |
| Hardcoded Dispatchers.IO | Inject QzDispatchers, never use directly |
| MockK + Result<T> | Real UseCase + mocked service |
| Turbine subscribe after action | Always .test {} BEFORE triggering |
| Forgetting remember on callbacks | Wrap method refs in remember in Routes |
| Mocking UseCase instead of service | Service is the abstraction; mock at boundary |
| Not gating premium features | Check PremiumGateConfig before showing |
| Supabase sync on every load | Implement throttling/caching in repositories |

---

## Documentation Drift Alert

**CLAUDE.md declares:**
- Compose BOM: `2025.12.01`
- Supabase: `3.2.6`

**Actual (libs.versions.toml):**
- Compose BOM: `2026.01.00`
- Supabase: `3.3.0`

**Action:** Keep using actual versions (2026.01.00, 3.3.0). Update CLAUDE.md on next major sync.

---

## Key Files for Reference

- State machine: feature/game/src/main/kotlin/com/creative/kta/feature/game/domain/manage/GameStateMachine.kt
- ViewModel: feature/game/src/main/kotlin/com/creative/kta/feature/game/ui/viewmodel/GameViewModel.kt
- Side effects: feature/game/src/main/kotlin/com/creative/kta/feature/game/domain/manage/handler/
- Core DI: core/src/main/kotlin/com/creative/kta/core/di/CoreModule.kt
- Test patterns: core/src/test/kotlin/com/creative/kta/core/ (QzDispatchers test utils)

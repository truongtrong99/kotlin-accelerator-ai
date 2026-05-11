# System Architecture

## High-Level Design

```
┌────────────────────────────────────────────────────┐
│                 Presentation Layer                 │
│  (Compose UI: Routes, Screens, Dialogs, Qzds*)    │
├────────────────────────────────────────────────────┤
│                  Domain Layer                      │
│ (Use Cases, Manager Contracts, GameStateMachine) │
├────────────────────────────────────────────────────┤
│                   Data Layer                       │
│  (Repositories, Services: Supabase, Firebase, etc) │
├────────────────────────────────────────────────────┤
│                   Core Layer                       │
│  (UseCase bases, QzDispatchers, FeatureRegistry)  │
└────────────────────────────────────────────────────┘
```

All features use **DRE-KT state management** (Game feature primary pattern), dynamically discovered via **FeatureRegistry**.

### Module Dependency Direction

Domain/data boundaries now follow one direction:

```
app + feature modules
        ↓
domain  ←  data
        ↓
core
```

- `domain` owns use cases, domain rules, manager contracts, repository/service abstractions, local contracts, and shared domain-facing models.
- `data` owns concrete implementations for Supabase, Firebase, RevenueCat, DataStore, audio, haptic, local repositories, and manager implementations.
- Feature modules consume domain abstractions and models. They do not depend directly on `:data`; the app keeps `:data` only to install `dataModule`.

---

## DRE-KT State Machine (Game Feature)

### Pure Reducer Pattern

**GameStateMachine.kt** (544 LOC):
```
Input: (CurrentState, Action) 
  ↓
[19 Action Handlers — Pure Functions, No I/O]
  ↓
Output: ReduceResult<NewState, SideEffects, AsyncOperations>
  ↓
Side Effect Handlers [6 parallel] + Async Op Executor [concurrent]
```

**State Union:**
```kotlin
data class GameState(
    val phase: GamePhase,  // NotStarted | Playing | Answered | GameOver | Victory
    val overlay: GameUiOverlay,  // None | MoneyLadder | Confirmation | ... (8 states)
    val session: CurrentGameSession,
    val feedback: GameFeedback,
    val timeBudget: Int,
    val selectedAnswer: Int?
)

// Immutable unions
sealed interface GamePhase {
    data object NotStarted : GamePhase
    data class Playing(val questionIndex: Int, val timeLeft: Int) : GamePhase
    data class Answered(val selectedAnswer: Int, val isCorrect: Boolean, val revealState: RevealState) : GamePhase
    data class GameOver(val finalAmount: Int) : GamePhase
    data class Victory(val totalAmount: Int) : GamePhase
}

sealed interface GameUiOverlay {
    data object None : GameUiOverlay
    data object MoneyLadder : GameUiOverlay
    data object ConfirmWalkAway : GameUiOverlay
    data object ConfirmExitGame : GameUiOverlay
    data class Explanation(val text: String) : GameUiOverlay
    data class AudiencePollResults(val percentages: Map<Int, Int>) : GameUiOverlay
    data class AIAssistantHint(val hint: String) : GameUiOverlay
    data object GameEnded : GameUiOverlay
}
```

### 19 Action Handlers

| Action | Handler | Output State |
|--------|---------|--------------|
| StartGame | Load question + session init | Playing |
| SelectAnswer | Validate, mark correct/wrong | Answered |
| RevealAnswer | Animate correct answer highlight | Answered (revealState = Revealed) |
| RequestLifeline | Process 50/50, audience, phone | Answered + overlay |
| SkipQuestion | Move to next or end game | Playing or GameOver |
| WalkAway | End game, lock winnings | GameOver |
| RequestAIHint | Load hint, dispatch async op | Answered + overlay |
| TimerTick | Decrement timeLeft | Playing (unchanged phase) |
| TimerExpired | Auto-answer timeout | Answered |
| ShowExplanation | Display post-question text | Answered + Explanation overlay |
| HideExplanation | Clear overlay | Answered |
| DismissOverlay | Close dialogs | reverts to previous overlay state |
| NextQuestion | Advance to next quiz | Playing (new question) |
| GameComplete | Victory or GameOver | Victory or GameOver |
| RestartGame | Reset state to NotStarted | NotStarted |
| SyncGameHistory | Persist to repository | (no state change) |
| LogAnalyticsEvent | Fire event | (no state change) |
| SetFeedback | Audio/haptic state | (no state change) |
| ResumeGame | Continue after pause | Playing (restore timer) |

### ReduceResult Output

```kotlin
data class ReduceResult<State, Effect, AsyncOp>(
    val newState: State,
    val effects: List<Effect>,
    val asyncOps: List<AsyncOp>
)
```

**Effects (GameSideEffect):**
- TimerStarted, TimerStopped, TimerTick
- PlaySound, PlayHaptic
- LogAnalyticsEvent
- NavigateToScreen
- ShowOverlay, HideOverlay
- PersistGameHistory

**Async Operations (GameAsyncOp):**
- LoadGame(questionIndex: Int)
- ProcessAnswer(questionIndex: Int, selectedAnswer: Int)
- RequestLifeline(type: LifelineType)

### Determinism Guarantee

```
Given: GameState S1, Action A
Then: GameStateMachine.reduce(S1, A) == GameStateMachine.reduce(S1, A)  // Always
```

No time dependency, no random values, no external I/O. Enables:
- Replay for debugging: store all (State, Action) pairs, replay sequence
- Time travel: rewind to any state by replaying from start
- Parallel testing: multiple threads can call reducer safely

---

## Side Effect Handlers (6 per Feature)

Each handler filters irrelevant effects and performs I/O:

### GameViewModel Setup

```kotlin
class GameViewModel(
    private val gameStateMachine: GameStateMachine,
    private val timerHandler: TimerSideEffectHandler,
    private val feedbackHandler: FeedbackSideEffectHandler,
    private val analyticsHandler: AnalyticsSideEffectHandler,
    private val navigationHandler: NavigationSideEffectHandler,
    private val overlayHandler: OverlaySideEffectHandler,
    private val statsHandler: GameStatsSideEffectHandler
) : DreStoreViewModel<GameState, GameAction, GameSideEffect, GameAsyncOp>() {

    override fun reduce(state: GameState, action: GameAction) = gameStateMachine.reduce(state, action)
    
    init {
        // Register all 6 handlers
        registerSideEffectHandler(timerHandler)
        registerSideEffectHandler(feedbackHandler)
        registerSideEffectHandler(analyticsHandler)
        registerSideEffectHandler(navigationHandler)
        registerSideEffectHandler(overlayHandler)
        registerSideEffectHandler(statsHandler)
        
        // Async op executor
        registerAsyncOpExecutor(GameAsyncOpExecutor(...))
    }
}
```

### Handler Pattern

```kotlin
class TimerSideEffectHandler(
    private val dispatchers: QzDispatchers
) : SideEffectHandler<GameSideEffect> {
    
    override fun filter(effect: GameSideEffect): Boolean =
        effect is GameSideEffect.TimerStarted || effect is GameSideEffect.TimerStopped
    
    override suspend fun handle(effect: GameSideEffect) {
        when (effect) {
            is GameSideEffect.TimerStarted -> startCountdown(effect.duration)
            is GameSideEffect.TimerStopped -> stopCountdown()
            else -> {} // filtered out by filter()
        }
    }
}
```

### Handler Concurrency

All 6 handlers run in parallel after reducer completes:

```
Action → Reducer → [ReduceResult]
                    ├─ TimerHandler (manages countdown)
                    ├─ FeedbackHandler (plays audio/haptic)
                    ├─ AnalyticsHandler (logs events)
                    ├─ NavigationHandler (shows dialogs)
                    ├─ OverlayHandler (updates overlay state)
                    └─ StatsHandler (persists to DB)
                    
                    [All run concurrently, no blocking]
```

---

## Dynamic Feature Discovery (FeatureRegistry)

### Two-Interface Pattern

**FeatureModuleInitializer** — Provides Koin module:
```kotlin
interface FeatureModuleInitializer {
    fun provideModule(): Module
}

class GameFeatureInitializer : FeatureModuleInitializer {
    override fun provideModule(): Module = module {
        viewModel { GameViewModel(...) }
        single { GameStateMachine() }
        // 6 handlers, executor, etc.
    }
}
```

**FeatureNavigationProvider** — Provides routes:
```kotlin
interface FeatureNavigationProvider {
    fun provideRoutes(): List<NavRoute>
}

class GameFeatureInitializer : FeatureNavigationProvider {
    override fun provideRoutes(): List<NavRoute> = listOf(
        NavRoute.Game
    )
}
```

### Runtime Discovery

**App.kt:**
```kotlin
fun main() {
    startKoin {
        modules(appModule, coreModule, dataModule, domainModule)
    }
    
    FeatureRegistry.load(context)  // Discovers all dynamic feature modules
}
```

**FeatureRegistry.kt:**
```kotlin
object FeatureRegistry {
    fun load(context: Context) {
        val features = ServiceLoader.load(FeatureModuleInitializer::class.java)
        features.forEach { initializer ->
            Koin.current.loadModules(listOf(initializer.provideModule()))
        }
    }
}
```

**Manifest Declaration:**
```xml
<meta-data
    android:name="com.creative.kta.feature.game.GameFeatureInitializer"
    android:value="FeatureModuleInitializer" />
```

---

## Data Layer Architecture

### Repository Pattern

```
ViewModel → UseCase → Repository → Service + Local Cache
                       ↓
                    Supabase / Firebase / DataStore
```

**QuestionRepository:**
- fetch(id: Int): Flow<QuizData>
- Supabase: PostgREST GET /questions
- Cache: Memory + DataStore proto

**GameHistoryRepository:**
- saveGame(entry: GameHistoryEntry): Result<Unit>
- Supabase: INSERT into game_history
- Sync: ChargingSyncWorker on device charging

**LeaderboardRepository:**
- fetchGlobal(limit: Int): Flow<List<LeaderboardEntry>>
- Supabase: PostgREST GET /leaderboard (ordered by score desc)
- Cache: TTL 5 minutes, refreshable

### Service Layering

**AuthService (Supabase):**
```kotlin
interface AuthService {
    suspend fun signUpWithEmail(email: String, password: String): Result<Unit>
    suspend fun signInWithEmail(email: String, password: String): Result<Unit>
    suspend fun signInWithGoogle(idToken: String): Result<Unit>
    fun sessionFlow(): Flow<Session?>
    suspend fun signOut(): Result<Unit>
}
```

**AIHintService (Primary: Gemini, Fallback: Local):**
```kotlin
interface AIHintService {
    suspend fun requestHint(question: String, options: List<String>): Result<String>
}

// Primary: Ktor HTTP → Gemini API
// Fallback: Local LLM or hardcoded hints if Gemini fails
```

**SubscriptionService (RevenueCat):**
```kotlin
interface SubscriptionService {
    suspend fun getOfferings(): Result<List<Offering>>
    suspend fun purchasePackage(id: String): Result<Unit>
    suspend fun restorePurchases(): Result<Unit>
    fun isPremiumFlow(): Flow<Boolean>
}
```

### Caching Strategy

| Repository | Cache Type | TTL | Refresh Trigger |
|------------|-----------|-----|-----------------|
| Questions | Memory + DataStore proto | Infinite | New game load |
| GameHistory | Supabase only | — | Manual sync on charging |
| Leaderboard | Memory | 5 minutes | Manual pull-to-refresh |
| Achievements | Memory | Session | Auth change |
| DailyChallenge | Memory | 24h | Time-based check |

---

## Domain Layer: Use Cases & Managers

### Use Case Pattern

```kotlin
// Two base classes
fun interface UseCase<Input, Output> {
    suspend operator fun invoke(input: Input): Output
}

fun interface FlowUseCase<Input, Output> {
    operator fun invoke(input: Input): Flow<Output>
}

// Example: Result<T> wrapper
class SignInWithEmailUseCase(private val authService: AuthService) : 
    UseCase<SignInInput, Result<Unit>> {
    
    override suspend fun invoke(input: SignInInput): Result<Unit> =
        try {
            authService.signInWithEmail(input.email, input.password)
        } catch (e: Exception) {
            Result.failure(e)
        }
}
```

### Manager Pattern (Stateful)

```kotlin
class SubscriptionManager(
    private val revenueCatService: SubscriptionService,
    private val dispatchers: QzDispatchers
) {
    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()
    
    private val _offerings = MutableStateFlow<List<Offering>>(emptyList())
    val offerings: StateFlow<List<Offering>> = _offerings.asStateFlow()
    
    suspend fun loadOfferings() {
        revenueCatService.getOfferings()
            .onSuccess { _offerings.value = it }
            .onFailure { logError(it) }
    }
}
```

### Error Mapping (AuthErrorMapper)

```kotlin
object AuthErrorMapper {
    fun mapToMessage(exception: Exception): String = when (exception) {
        is InvalidPasswordException -> "Invalid password"
        is UserNotFoundException -> "Email not found"
        is InvalidEmailException -> "Invalid email format"
        is NetworkException -> "Network error. Check your connection."
        else -> "Unknown error. Please try again."
    }
}
```

---

## Two-Phase Game Initialization

### Phase 1: MenuViewModel.loadNewGame()

```kotlin
// In MenuViewModel, user taps "Play"
fun loadNewGame() {
    scope.launch {
        val result = loadGameUseCase()  // Fetch questions
        result.onSuccess { session ->
            currentSession = session
            navigateToGame()  // Route to GameRoute
        }
    }
}
```

### Phase 2: GameRoute LaunchedEffect

```kotlin
@Composable
fun GameRoute(navController: NavController) {
    val viewModel = koinViewModel<GameViewModel>()
    
    LaunchedEffect(Unit) {
        viewModel.startGame()  // Timer starts HERE
    }
    
    GameScreen(viewModel.state, viewModel::dispatch)
}
```

**Why two phases?**
1. Reduces splash screen time (questions pre-loaded)
2. Ensures timer accuracy (starts only when UI ready to display)
3. Graceful degradation (can show cached questions if late load)

---

## Async Operation Execution (GameAsyncOpExecutor)

```kotlin
class GameAsyncOpExecutor(
    private val questionRepository: QuestionRepository,
    private val aiHintService: AIHintService
) : AsyncOpExecutor<GameState, GameAction, GameAsyncOp> {
    
    override suspend fun execute(
        op: GameAsyncOp,
        onSuccess: (GameAction) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        when (op) {
            is GameAsyncOp.LoadGame -> {
                val result = questionRepository.fetch(op.questionIndex)
                result.onSuccess { question ->
                    onSuccess(GameAction.QuestionLoaded(question))
                }
                result.onFailure { onFailure(it) }
            }
            
            is GameAsyncOp.ProcessAnswer -> {
                val isCorrect = validateAnswer(op.selectedAnswer, op.correctAnswer)
                onSuccess(GameAction.AnswerProcessed(isCorrect))
            }
            
            is GameAsyncOp.RequestLifeline -> {
                val hint = aiHintService.requestHint(op.question, op.options)
                hint.onSuccess { text ->
                    onSuccess(GameAction.HintReceived(text))
                }
            }
        }
    }
}
```

All async ops run concurrently. Callbacks dispatch actions → reducer → new state.

---

## Compose UI Integration

### Route Entry Points (Per Feature)

```kotlin
// game/ui/screen/GameRoute.kt
@Composable
fun GameRoute(navController: NavController) {
    val viewModel = koinViewModel<GameViewModel>()
    val state by viewModel.state.collectAsState()
    
    GameScreen(
        state = state,
        onSelectAnswer = remember { viewModel::selectAnswer },
        onRequestLifeline = remember { viewModel::requestLifeline }
    )
}

// menu/ui/screen/MenuRoute.kt
@Composable
fun MenuRoute(navController: NavController) {
    val viewModel = koinViewModel<MenuViewModel>()
    val state by viewModel.state.collectAsState()
    
    MenuScreen(state = state, onPlay = remember { { viewModel.play() } })
}
```

### Screen Content (No State Logic)

```kotlin
@Composable
fun GameScreen(
    state: GameState,
    onSelectAnswer: (Int) -> Unit,
    onRequestLifeline: (LifelineType) -> Unit
) {
    // Pure UI, no logic
    Column {
        GameQuestion(state.question, state.answered)
        
        AnimatedVisibility(visible = state.overlay is GameUiOverlay.MoneyLadder) {
            MoneyLadderDialog(state.session.currentLevel)
        }
        
        // 4 answer options with callbacks
        repeat(4) { index ->
            AnswerOption(
                text = state.question.options[index],
                isSelected = state.selectedAnswer == index,
                isCorrect = state.selectedAnswer == index && state.isAnswered,
                onClick = { onSelectAnswer(index) }
            )
        }
    }
}
```

### Dialog Mapping (GameScreenMapper.kt)

```kotlin
object GameScreenMapper {
    fun mapToDialog(phase: GamePhase, overlay: GameUiOverlay): GameDialog =
        when {
            overlay is GameUiOverlay.MoneyLadder -> GameDialog.MoneyLadderDialog(...)
            overlay is GameUiOverlay.Explanation -> GameDialog.ExplanationDialog(...)
            overlay is GameUiOverlay.AudiencePollResults -> GameDialog.AudiencePollDialog(...)
            phase is GamePhase.GameOver -> GameDialog.GameOverDialog(...)
            phase is GamePhase.Victory -> GameDialog.VictoryDialog(...)
            else -> GameDialog.None
        }
}
```

---

## Theme Integration

### CompositionLocal Tokens

```kotlin
@Composable
fun QzdsTheme(
    isDarkMode: Boolean = isSystemInDarkMode(),
    content: @Composable () -> Unit
) {
    val colors = if (isDarkMode) darkColorScheme else lightColorScheme
    val spacing = QzdsSpacingTokens
    val typography = AppTypography
    
    CompositionLocalProvider(
        LocalQzdsColors provides colors,
        LocalQzdsSpacing provides spacing,
        LocalQzdsTypography provides typography
    ) {
        content()
    }
}

// Access in any composable
val colors = QzdsTheme.colors  // static object
val spacing = QzdsTheme.spacing
```

### Design System Tokens

| Category | Examples | Usage |
|----------|----------|-------|
| Colors | primary, secondary, tertiary, surface, error | Buttons, text, backgrounds |
| Spacing | 4dp, 8dp, 12dp, 16dp, 24dp, 32dp | Padding, margins, gaps |
| Typography | display, headline, title, body, label | Text styles |
| Shape | 4dp, 8dp, 16dp corner radius | Buttons, cards, dialogs |
| Elevation | 0-5 (0, 1, 3, 6, 8, 12dp) | Shadows, z-order |
| Motion | spring, tween, easing functions | Animations |

---

## Dependency Injection Hierarchy

```
AppModule (app)
├── coreModule (core)
│   ├── UseCase/FlowUseCase singletons
│   ├── QzDispatchers impl
│   ├── FeatureRegistry
│   ├── ScopeQualifier
│   └── Config gates
├── dataModule (data)
│   ├── Repositories (5)
│   ├── Services (6)
│   ├── Managers (AudioManager, HapticManager, SyncManager)
│   └── Ktor/Supabase clients
├── domainModule (domain)
│   ├── Use cases (20+)
│   ├── Managers (UserProfile, Achievement, Subscription)
│   └── AuthErrorMapper
└── Feature Modules (loaded via FeatureRegistry)
    ├── gameModule (game)
    │   ├── GameViewModel
    │   ├── GameStateMachine
    │   ├── 6 side-effect handlers
    │   └── GameAsyncOpExecutor
    ├── menuModule (menu)
    │   ├── 4 ViewModels
    │   └── 7 side-effect handlers
    └── paywallModule (paywall)
        └── PaywallViewModel
```

---

## Data Flow Example: Selecting an Answer

```
User taps answer option #2
    ↓
GameScreen calls onSelectAnswer(2)
    ↓
GameViewModel.selectAnswer(2)
    ↓
dispatch(GameAction.SelectAnswer(2, correctAnswer = 1))
    ↓
GameStateMachine.reduce(state, action)
    ├─ New phase: Answered(selectedAnswer=2, isCorrect=false, revealState=Revealed)
    ├─ New overlay: Explanation
    ├─ Effects: [PlaySound(wrong), LogAnalyticsEvent(answer_selected), ShowOverlay(Explanation)]
    └─ AsyncOps: [RequestLifeline(AIHint)]
    ↓
ReduceResult dispatched to 6 handlers (concurrent)
├─ FeedbackHandler: plays wrong-answer sound + vibration
├─ AnalyticsHandler: logs answer_selected event
├─ OverlayHandler: shows explanation dialog
├─ GameAsyncOpExecutor: requests AI hint (async)
├─ NavigationHandler: no-op (no route change)
└─ StatsHandler: no-op (not yet game-over)
    ↓
UI recomposes with new state
├─ Question highlights correct answer (animated)
├─ Selected answer shows red (animated)
├─ Explanation overlay appears (animated)
└─ AI hint loading spinner (if hint requested)
```

---

## Error Recovery

### Offline Graceful Degradation

```
Question load fails (network offline)
    ↓
QuestionRepository tries Supabase
    ↓
On failure, falls back to cached questions (DataStore)
    ↓
If no cache, returns error to UI
    ↓
ViewModel shows "No questions available. Check your connection."
```

### Gemini Fallback

```
AIHintService.requestHint()
    ├─ Primary: Ktor POST to Gemini API
    ├─ On timeout/failure: Local fallback hints
    └─ Returns hint text (same interface)
```

### Session Recovery (Future)

```
App killed mid-game
    ↓
On restart, GameRoute checks CurrentGameSession.isInitialized()
    ↓
If true, resume game (restore phase, timeBudget, question state)
    ↓
If false, start new game
```

---

## Testing Architecture

### Reducer Testing (Pure Function)

```kotlin
@Test
fun testSelectAnswerWrong() {
    val state = GameState(phase = Playing(0, 30000), ...)
    val action = GameAction.SelectAnswer(3, correctAnswer = 1)
    
    val result = gameStateMachine.reduce(state, action)
    
    assert(result.newState.phase is Answered)
    assert((result.newState.phase as Answered).isCorrect == false)
    assert(result.effects.any { it is TimerStopped })
}
```

### Side Effect Handler Testing

```kotlin
@Test
fun testTimerHandlerStartsCountdown() = runTest {
    val handler = TimerSideEffectHandler(testDispatchers)
    
    handler.handle(GameSideEffect.TimerStarted(30000))
    advanceTimeBy(5000)
    
    // Assert timer callback was invoked
}
```

### ViewModel Integration Testing

```kotlin
@Test
fun testGameFlow() = runTest {
    viewModel.state.test {
        val initial = awaitItem()
        viewModel.dispatch(GameAction.StartGame)
        advanceUntilIdle()
        val playing = awaitItem()
        assert(playing.phase is Playing)
    }
}
```

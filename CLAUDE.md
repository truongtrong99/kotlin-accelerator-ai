# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
./gradlew assembleDebug              # Build debug APK
./gradlew installDebug               # Install to device/emulator
./gradlew test                       # Run all unit tests
./gradlew testDebugUnitTest          # Run debug unit tests only
./gradlew :feature:game:testDebugUnitTest  # Run single module tests
./gradlew test --tests "*.GameManagerImplTest"  # Run single test class
./gradlew :data:compileDebugKotlin   # Verify data module compiles (no google-services.json needed)
./gradlew clean assembleDebug        # Clean rebuild
./gradlew detekt                     # Run static analysis (warning-only, never fails build)
```

## Coverage Commands

```bash
./gradlew jacocoTestReportAll        # Aggregated coverage (all modules)
./gradlew :feature:game:jacocoTestReport  # Per-module coverage
./gradlew :app:jacocoVerification    # Enforce 65% minimum (app module)
```

| Report | Path |
|--------|------|
| Aggregated HTML | `build/reports/jacoco/all/html/index.html` |
| Module HTML | `{module}/build/reports/jacoco/jacocoTestReport/html/` |

## Architecture Overview

**Stack**: Kotlin 2.3.0, Compose BOM 2025.12.01, Koin 4.1.1, Supabase 3.2.6, Firebase BOM 34.8.0, dre-kt (dev.drekt)
**Pattern**: Modular MVVM + Clean Architecture + DRE-KT pure reducer, 100% Compose UI
**SDK**: Min 26, Target/Compile 36, JVM 17

### Module Dependency Graph

```
:app (entry point, WorkManager, navigation host)
  ├── :feature:game      (dynamic) — DRE-KT FSM, GameStateMachine + 7 handlers, lifelines, dialogs
  ├── :feature:menu      (dynamic) — auth flows, quiz selection, settings + leaderboard subpackages
  ├── :feature:paywall   (dynamic) — premium subscription UI (NEW)
  ├── :domain            — use cases, managers (game, user, auth)
  ├── :data              — repositories, Supabase/Firebase/DataStore services
  ├── :core              — QzDispatchers, UseCase bases, FeatureRegistry, ScopeQualifier
  ├── :ui-components     — 55+ Qzds* reusable composables
  ├── :theme             — Material 3 design tokens
  └── :secrets           — NDK C++ XOR-obfuscated API keys
```

Feature modules are `com.android.dynamic-feature` plugins that depend on `:app`. Each implements `FeatureModuleInitializer` to register its Koin module and `FeatureNavigationProvider` to register routes. Discovery happens in `App.kt` via `FeatureRegistry`.

### DRE-KT State Management (Game Feature)

GameViewModel extends `DreStoreViewModel<GameState, GameAction, GameSideEffect, GameAsyncOp>` (dre-kt library):

- **`GameStateMachine`** (pure reducer): Implements `Reducer` trait, 19 action handlers, no I/O, deterministic, fully testable
- **`GamePhase`** (5 states): `NotStarted → Playing → Answered(selectedAnswer, isCorrect, revealState) → GameOver(finalAmount) | Victory(totalAmount)` (Loaded removed)
- **`GameUiOverlay`** (8 states): `None | MoneyLadder | ConfirmWalkAway | ConfirmExitGame | Explanation | AudiencePollResults | AIAssistantHint | GameEnded` (WatchAdPrompt removed)
- **7 Side Effect Handlers**: TimerSideEffectHandler, FeedbackSideEffectHandler, AnalyticsSideEffectHandler, NavigationSideEffectHandler, OverlaySideEffectHandler, GameStatsSideEffectHandler, GameAsyncOpExecutor
- **`ReduceResult<State, Effect, AsyncOp>`**: New type replacing old Pair<State, List<Effect>>

`GameScreenMapper.kt` maps (GamePhase, GameUiOverlay) to `GameDialog` sealed interface for rendering.

### Critical Patterns

1. **DRE-KT Pure Reducer**: GameStateMachine (no I/O, no async) → ReduceResult → 7 handlers process effects in parallel. Reducer is deterministic, fully testable. GameViewModel thin dispatcher (257 LOC).

2. **Async Operations**: GameAsyncOp sealed interface (LoadGame, ProcessAnswer, RequestLifelines) executed by GameAsyncOpExecutor, separate from side effect handlers.

3. **Side Effect Handlers**: Each implements `SideEffectHandler<E>`, single concern, filters irrelevant effects. Example: TimerSideEffectHandler manages countdown, FeedbackSideEffectHandler plays audio/haptics.

4. **Route Pattern**: Route composable creates ViewModel inside via `koinViewModel()`, never as parameter. Route connects NavController → ViewModel → Screen.

5. **UseCase Pattern**: Two abstract bases in `:core`:
   - `UseCase<Input, Output>` — `suspend operator fun invoke(input): Output`
   - `FlowUseCase<Input, Output>` — `operator fun invoke(input): Flow<Output>`
   Use cases wrap single service calls. For `Result<T>` returns, use real UseCase instances backed by mocked services (see Testing section).

6. **ScopeQualifier**: Koin qualifier enum distinguishing `SINGLETON` (app-wide, survives recreation) vs `FACTORY` (caller-owned) CoroutineScope injection.

7. **QzDispatchers**: Interface abstracting `io`/`main` dispatchers. Inject everywhere, never use `Dispatchers.IO` directly. Tests use `TestDispatchers(testScheduler)`.

8. **Non-nullable Session**: `CurrentGameSession.empty()` instead of nullable. Check `session.isInitialized()` before use.

9. **Two-Phase Game Init**: `loadNewGame()` (MenuViewModel) → navigate → `startGame()` (GameRoute LaunchedEffect). Timer starts on phase 2.

10. **FeatureModuleInitializer**: Each dynamic feature module implements this interface to provide its Koin module. Registered via `FeatureRegistry` at app startup.

### Key Files

| Purpose | Location | LOC |
|---------|----------|-----|
| Pure reducer (DRE-KT) | `feature/game/.../domain/manage/GameStateMachine.kt` | 544 |
| Game ViewModel | `feature/game/.../viewmodel/GameViewModel.kt` | 257 |
| Async op executor | `feature/game/.../domain/manage/GameAsyncOpExecutor.kt` | 85 |
| Side effect handlers (7) | `feature/game/.../domain/manage/handler/*.kt` | 30-40 each |
| Game state types | `feature/game/.../domain/manage/GamePhase.kt`, `GameUiOverlay.kt`, `GameState.kt` | 5-40 each |
| Game actions | `feature/game/.../domain/manage/GameAction.kt` | 60 |
| Game effects | `feature/game/.../domain/manage/GameSideEffect.kt` | 55 |
| Dialog mapper | `feature/game/.../screen/GameScreenMapper.kt` | 291 |
| Session model | `feature/game/.../domain/manage/CurrentGameSession.kt` | 30 |
| Auth service interface | `data/.../service/auth/AuthService.kt` | 15 |
| Auth error mapping | `domain/.../usecase/auth/AuthErrorMapper.kt` | 40 |
| DI modules | `core/.../di/CoreModule.kt`, `data/.../di/DataModule.kt`, `domain/.../di/DomainModule.kt`, feature `*FeatureModule.kt` | 20-60 each |
| Feature discovery | `core/.../di/FeatureRegistry.kt`, `FeatureModuleInitializer.kt` | 50, 3 |
| Entry point | `app/.../LauncherActivity.kt` + `App.kt` | 40, 30 |
| Navigation | `app/.../navigation/AppNavHost.kt`, `NavRoutes.kt` | 80, 15 |

## Unit Testing

**Framework**: JUnit 4 + MockK + Turbine (StateFlow testing) + kotlinx-coroutines-test

### Test Patterns

**ViewModel tests** — set `Dispatchers.Main` to test dispatcher, use Turbine's `.test {}` for StateFlow:
```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class MyViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(testDispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun `test state update`() = runTest {
        viewModel.uiState.test {
            // Subscribe BEFORE triggering action (WhileSubscribed requirement)
            val initial = awaitItem()
            viewModel.doSomething()
            advanceUntilIdle()
            val updated = awaitItem()
        }
    }
}
```

**MockK + Result inline class pitfall**: Cannot mock `UseCase<Input, Result<T>>` — MockK breaks with `Result` inline class. Fix: instantiate real UseCase with a mocked service interface, then stub the service:
```kotlin
private val mockAuthService: AuthService = mockk()
private val realSignInUseCase = SignInWithEmailUseCase(mockAuthService)
// then: coEvery { mockAuthService.signIn(any(), any()) } returns Result.success(Unit)
```

**Turbine + WhileSubscribed**: Must `.test {}` (subscribe) BEFORE triggering ViewModel actions. If you `advanceUntilIdle()` after action, you only get stale initial values without active subscription.

**Turbine + advanceUntilIdle**: `advanceUntilIdle()` advances ALL virtual time including delayed jobs (e.g., auto-dismiss). To test intermediate states, use `awaitItem()` sequentially.

**QzDispatchers in tests**: Use `TestDispatchers(testScheduler)` from `:core` test sources. Inject into managers/services under test.

### Test file locations

Tests mirror source structure: `{module}/src/test/kotlin/.../{TestClass}.kt`

## Compose Optimization

### Stability

- Mark data classes passed to composables with `@Stable` or `@Immutable` (from `androidx.compose.runtime`)
- Currently applied: `UserProfile` (`@Stable`), `GameScreenUiState` (`@Immutable`), `MenuDialogState` inner classes (`@Stable`)
- Sealed interfaces/classes with only `data class`/`data object` subtypes are inherently stable

### Callback Memoization

In Route composables, wrap method references in `remember` to prevent recomposition:
```kotlin
val onSignIn = remember { viewModel::signIn }      // stable reference
val onPlay = remember { { viewModel.startGame() } } // stable lambda
```

Do NOT `remember` callbacks that are already stable (e.g., direct method references on stable objects).

### Component Design

- **Qzds prefix**: All custom components use `Qzds*` (Quiz Design System)
- **Route suffix**: Screen integration files — `MenuRoute.kt`, `GameRoute.kt`
- Prefer `@Composable` parameters over complex state objects for leaf components
- Use `derivedStateOf` for computed values that depend on frequently-changing state

### Animation (Non-negotiable)

- **Smooth animation is mandatory** for all UI transitions, state changes, and user interactions
- Use `AnimatedVisibility`, `AnimatedContent`, `animateContentSize`, `Crossfade` for state-driven transitions
- Use `animateFloatAsState`, `animateDpAsState`, `animateColorAsState` for property animations
- Navigation transitions must use shared element transitions or `fadeIn`/`fadeOut` + `slideIn`/`slideOut`
- Never snap between states — all visual changes must be animated with appropriate easing and duration
- Prefer `spring()` for interactive/physical feel, `tween()` for precise timing
- Minimum animation duration: 150ms for micro-interactions, 300ms for screen transitions
- Use `QzdsMotionPresets` from `:ui-components` when available for consistent motion language

## Environment Setup

`local.properties` (gitignored):
```properties
supabase.url=your_supabase_url
supabase.anon.key=your_anon_key
google.server.clientId=your_google_client_id
```

`google-services.json` required in `app/` for full build. Without it, use `:data:compileDebugKotlin` to verify data module changes.

## Documentation

Detailed docs in `./docs/`:
- `system-architecture.md` — Full technical design, dual FSM, module interactions
- `code-standards.md` — Conventions, error handling, Compose patterns
- `codebase-summary.md` — File organization, module breakdown
- `project-overview-pdr.md` — Product requirements
- `design-guidelines.md` — UI/UX patterns, component library

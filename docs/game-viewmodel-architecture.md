# GameViewModel Architecture

## Overview

`GameViewModel` is the orchestration layer of the game feature. It does NOT contain business logic — instead it delegates to a `GameStateMachine` for state transitions, a `GameAsyncOpExecutor` for async I/O, and a list of `SideEffectHandler`s for fire-and-forget effects.

## Core Architecture

```
User Action → dispatch(GameAction)
                    │
                    ▼
        GameStateMachine.reduce(state, action)
                    │
          ┌─────────┼──────────┐
          ▼         ▼          ▼
      newState   effects    asyncOp?
          │         │          │
          ▼         ▼          ▼
    _state.value  Channel   executeAsyncOp()
          │      (buffered)     │
          ▼         │           ▼
     UI StateFlows  │     dispatch(result action)
                    ▼
            SideEffectHandlers
```

## Components

### 1. Dispatch Loop (`dispatch`)

Single entry point for all state changes. Runs on `mainImmediate` dispatcher.

```
dispatch(action) →
  1. stateMachine.reduce(currentState, action) → (newState, effects, asyncOp?)
  2. _state.value = newState
  3. effects → _sideEffects channel (trySend, fire-and-forget)
  4. asyncOp → launch { executeAsyncOp(op, session snapshot) }
```

Key design: captures `newState.session` snapshot before launching async work to avoid stale reads.

### 2. Async Operations (`executeAsyncOp`)

Handles all I/O-bound work via `GameAsyncOpExecutor`. Each operation ends by dispatching a result action back into the state machine.

| AsyncOp | Executor Call | Result Action |
|---------|--------------|---------------|
| `LoadGame` | `loadGame()` | `GameLoaded(session, timePerQuestion)` |
| `ProcessAnswer` | `processAnswer(answer, session)` + 1.5s delay | `AnswerRevealed(result)` |
| `ShowExplanation` | 1s delay | `ShowExplanation(isCorrect, wrongAnswer)` |
| `LoadNextQuestion` | — | `NextQuestionLoaded` |
| `RequestFiftyFifty` | `requestFiftyFifty(session)` | `FiftyFiftyApplied(session)` |
| `RequestAudiencePoll` | `requestAudiencePoll(session)` | `AudiencePollResult(results)` |
| `RequestAIAssistant` | `requestAIAssistant(session)` | `AIAssistantResult(data)` |

Delays (`ANSWER_REVEAL_DELAY_MS = 1500`, `EXPLANATION_SHOW_DELAY_MS = 1000`) create pacing between transitions.

### 3. Side Effect Handlers

Six handlers process effects from a buffered Channel in parallel. Each handler decides internally which effects it cares about.

| Handler | Responsibility |
|---------|---------------|
| `TimerSideEffectHandler` | Start/stop game timer, tick updates to `_timerData` |
| `GameStatsSideEffectHandler` | Update user profile stats (wins, losses, etc.) |
| `FeedbackSideEffectHandler` | Haptic/sound feedback via `GameFeedbackController` |
| `AnalyticsSideEffectHandler` | Track events via `AnalyticsManager` |
| `OverlaySideEffectHandler` | Queue/dequeue UI overlays via `GameOverlayQueueManager` |
| `NavigationSideEffectHandler` | Emit `GameEvent`s for navigation (back to menu, share, etc.) |

Timer handler feeds back into the dispatch loop: `onTimerComplete → dispatch(GameAction.TimeOut)`.

### 4. UI State Flows

Three `StateFlow`s exposed via `IGameViewModel` interface:

| Flow | Source | Maps To |
|------|--------|---------|
| `gameScreenUiState` | `_state.map { session.toGameScreenUiState(phase) }` | Question, answers, progress |
| `dialogState` | `combine(_state, overlayQueueManager.currentOverlay)` → `buildGameDialog()` | Active dialog/overlay |
| `timerUiState` | `_timerData.map { ... }` | Countdown timer progress |

All use `distinctUntilChanged()` + `WhileSubscribed(5_000)`.

### 5. User Action Mapping

Actions from UI are mapped to `GameAction`s:

| UI Method | GameAction |
|-----------|------------|
| `startNewGame()` | Reset + `StartGame` |
| `submitAnswer(answer)` | `SubmitAnswer(answer)` |
| `toggleMoneyLadder(show)` | `ToggleMoneyLadder(show)` |
| `handleGameFeatureClick(type)` | Lookup from `FEATURE_BUTTON_ACTIONS` companion map |
| `onDismissDialog()` | `DismissOverlay(currentOverlay)` |
| `onConfirmWalkAway()` | `ConfirmWalkAway` |
| `onBackToMenu()` | `BackToMenu` |
| `onPlayAgain()` | Reset + `PlayAgain` |
| `onShareResult(text)` | `ShareResult(text)` |

Feature button mapping (companion object):

```
FIFTY_FIFTY      → UseFiftyFifty
AUDIENCE_POLL    → UseAudiencePoll
AI_ASSISTANT     → UseAIAssistant
WALK_AWAY        → ShowConfirmWalkAway
EXIT_GAME        → ShowConfirmExitGame
```

### 6. Reset & Cleanup

- `resetGameSession()`: Clears `feedbackController` timer thresholds + resets `_timerData` to empty
- `onCleared()`: Closes the `_sideEffects` Channel to stop the effect loop

## Data Flow Summary

```
UI tap
  → dispatch(GameAction)
    → StateMachine produces (State, Effects, AsyncOp?)
      → State updates UI flows immediately
      → Effects fire-and-forget to handlers (timer, haptics, analytics, overlays, navigation)
      → AsyncOp runs I/O then dispatches result action back to step 1
```

## Key Design Decisions

1. **Unidirectional data flow**: All mutations go through `dispatch → reduce → newState`
2. **No business logic in ViewModel**: Pure orchestration — logic lives in `GameStateMachine` and `GameAsyncOpExecutor`
3. **Session snapshot**: Async ops receive a snapshot of session at dispatch time, preventing race conditions
4. **Channel for effects**: Buffered channel with `trySend` — effects are fire-and-forget, dropped if buffer full (logged)
5. **Companion map for button actions**: Static lookup replaces `when` dispatch for feature button clicks

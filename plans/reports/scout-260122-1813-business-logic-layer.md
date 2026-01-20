# Business Logic Layer Scout Report

**Project:** AI Quiz (Android Kotlin)  
**Date:** 2026-01-22  
**Scope:** Comprehensive architecture review of business logic layer

---

## Executive Summary

The business logic layer follows **Clean Architecture + MVVM** with 9 integrated subsystems. Architecture emphasizes:
- **Reactive flows** for state management (StateFlow/SharedFlow)
- **Interface-based abstraction** for testability
- **Single Responsibility Principle** (AnswerProcessor, OverlayController, GameTimer)
- **Dependency Injection** via Koin
- **Coroutine-driven** async operations

---

## 1. Game Management Subsystem

**Location:** `/biz/manage/game/`  
**Files:** 15 files (~1200 LOC)

### Key Classes

| Class | Responsibility |
|-------|-----------------|
| **GameManager** (interface) | Public contract for game orchestration |
| **GameManagerImpl** | Orchestrates game flow, delegates to specialized handlers |
| **GamePhase** (sealed class) | State machine with 5 states: NotStarted → Loaded → Playing → Answered → (GameOver\|Victory) |
| **CurrentGameSession** | Immutable data model combining phase, session, overlay, and timer |
| **AnswerProcessor** | Pure function: validates answer, calculates money, determines safe havens |
| **OverlayController** | Manages UI overlay queue with timer pause/resume logic |
| **GameTimer** | Epoch-based countdown timer (60 FPS, supports pause/resume) |

### Architecture Patterns

**3-StateFlow Separation** (performance optimization):
```
_gamePhase (progression)
_sessionData (questions/lifelines/money)
_timerData (60fps updates)
      ↓
currentSession = combine() for backward compatibility
```

**Two-Phase Game Init:**
1. `loadNewGame()` (MenuViewModel) → GamePhase.Loaded
2. `startGameInternal()` (GameRoute LaunchedEffect) → GamePhase.Playing + timer start

**Immutable Data Models:**
- `GamePhase` sealed class enforces valid transitions
- `CurrentGameSession.copy()` used for state updates
- `AnswerResult` carries decision context

### Data Flow

```
User Action (UI) → GameManager.submitAnswer()
    ↓
AnswerProcessor.processAnswer(answer, question, index, guaranteed)
    ↓
AnswerResult { isCorrect, newMoneyEarned, isSafeHaven, newGuaranteedAmount }
    ↓
GameManagerImpl updates _sessionData + _gamePhase via StateFlow
    ↓
UI observes currentSession Flow → recomposes
```

---

## 2. User Management Subsystem

**Location:** `/biz/manage/user/` + `/biz/service/user/`  
**Files:** 8 files

### Key Abstractions

| Layer | Class | Purpose |
|-------|-------|---------|
| **Interface** | UserProfileManager | Manage user profile state & stats |
| **Local** | LocalDataStoreManagerImpl | DataStore persistence (guest data) |
| **Remote** | UserService (Supabase) | Fetch/upsert users via Supabase |
| **Model** | UserProfile, AppUser, SupabaseUser | Data models at different layers |

### Responsibilities

**UserProfileManager (manage/user/):**
- Exposes `userProfile: Flow<UserProfile>` for UI observation
- `addGameStats(moneyWon, questionCount)` - updates local & remote stats
- `resetToGuestDefaults()` - clears profile

**LocalDataManager (manage/local/):**
- Two independent flows: `userProfile` + `userSetting`
- Persists to Android DataStore (protocol buffer)

**UserService (service/user/):**
- `fetchAppUser(uuid)` - remote fetch from Supabase
- `upsertUser(request)` - insert or update user record

### Data Consistency Pattern

```
Local State (UserProfileLocal)
    ↓
UserProfileManager aggregates
    ↓
Remote sync via SyncManager (eventually consistent)
```

---

## 3. Authentication Subsystem

**Location:** `/biz/service/auth/`  
**Files:** 4 files

### Architecture

| Component | Role |
|-----------|------|
| **AuthService** (interface) | Public contract |
| **AuthServiceSupabaseImpl** | Google OAuth + Supabase session management |
| **AuthState** (sealed class) | Observable auth state: Unauthenticated, Authenticated(user) |

### Operations

- `signInWithGoogleCredential(context, serverClientId)` → Result<Unit>
- `signOut()` → Result<Unit>
- `authState: Flow<AuthState>` for UI observation

**Error Handling:** Result<T> wrapper for safe error propagation

---

## 4. Synchronization Subsystem

**Location:** `/biz/service/sync/`  
**Files:** 3 files

### Contract

```kotlin
interface SyncManager {
    val syncState: Flow<SyncState>  // Observable state
    suspend fun syncUserProfile()    // Async operation
}
```

### Responsibilities

- Two-way sync between local DataStore and Supabase
- Observable `SyncState` (Idle, Syncing, Success, Error)
- Requires authenticated session

---

## 5. Secret Management Subsystem

**Location:** `/biz/service/secret/`  
**Files:** 5 files

### Threat Model

Protects sensitive keys (Supabase URL, keys, Google Client ID) via:

**Native NDK Layer:**
- `NativeSecretBridge` - JNI calls to native C/C++ library
- `NativeSecretProvider` - Loads secrets from compiled native library
- `StaticSecretKey` - Placeholder for fallback

**Obfuscation:**
- Secrets stored in NDK native code (not accessible via reflection)
- Android/Java layer calls native methods to retrieve

### Implementation

```kotlin
interface SecretManager {
    fun getSupabaseUrl(): String
    fun getSupabaseAnonKey(): String
    fun getGoogleServerClientId(): String
}

class SecretManagerImpl : SecretManager {
    override fun getSupabaseUrl() = nativeSecretBridge.getSupabaseUrl()
}
```

---

## 6. Repository Subsystem

**Location:** `/biz/repo/`  
**Files:** 18 files

### Core Repositories

| Repository | Purpose | Implementation |
|------------|---------|-----------------|
| **QuestionRepository** | Fetch questions by difficulty & count | MockQuestionRepository (can swap for real Supabase) |
| **LeaderboardRepository** | Fetch top players + user rank | Supabase queries |
| **LifelineHelper** | Apply lifeline effects (50:50, Audience, AI) | State modifications on `question.options` |
| **AudioManager** | Play/control sound & music | SoundPoolAudioManager (SoundPool + MediaPlayer) |
| **TextContentRepository** | Localized dialog content | LocalTextContentRepositoryImpl |

### Question Data Model

```kotlin
data class QuizData(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctOption: String,
    val difficulty: QuestionDifficulty,
    val category: String,
    val explanation: String? = null
)
```

### Lifeline Pattern

Direct question modification (50:50 removes 2 incorrect options):
```kotlin
// Lifeline helper modifies question in-place
question.options = question.options.filter {
    it == correctOption || Random.nextBoolean()  // Keep correct + random
}
```

---

## 7. Use Case Layer

**Location:** `/biz/usecase/`  
**Files:** 7 files

### Base Abstractions

```kotlin
abstract class UseCase<in Input, out Output> {
    abstract suspend operator fun invoke(input: Input): Output
}

abstract class FlowUseCase<in Input, out Output> {
    abstract fun invoke(input: Input): Flow<Output>
}
```

### Implemented Use Cases

| Use Case | Input | Output |
|----------|-------|--------|
| SignInWithGoogleUseCase | googleToken | Result<Unit> |
| SignOutUseCase | Unit | Result<Unit> |
| ObserveAuthStateUseCase | Unit | Flow<AuthState> |
| ObserveUserProfileUseCase | Unit | Flow<UserProfile> |
| SyncUserProfileUseCase | Unit | Result<Unit> |

### Pattern

Single responsibility: each use case wraps one operation, handles error conversion

---

## 8. Level Configuration Subsystem

**Location:** `/biz/level/`  
**Files:** 3 files

### Money Ladder Config

```kotlin
object MoneyLadderConfig {
    val DEFAULT_LADDER = listOf(
        MoneyLadderLevel(1, 1_000L,      false, EASY),     // Tier 1: Build confidence
        MoneyLadderLevel(5, 20_000L,     true,  EASY),     // Safe Haven 1
        MoneyLadderLevel(10, 400_000L,   true,  MEDIUM),   // Safe Haven 2
        MoneyLadderLevel(15, 1_000_000L, true,  HARD)      // Final Victory
    )
}
```

**Safe Haven Logic:**
- 3 safe havens at levels 5, 10, 15
- Wrong answer at level 6-9 → guaranteed amount = 20,000
- Wrong answer at level 11-14 → guaranteed amount = 400,000
- Wrong answer at level 15 → guaranteed amount = 1,000,000

---

## 9. Notification Subsystem

**Location:** `/biz/notification/`  
**Files:** 4 files

### Components

| Component | Role |
|-----------|------|
| **DailyNotificationScheduler** | WorkManager-based scheduler for 8 PM reminders |
| **DailyQuizWorker** | Periodic worker that fires daily notification |
| **NotificationChannelManager** | Android 8+ notification channels |
| **NotificationPermissionHandler** | POST_NOTIFICATIONS permission flow |

### Implementation

```kotlin
class DailyNotificationScheduler(context: Context) {
    fun scheduleDaily() {
        // Calculate delay to 8 PM
        // Enqueue PeriodicWorkRequest with 1-day repeat
    }
}
```

**Debug Mode:** BuildConfig.NOTIFICATION_INITIAL_DELAY_MS for testing

---

## 10. Utility & Infrastructure

**Location:** `/biz/util/` + `/biz/dispatchers/`  
**Files:** 7 files

### Dispatcher Abstraction

```kotlin
interface QzDispatchers {
    val io: CoroutineDispatcher        // I/O operations
    val main: CoroutineDispatcher      // Main thread updates
}
```

**Purpose:** Testability (swap real dispatchers with test dispatchers)

### Utility Classes

| Util | Purpose |
|------|---------|
| **GameTimer** | 60 FPS epoch-based countdown (pause/resume support) |
| **GameConfig** | Configurable game settings (difficulty, question count) |
| **MoneyCalculator** | Calculate guaranteed/earned amounts |
| **MoneyLadderLevel** | Money ladder tier with safe haven flag |
| **DeviceIdProvider** | Generate unique device ID for analytics |
| **NumberFormatting** | Format large currency values (1.2M, 500K, etc.) |

### GameTimer Architecture

```kotlin
class GameTimer(scope: CoroutineScope) {
    fun start(totalMillis: Long, onTick, onComplete)
    fun pause()   // Extends end time by pause duration
    fun resume()  // Resumes countdown
    fun stop()    // Cancels timer
}
```

**Features:**
- Epoch-based (wall-clock) to prevent drift
- 16ms tick interval for smooth 60 FPS updates
- Thread-safe pause state via AtomicBoolean
- Error resilience: tracks consecutive callback errors, stops after 3 failures

---

## Cross-Cutting Patterns

### 1. Reactive State Management

All major systems expose `Flow<State>` for UI observation:
```
currentSession: Flow<CurrentGameSession>
authState: Flow<AuthState>
userProfile: Flow<UserProfile>
syncState: Flow<SyncState>
```

### 2. Error Handling Strategy

**Approach:** Mixed strategy per layer:
- **Use Cases:** `Result<T>` wrapper (safe propagation)
- **Managers:** `require()` for preconditions, return null for invalid states
- **Repositories:** Exceptions propagate up (caller handles)
- **Utilities:** No error handling (pure functions)

### 3. Dependency Injection

All subsystems registered in Koin:
```kotlin
// In AppModule.kt
single { GameManagerImpl(...) } bind GameManager::class
single { UserProfileManagerImpl(...) } bind UserProfileManager::class
```

### 4. Coroutine Scoping

Operations use injected QzDispatchers:
```kotlin
withContext(dispatchers.io) { /* I/O operation */ }
withContext(dispatchers.main) { /* Update UI */ }
```

---

## File Organization Summary

```
biz/
├── manage/
│   ├── game/           (GameManager, phases, session, overlays, timer)
│   ├── user/           (UserProfile aggregation & stats)
│   └── local/          (DataStore persistence layer)
├── service/
│   ├── auth/           (Google OAuth + Supabase session)
│   ├── user/           (Remote user operations)
│   ├── sync/           (Local ↔ Remote sync coordination)
│   └── secret/         (NDK-protected secret keys)
├── repo/
│   ├── question/       (Questions data source)
│   ├── audio/          (Sound management)
│   ├── leaderboard/    (Rankings)
│   ├── lifeline/       (Lifeline mechanics)
│   └── message/        (Localized content)
├── usecase/            (Clean architecture use cases)
├── level/              (Money ladder, rank configs)
├── notification/       (Scheduled reminders via WorkManager)
├── dispatchers/        (Coroutine dispatcher abstraction)
└── util/               (Timer, config, formatting)
```

---

## Design Highlights

### Strengths

1. **Separation of Concerns:** Each subsystem has single, clear responsibility
2. **Testability:** Interface-based design with DI enables mock injection
3. **Performance Optimization:** 3-StateFlow split reduces recomposition in 60 FPS timer
4. **Type Safety:** Sealed classes for state machines (GamePhase, UIOverlay)
5. **Security:** NDK-obfuscated secrets prevent reverse engineering
6. **Reactive:** Flow-based architecture for responsive UI

### Potential Considerations

1. **State Complexity:** Combined flows add indirection; trace paths carefully
2. **Overlay Queue:** Backward compatibility logic in GameManagerImpl + OverlayController
3. **Lifeline Direct Mutation:** Question options modified in-place (not immutable)
4. **Error Strategy Inconsistency:** Mix of Result<T>, require(), null returns

---

## Key Data Flows

### Game Flow
```
GameRoute.LaunchedEffect
  → GameManager.startGame()
    → loadNewGame() + startGameInternal()
    → timer starts, questions loaded
  → observes currentSession Flow
  → user submits answer
  → AnswerProcessor evaluates
  → GamePhase.Answered → GamePhase.Playing (or GameOver)
```

### Authentication Flow
```
LoginScreen
  → SignInWithGoogleUseCase(token)
  → AuthService.signInWithGoogleCredential()
  → Supabase session created
  → authState Flow updated
  → SyncManager.syncUserProfile()
```

### Sync Flow
```
Post-login or periodic trigger
  → SyncManager.syncUserProfile()
  → UserService.upsertUser() to Supabase
  → LocalDataManager.saveUserProfile() (already done)
  → syncState Flow updated
```

---

## Unresolved Questions

1. What is the fallback mechanism if NDK secret bridge fails to load?
2. How are concurrent GameManager operations (e.g., `submitAnswer()` + `useFiftyFifty()`) serialized?
3. Does LifelineHelper maintain question history for analytics?
4. Is there a circuit breaker for SyncManager failures?
5. How are stale questions handled in QuestionRepository (TTL strategy)?


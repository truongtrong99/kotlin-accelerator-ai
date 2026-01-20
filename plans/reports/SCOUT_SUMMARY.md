# Business Logic Layer Scout - Complete Summary

**Date:** 2026-01-22  
**Scope:** Android Kotlin AI Quiz Application  
**Reports Generated:** 3 comprehensive documents  

---

## Reports Available

1. **scout-260122-1813-business-logic-layer.md** (14 KB)
   - Executive summary of all 10 subsystems
   - Architecture patterns and design decisions
   - Key data flows and cross-cutting patterns
   - Strengths and design considerations
   - Unresolved questions for clarification

2. **scout-260122-1813-file-index.md** (9.9 KB)
   - Complete file organization by subsystem
   - Quick navigation guide (70 files total)
   - Key files by functionality
   - Entry points for tracing flows
   - Performance optimizations and testing hooks

3. **scout-260122-1813-build-config.md** (5.6 KB)
   - Build system configuration
   - Gradle setup and dependencies
   - Build commands and gradle tasks

4. **scout-260122-1813-ui-presentation-layer.md** (25 KB)
   - UI layer architecture (Jetpack Compose)
   - Screen components and navigation
   - ViewModel structure
   - Theme system and design components

---

## Business Logic Layer - 10 Subsystems

### 1. Game Management (15 files, ~1200 LOC)
**Core Responsibility:** Game orchestration, state machine, session management

**Key Classes:**
- `GameManager` (interface) - Public contract
- `GameManagerImpl` - Main orchestrator with 3-StateFlow optimization
- `GamePhase` - State machine: NotStarted → Loaded → Playing → Answered → (GameOver|Victory)
- `CurrentGameSession` - Immutable session combining phase, overlay, and timer
- `AnswerProcessor` - Pure answer validation and money calculation
- `OverlayController` - UI overlay queue management with timer pause/resume
- `GameTimer` - 60 FPS epoch-based countdown timer

**Architecture Highlight:**
3-StateFlow separation for performance:
```
_gamePhase (progression)
_sessionData (questions/lifelines)
_timerData (60fps)
    ↓
currentSession = combine() for backward compatibility
```

### 2. User Management (8 files)
**Core Responsibility:** User profile aggregation, local persistence, remote sync

**Key Classes:**
- `UserProfileManager` - High-level profile interface
- `LocalDataManager` - DataStore persistence abstraction
- `UserService` - Remote Supabase operations
- `UserProfile`, `UserProfileLocal`, `SupabaseUser` - Data models at different layers

**Pattern:** Eventually consistent local-first architecture with async remote sync

### 3. Authentication (4 files)
**Core Responsibility:** Google OAuth, Supabase session management

**Key Classes:**
- `AuthService` - Interface contract
- `AuthServiceSupabaseImpl` - Supabase implementation
- `AuthState` - Sealed states: Unauthenticated, Authenticated

**Error Handling:** Result<T> wrapper for safe propagation

### 4. Synchronization (3 files)
**Core Responsibility:** Local ↔ Remote data sync coordination

**Key Classes:**
- `SyncManager` - Observable sync interface
- `SyncManagerImpl` - Orchestration between local and remote
- `SyncState` - Sealed: Idle, Syncing, Success, Error

### 5. Secret Management (5 files)
**Core Responsibility:** NDK-obfuscated secrets, reverse-engineering prevention

**Security Model:**
- `NativeSecretBridge` - JNI calls to native C/C++
- Secrets stored in compiled NDK library (not accessible via reflection)
- Static fallback for bridge failures

**Protected Secrets:** Supabase URL, Supabase Key, Google Client ID

### 6. Repository (18 files)
**Core Responsibility:** Data sources abstraction

**Repositories:**
- `QuestionRepository` - Questions by difficulty
- `LeaderboardRepository` - Rankings queries
- `AudioManager` - SoundPool + MediaPlayer
- `LifelineHelper` - 50:50, Audience Poll, AI Assistant mechanics
- `TextContentRepository` - Localized dialog content

### 7. Use Cases (7 files)
**Core Responsibility:** Clean architecture use case layer

**Pattern:** Each use case = one operation, error conversion at boundary

**Implemented:**
- SignIn/SignOut (auth)
- Observe auth state (streams)
- Observe/Sync user profile (profile)

### 8. Level Configuration (3 files)
**Core Responsibility:** Game settings and balance

**Key Data:**
- Money Ladder: 15 levels with 3 safe havens (5, 10, 15)
- Safe Haven Amounts: 20K, 400K, 1M VND
- Difficulty progression: Easy → Medium → Hard

### 9. Notification (4 files)
**Core Responsibility:** WorkManager-based scheduled reminders

**Features:**
- Daily notification at 8 PM
- Debug mode support (30-second delay for testing)
- Proper permission handling for Android 13+

### 10. Utilities & Infrastructure (7 files)
**Core Responsibility:** Cross-cutting concerns

**Key Utilities:**
- `QzDispatchers` - Testable coroutine dispatcher abstraction
- `GameTimer` - 60 FPS epoch-based timer with pause/resume
- `MoneyCalculator` - Safe haven and guaranteed amount logic
- `NumberFormatting` - Currency formatting (1.2M, 500K)

---

## Key Architectural Patterns

### 1. Reactive State Management
All major systems expose `Flow<State>`:
```kotlin
GameManager.currentSession: Flow<CurrentGameSession>
AuthService.authState: Flow<AuthState>
UserProfileManager.userProfile: Flow<UserProfile>
```

### 2. Type Safety via Sealed Classes
```kotlin
sealed class GamePhase { NotStarted, Loaded, Playing, Answered, GameOver, Victory }
sealed class AuthState { Unauthenticated, Authenticated(user) }
sealed class UIOverlay { None, MoneyLadder, Explanation, WatchAdPrompt, ... }
```

### 3. Pure Functions
- `AnswerProcessor.processAnswer()` - Deterministic validation
- `MoneyCalculator.*` - Pure calculations
- `NumberFormatting.*` - Pure formatting

### 4. Dependency Injection
All implementations registered in `di/AppModule.kt` via Koin:
```kotlin
single { GameManagerImpl(...) } bind GameManager::class
```

### 5. Mixed Error Handling Strategy
- **Use Cases:** `Result<T>` wrapper
- **Managers:** `require()` preconditions, null for invalid states
- **Repositories:** Exceptions propagate
- **Utils:** No error handling (pure functions)

---

## Performance Optimizations

1. **3-StateFlow Split** - Timer updates don't recompose entire UI
2. **SoundPool** - Pre-loaded audio for instant playback
3. **Epoch-Based Timer** - Wall-clock timing prevents drift
4. **Dispatcher Abstraction** - IO/Main separation for responsive UI

---

## Design Strengths

1. Clear separation of concerns (each subsystem has single responsibility)
2. Interface-based design enables testing and mocking
3. Type-safe sealed classes for state machines
4. Security-first: NDK-obfuscated secrets
5. Reactive architecture for responsive UX
6. Well-optimized for 60 FPS gameplay

---

## Design Considerations

1. **State Complexity:** Combined flows add indirection - trace paths carefully
2. **Overlay Queue Backward Compatibility:** Mixed concerns in GameManagerImpl + OverlayController
3. **Lifeline Direct Mutation:** Question options modified in-place (not immutable)
4. **Error Strategy Inconsistency:** Mix of error handling approaches across layers

---

## File Organization

```
app/src/main/java/com/creative/aiquiz/biz/
├── manage/              (Game, User, Local managers)
├── service/             (Auth, User, Sync, Secret services)
├── repo/                (Questions, Audio, Leaderboard, Lifeline, Message repos)
├── usecase/             (Clean architecture use cases)
├── level/               (Money ladder, rank configs)
├── notification/        (WorkManager scheduling)
├── dispatchers/         (Coroutine dispatcher abstraction)
└── util/                (Timer, config, formatting utilities)
```

**Total:** 70 files | ~4000+ LOC

---

## Entry Points for Developers

### Understanding Game Flow
```
GameRoute.LaunchedEffect
  → GameManager.startGame()
  → AnswerProcessor.processAnswer()
  → OverlayController.showExplanation()
  → GameTimer.start()
```

### Understanding Auth Flow
```
LoginScreen
  → SignInWithGoogleUseCase
  → AuthService.signInWithGoogleCredential()
  → SyncManager.syncUserProfile()
  → LocalDataManager.saveUserProfile()
```

### Understanding Data Persistence
```
Local: DataStore (Protocol Buffer)
         ↓
UserProfileManager (aggregation)
         ↓
Remote: Supabase (eventually consistent)
```

---

## Unresolved Questions

1. What is the fallback mechanism if NDK secret bridge fails to load?
2. How are concurrent GameManager operations (e.g., `submitAnswer()` + `useFiftyFifty()`) serialized?
3. Does LifelineHelper maintain question history for analytics?
4. Is there a circuit breaker for SyncManager failures?
5. How are stale questions handled in QuestionRepository (TTL strategy)?

---

## Next Steps for Implementation

1. **For New Features:** Use the subsystem structure as template
2. **For Debugging:** Trace flows using entry points from file-index
3. **For Testing:** Leverage DI and pure functions (AnswerProcessor, MoneyCalculator)
4. **For Optimization:** Review 3-StateFlow pattern in GameManagerImpl

---

## Report Navigation

- **Start here:** Business Logic Layer Main Report (business-logic-layer.md)
- **Quick lookup:** File Index (file-index.md)
- **Architecture deep-dive:** Individual subsystem sections in main report
- **Implementation reference:** File Index entry points section

---

Generated by Claude Scout  
Architecture version: Clean Architecture + MVVM + Reactive Flows

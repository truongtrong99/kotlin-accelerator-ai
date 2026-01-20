# Business Logic Layer - File Index

**Date:** 2026-01-22  
**Total Files Scanned:** 70 files  
**Total Subsystems:** 10  

---

## Quick Navigation

### By Subsystem

#### 1. Game Management (15 files)
Core game orchestration, state machine, session management, UI overlays, timer

- `/biz/manage/game/GameManager.kt` - Interface contract
- `/biz/manage/game/GameManagerImpl.kt` - Main orchestrator (450 LOC)
- `/biz/manage/game/GamePhase.kt` - Sealed state machine (5 states)
- `/biz/manage/game/CurrentGameSession.kt` - Immutable session data model
- `/biz/manage/game/AnswerProcessor.kt` - Answer validation & money calculation
- `/biz/manage/game/OverlayController.kt` - UI overlay state management
- `/biz/manage/game/OverlayQueueManager.kt` - FIFO queue for overlays
- `/biz/manage/game/UIOverlay.kt` - Sealed overlay types
- `/biz/manage/game/SessionData.kt` - Session state holder
- `/biz/manage/game/TimerData.kt` - Timer tick data
- `/biz/manage/game/GamePhaseTransitions.kt` - State validation rules
- `/biz/manage/game/AnswerRevealState.kt` - Answer reveal animation state
- `/biz/manage/game/MoneyLadderLevel.kt` - Money ladder tier with safe havens
- `/biz/manage/game/AIAssistantData.kt` - AI hint data model
- `/biz/manage/game/QueuedOverlay.kt` - Queued overlay data

#### 2. User Management (8 files)
User profile aggregation, local persistence, remote sync

- `/biz/manage/user/UserProfileManager.kt` - Interface for profile management
- `/biz/manage/user/UserProfileManagerImpl.kt` - Implementation (stats aggregation)
- `/biz/manage/user/UserProfile.kt` - Profile data model
- `/biz/manage/local/LocalDataManager.kt` - Interface for local storage
- `/biz/manage/local/LocalDataStoreManagerImpl.kt` - DataStore persistence impl
- `/biz/manage/local/UserProfileLocal.kt` - Local profile model
- `/biz/manage/local/UserSettingLocal.kt` - Local settings model
- `/biz/service/user/UserService.kt` - Remote user operations interface

#### 3. Authentication (4 files)
Google OAuth, Supabase session management

- `/biz/service/auth/AuthService.kt` - Interface contract
- `/biz/service/auth/AuthServiceSupabaseImpl.kt` - Supabase implementation
- `/biz/service/auth/AuthState.kt` - Sealed auth state (Unauthenticated, Authenticated)

#### 4. Synchronization (3 files)
Local ↔ Remote data sync coordination

- `/biz/service/sync/SyncManager.kt` - Interface contract
- `/biz/service/sync/SyncManagerImpl.kt` - Sync orchestration
- `/biz/service/sync/SyncState.kt` - Sealed sync state

#### 5. Secret Management (5 files)
NDK-obfuscated secrets, reverse-engineering prevention

- `/biz/service/secret/SecretManager.kt` - Interface
- `/biz/service/secret/SecretManagerImpl.kt` - Native bridge implementation
- `/biz/service/secret/NativeSecretBridge.kt` - JNI calls to C/C++ library
- `/biz/service/secret/NativeSecretProvider.kt` - Native secrets loader
- `/biz/service/secret/StaticSecretKey.kt` - Fallback constant keys

#### 6. Repository (18 files)
Data sources: questions, audio, leaderboard, lifelines, localized content

**Question Repository**
- `/biz/repo/question/QuestionRepository.kt` - Interface
- `/biz/repo/question/MockQuestionRepository.kt` - Mock implementation
- `/biz/repo/question/QuizData.kt` - Question data model

**Audio Manager**
- `/biz/repo/audio/AudioManager.kt` - Interface
- `/biz/repo/audio/AudioType.kt` - Sound effect enums
- `/biz/repo/audio/SoundPoolAudioManager.kt` - Implementation

**Leaderboard**
- `/biz/repo/leaderboard/LeaderboardRepository.kt` - Interface
- `/biz/repo/leaderboard/LeaderboardRepositoryImpl.kt` - Supabase impl
- `/biz/repo/leaderboard/LeaderboardEntry.kt` - Entry data model

**Lifeline**
- `/biz/repo/lifeline/Lifeline.kt` - Lifeline type enum
- `/biz/repo/lifeline/LifelineHelper.kt` - Interface for lifeline logic
- `/biz/repo/lifeline/DefaultLifelineHelper.kt` - 50:50, audience poll, AI logic

**Message/Content**
- `/biz/repo/message/TextContentRepository.kt` - Interface
- `/biz/repo/message/LocalTextContentRepositoryImpl.kt` - Localized strings impl
- `/biz/repo/message/data/ConfirmExitGameContent.kt` - Exit dialog content
- `/biz/repo/message/data/ConfirmWalkAwayContent.kt` - Walk away content
- `/biz/repo/message/data/GameEndedContent.kt` - Game over content
- `/biz/repo/message/data/WatchAdContent.kt` - Ad watch prompt content

#### 7. Use Cases (7 files)
Clean architecture use case implementations

**Base Classes**
- `/biz/usecase/base/UseCase.kt` - Abstract suspend use case
- `/biz/usecase/base/FlowUseCase.kt` - Abstract flow-based use case

**Auth Use Cases**
- `/biz/usecase/auth/SignInWithGoogleUseCase.kt` - Google login
- `/biz/usecase/auth/SignOutUseCase.kt` - Logout

**State Observation**
- `/biz/usecase/state/ObserveAuthStateUseCase.kt` - Auth state flow

**Profile Use Cases**
- `/biz/usecase/profile/ObserveUserProfileUseCase.kt` - Profile observation
- `/biz/usecase/profile/SyncUserProfileUseCase.kt` - Manual sync trigger

#### 8. Level Configuration (3 files)
Game settings, money ladder, rank configs

- `/biz/level/LevelConfig.kt` - General level settings
- `/biz/level/MoneyLadderConfig.kt` - Money ladder with safe havens
- `/biz/level/RankConfig.kt` - Ranking system configuration

#### 9. Notification (4 files)
WorkManager-based scheduled notifications

- `/biz/notification/DailyNotificationScheduler.kt` - Schedules at 8 PM
- `/biz/notification/DailyQuizWorker.kt` - WorkManager periodic worker
- `/biz/notification/NotificationChannelManager.kt` - Android notification channels
- `/biz/notification/NotificationPermissionHandler.kt` - Runtime permissions flow

#### 10. Utilities & Infrastructure (7 files)
Dispatcher abstraction, timer, configuration, formatting

**Dispatchers (Testability)**
- `/biz/dispatchers/QzDispatchers.kt` - Interface (io, main)
- `/biz/dispatchers/QzDispatchersImpl.kt` - Concrete implementation

**Core Utilities**
- `/biz/util/GameTimer.kt` - 60 FPS epoch-based countdown (pause/resume)
- `/biz/util/GameConfig.kt` - Configurable game settings
- `/biz/util/MoneyCalculator.kt` - Money calculation logic
- `/biz/util/DeviceIdProvider.kt` - Unique device ID generation
- `/biz/util/NumberFormatting.kt` - Currency formatting (1.2M, etc.)

---

## Key Files by Functionality

### State Management
- `GamePhase.kt` - Game progression states
- `AuthState.kt` - Authentication states
- `SyncState.kt` - Synchronization states
- `CurrentGameSession.kt` - Combined session state

### Business Logic
- `GameManagerImpl.kt` - Main game orchestration
- `AnswerProcessor.kt` - Answer validation & scoring
- `OverlayController.kt` - UI overlay coordination
- `DefaultLifelineHelper.kt` - Lifeline mechanics

### Data Persistence
- `LocalDataStoreManagerImpl.kt` - Local DataStore ops
- `UserServiceSupabaseImpl.kt` - Remote Supabase ops
- `QuestionRepository.kt` - Question data source
- `LeaderboardRepositoryImpl.kt` - Leaderboard queries

### Performance & Infrastructure
- `GameTimer.kt` - 60 FPS timer implementation
- `QzDispatchers.kt` - Coroutine dispatcher abstraction
- `SoundPoolAudioManager.kt` - Audio with low latency
- `DailyNotificationScheduler.kt` - WorkManager scheduling

### Security
- `SecretManagerImpl.kt` - NDK secrets manager
- `NativeSecretBridge.kt` - JNI bridge to native code

---

## Entry Points

### For Game Flow
Start here: `/biz/manage/game/GameManagerImpl.kt`
Then trace: `AnswerProcessor.kt` → `OverlayController.kt` → `GameTimer.kt`

### For Auth Flow
Start here: `/biz/service/auth/AuthServiceSupabaseImpl.kt`
Then trace: `SyncManagerImpl.kt` → `UserService.kt` → `LocalDataStoreManagerImpl.kt`

### For Data Models
- Game: `CurrentGameSession.kt`, `GamePhase.kt`, `UIOverlay.kt`
- User: `UserProfile.kt`, `AppUser.kt`, `SupabaseUser.kt`
- Question: `QuizData.kt`, `LifelineState.kt`

---

## Dependency Flow

```
UI Layer (ViewModels)
    ↓
Use Cases (/usecase)
    ↓
Managers (/manage) + Services (/service)
    ↓
Repositories (/repo)
    ↓
Local Storage (DataStore) + Remote (Supabase)
```

---

## Critical Patterns

### 1. Flow-Based Reactivity
All observable state exposed as `Flow<T>`:
- `GameManager.currentSession: Flow<CurrentGameSession>`
- `AuthService.authState: Flow<AuthState>`
- `UserProfileManager.userProfile: Flow<UserProfile>`

### 2. Sealed Classes for Type Safety
- `GamePhase` - 5 distinct states
- `AuthState` - 2 states (Unauthenticated, Authenticated)
- `SyncState` - 4 states (Idle, Syncing, Success, Error)
- `UIOverlay` - 8+ overlay types

### 3. Pure Functions
- `AnswerProcessor.processAnswer()` - deterministic result
- `MoneyCalculator.*` - pure utility functions
- `NumberFormatting.*` - pure formatting

### 4. Dependency Injection via Koin
All implementations registered in `di/AppModule.kt`:
```
single { GameManagerImpl(...) } bind GameManager::class
single { UserProfileManagerImpl(...) } bind UserProfileManager::class
```

---

## Performance Optimizations

1. **3-StateFlow Separation** in GameManagerImpl
   - `_gamePhase` (rare updates)
   - `_sessionData` (moderate updates)
   - `_timerData` (60 FPS updates)
   - Result: 60 FPS timer doesn't trigger full UI recomposition

2. **SoundPool** for audio
   - Low-latency sound effects
   - Pre-loaded into memory

3. **Epoch-Based Timer**
   - Wall-clock timing prevents drift
   - Handles pause/resume correctly

4. **Dispatcher Abstraction**
   - IO operations on `Dispatchers.IO`
   - UI updates on `Dispatchers.Main`

---

## Testing Hooks

1. **QzDispatchers** - Inject TestDispatchers
2. **Repositories** - MockQuestionRepository for testing
3. **Koin DI** - Easy to override with test doubles
4. **Pure Functions** - AnswerProcessor, MoneyCalculator testable without mocks

---

## File Statistics

| Subsystem | Files | Purpose |
|-----------|-------|---------|
| Game Management | 15 | Core gameplay |
| User Management | 8 | Profile & stats |
| Authentication | 4 | Auth & sessions |
| Synchronization | 3 | Data sync |
| Secrets | 5 | Key protection |
| Repositories | 18 | Data sources |
| Use Cases | 7 | Clean arch layer |
| Level Config | 3 | Game settings |
| Notifications | 4 | Reminders |
| Utilities | 7 | Infrastructure |
| **TOTAL** | **70** | **All business logic** |


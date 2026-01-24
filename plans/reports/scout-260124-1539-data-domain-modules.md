# Data & Domain Modules Architecture Scout Report

**Date:** 2026-01-24  
**Modules Scanned:** Data Layer (33 files, 1466 LOC) + Domain Layer (12 files, 226 LOC)  
**Total Code:** 1692 LOC across 45 files

---

## Executive Summary

The project follows a strict **Clean Architecture** (4-layer) with clear separation between:
- **Data Layer**: Repositories, Services, Local Storage, Remote API clients
- **Domain Layer**: Use Cases, Business Logic, Data Models

The implementation demonstrates mature patterns:
- Dependency Injection via Koin (3-module setup)
- Reactive Flows for state management (StateFlow/SharedFlow)
- Supabase integration for remote persistence
- DataStore for encrypted local preferences
- Result<T> error handling strategy

---

## 1. Package Structure & Organization

### Data Module `/data/src/main/kotlin/com/creative/aiquiz/data/`

```
data/
├── di/
│   └── DataModule.kt                    # Koin DI configuration
├── config/
│   └── LevelConfig.kt                   # Level progression & exp curves
├── supabase/
│   └── SupabaseClientFactory.kt          # Supabase client initialization
├── local/
│   ├── LocalDataManager.kt              # Interface for local persistence
│   ├── LocalDataStoreManagerImpl.kt      # DataStore implementation (110 LOC)
│   ├── UserProfileLocal.kt              # Local profile model (24 LOC)
│   └── UserSettingLocal.kt              # Local settings model (15 LOC)
├── service/
│   ├── auth/
│   │   ├── AuthService.kt               # Interface
│   │   ├── AuthServiceSupabaseImpl.kt    # Google OAuth + Supabase auth (104 LOC)
│   │   └── AuthState.kt                 # Sealed class + data models (14 LOC)
│   ├── user/
│   │   ├── UserService.kt               # Interface for user operations
│   │   ├── UserServiceSupabaseImpl.kt    # Supabase user CRUD (49 LOC)
│   │   ├── AppUser.kt                   # Remote user model + mapper (23 LOC)
│   │   ├── SupabaseUser.kt              # Supabase serializable model
│   │   └── UpsertUserRequest.kt         # User upsert DTO
│   └── sync/
│       ├── SyncManager.kt               # Interface for sync operations
│       ├── SyncManagerImpl.kt            # Profile sync orchestrator (99 LOC)
│       └── SyncState.kt                 # State machine (8 LOC)
└── repo/
    ├── leaderboard/
    │   ├── LeaderboardRepository.kt      # Interface (8 LOC)
    │   ├── LeaderboardRepositoryImpl.kt  # Supabase query (45 LOC)
    │   └── LeaderboardEntry.kt          # Data model (29 LOC)
    ├── question/
    │   ├── QuestionRepository.kt         # Interface (9 LOC)
    │   ├── MockQuestionRepository.kt     # In-memory mock data
    │   └── QuizData.kt                   # Question model
    ├── message/
    │   ├── TextContentRepository.kt      # Interface (14 LOC)
    │   ├── LocalTextContentRepositoryImpl.kt # Hardcoded messages (67 LOC)
    │   └── data/
    │       ├── GameEndedContent.kt
    │       ├── ConfirmExitGameContent.kt
    │       ├── ConfirmWalkAwayContent.kt
    │       └── WatchAdContent.kt
    └── audio/
        ├── AudioManager.kt              # Interface (28 LOC)
        ├── SoundPoolAudioManager.kt     # Android SoundPool impl
        └── AudioType.kt                 # Enum of sound effects
```

### Domain Module `/domain/src/main/kotlin/com/creative/aiquiz/domain/`

```
domain/
├── di/
│   └── DomainModule.kt                  # Koin DI configuration (25 LOC)
├── manage/
│   └── user/
│       ├── UserProfileManager.kt        # Interface (9 LOC)
│       ├── UserProfileManagerImpl.kt     # Profile transformation (35 LOC)
│       └── UserProfile.kt               # Domain model (31 LOC)
├── level/
│   └── RankConfig.kt                    # Rank/Badge definitions (43 LOC)
├── notification/
│   ├── NotificationPermissionChecker.kt # Permission abstraction
│   └── NotificationScheduler.kt         # Scheduling abstraction
└── usecase/
    ├── auth/
    │   ├── SignInWithGoogleUseCase.kt    # (17 LOC)
    │   └── SignOutUseCase.kt             # (16 LOC)
    ├── profile/
    │   ├── ObserveUserProfileUseCase.kt  # (12 LOC)
    │   └── SyncUserProfileUseCase.kt     # (12 LOC)
    └── state/
        └── ObserveAuthStateUseCase.kt    # (16 LOC)
```

---

## 2. Repository Implementations

### A. User Service (Remote)
**File:** `data/service/user/UserServiceSupabaseImpl.kt`

```kotlin
interface UserService {
    suspend fun fetchAppUser(uuid: String): AppUser?
    suspend fun upsertUser(upsertUserRequest: UpsertUserRequest): Result<Unit>
}
```

**Implementation Details:**
- **fetchAppUser()**: Queries `users` table by `auth_uuid`, deserializes to AppUser
- **upsertUser()**: Inserts/updates with conflict resolution on `auth_uuid`
- **Error Handling**: Silent failures with Timber logging (no throw)
- **Threading**: All operations on `dispatchers.io`

**Data Flow:**
```
Supabase REST API
    ↓
Postgrest client (from() decorator)
    ↓
Serialization/Deserialization (kotlinx-serialization)
    ↓
AppUser (domain model)
```

### B. Leaderboard Repository
**File:** `data/repo/leaderboard/LeaderboardRepositoryImpl.kt`

```kotlin
interface LeaderboardRepository {
    suspend fun fetchLeaderboard(limit: Int = 100): List<LeaderboardEntry>
    suspend fun getUserRank(userId: String): LeaderboardEntry?
}
```

**Implementation:**
- Queries directly from `leaderboard` pre-computed view in Supabase
- Supports filtering by userId
- Returns empty list on exception (graceful degradation)

### C. Question Repository (Mock)
**File:** `data/repo/question/MockQuestionRepository.kt`
- In-memory mock data for testing
- Implements filtering by difficulty and exclusion list
- No remote integration (by design for MVP)

### D. Text Content Repository
**File:** `data/repo/message/LocalTextContentRepositoryImpl.kt`
- Hardcoded strings for UI dialogs
- Returns structured DTOs (WatchAdContent, ConfirmExitGameContent, etc.)
- All operations async via dispatchers.io

### E. Audio Manager
**File:** `data/repo/audio/AudioManager.kt` (Interface only)
- Exposes isSoundEnabled and isMusicEnabled as Flows
- Methods: playSoundEffect(), startBackgroundMusic(), pause/resume/release()
- Concrete: SoundPoolAudioManager (Android SoundPool wrapper)

---

## 3. Data Sources & Storage Patterns

### Local Storage (DataStore)
**File:** `data/local/LocalDataStoreManagerImpl.kt`

**Architecture:**
```
Context.dataStore (encrypted preferences)
    ↓ Flows mapping
    ↓
UserProfileLocal (7 fields: name, level, currentExp, etc.)
UserSettingLocal (3 fields: soundEnabled, musicEnabled, notificationEnabled)
```

**Key Features:**
- Reactive Flows for all data (continuous updates)
- Thread-safe via DataStore's internal serialization
- Keys defined as companion objects in data classes
- Atomic transactions via `edit {}` builder

**Persistence Operations:**
- `addGameStats()`: Increments money/questions + level progression (with LevelConfig)
- `saveUserProfile()`: Bulk update
- `clearUserProfile()`: Guest reset to defaults
- `saveUserSetting()`: Preference updates

### Remote Storage (Supabase)
**File:** `data/supabase/SupabaseClientFactory.kt`

**Setup:**
```kotlin
SupabaseClient {
    install(Auth)          // JWT-based auth with Google OAuth
    install(Postgrest)     // REST API to Supabase tables
}
```

**Tables Used:**
1. `users` - User profiles (auth_uuid PK, indexed)
2. `leaderboard` - Pre-computed rank view (denormalized for perf)

**Auth Flow:**
- Google Credential Manager → ID token
- SHA-256 nonce for CSRF protection
- Supabase IDToken provider for authentication

---

## 4. Domain Models & Entities

### Data Layer Models

| Model | Purpose | Fields | Serializable |
|-------|---------|--------|--------------|
| `AppUser` | Remote user (Supabase) | uuid, name, level, exp, stats | Via SupabaseUser |
| `SupabaseUser` | JSON deserializer | @SerialName mapped | ✓ (kotlinx-serialization) |
| `UserProfileLocal` | Local encrypted storage | name, level, exp, stats | Via DataStore keys |
| `UserSettingLocal` | Local preferences | soundEnabled, musicEnabled, notificationEnabled | Via DataStore keys |
| `LeaderboardEntry` | Rank view row | rank, id, name, level, money, games | ✓ (@Serializable) |
| `AuthState` | Sealed auth state | Guest \| Authenticated(AuthUser) | ✗ (Flow only) |
| `AuthUser` | Authenticated user info | uid, email, displayName, photoUrl | ✗ |
| `SyncState` | State machine | Idle \| Syncing \| Success(msg) \| Error(msg) | ✗ |

### Domain Layer Models

| Model | Purpose | Derives From | Fields |
|-------|---------|--------------|--------|
| `UserProfile` | Domain user entity | UserProfileLocal + LevelConfig | name, level, currentExp, **percentage**, **rank**, stats, avatar |
| `Rank` | Enum (13 values) | LevelConfig milestones | displayName, minLevel, maxLevel, colorHex, isMajorMilestone, badgeType |

**Key Transform:**
```kotlin
UserProfileLocal → UserProfile (UserProfileManagerImpl)
  - Calculates percentage = currentExp / expForNextLevel
  - Maps level → Rank enum (fromLevel())
  - Coerces percentage to [0f, 1f]
```

---

## 5. Use Cases & Business Logic

### Domain Layer UseCases

**Auth UseCases:**

1. **SignInWithGoogleUseCase** (17 LOC)
   - Input: Context
   - Output: Result<Unit>
   - Orchestrates: SecretManager (Google Client ID) → AuthService.signInWithGoogleCredential()

2. **SignOutUseCase** (16 LOC)
   - Input: Unit
   - Output: Result<Unit>
   - Calls: AuthService.signOut()

**Profile UseCases:**

3. **ObserveUserProfileUseCase** (12 LOC)
   - Input: Unit
   - Output: Flow<UserProfile>
   - Source: UserProfileManager.userProfile (reactive stream)
   - No side effects; pure flow passthrough

4. **SyncUserProfileUseCase** (12 LOC)
   - Input: Unit
   - Output: Unit (void)
   - Calls: SyncManager.syncUserProfile()
   - One-shot operation (not a flow)

**State UseCases:**

5. **ObserveAuthStateUseCase** (16 LOC)
   - Input: Unit
   - Output: Flow<AuthState>
   - Source: AuthService.authState
   - Base class: FlowUseCase

### Business Logic: Profile Sync (SyncManagerImpl - 99 LOC)

**Algorithm:**
```
1. Check if Syncing already in progress (prevent concurrent syncs)
2. Verify AuthState.Authenticated (early exit if guest)
3. Load local profile from DataStore
4. Fetch remote profile from UserService
5. Merge profiles using mergeProfiles() logic:
   - If no remote: Use local + update name/avatar from AuthUser
   - If no local: Use remote (first sign-in)
   - If both exist: Compare totalMoneyWon
     - If remote > local: Use remote (cloud wins)
     - Else: Use local + update name/avatar from remote
6. Save merged profile locally
7. Upsert merged profile to Supabase
8. Update SyncState (Idle → Syncing → Success/Error)
```

**Error Handling:**
- Catches all exceptions
- Sets SyncState.Error with message
- Logs full sync details via Timber

---

## 6. Supabase Integration Patterns

### A. Authentication Flow
**File:** `AuthServiceSupabaseImpl.kt`

```kotlin
// 1. Get Google credential
CredentialManager.getCredential(GetGoogleIdOption + nonce)

// 2. Extract Google ID Token
GoogleIdTokenCredential.createFrom(result.credential.data).idToken

// 3. Sign into Supabase with ID Token
supabaseClient.auth.signInWith(IDToken) {
    idToken = googleIdToken
    provider = Google
    nonce = rawNonce  // CSRF protection
}

// 4. Observe auth state via Flow
supabaseClient.auth.sessionStatus.map { SessionStatus →
    AuthState.Authenticated | Guest
}
```

### B. CRUD Operations
**Pattern:** Postgrest `from(tableName)` chainable API

```kotlin
// Read
supabaseClient.from("users")
    .select {
        filter { eq("auth_uuid", uuid) }
    }
    .decodeSingleOrNull<SupabaseUser>()

// Upsert (write with conflict resolution)
supabaseClient.from("users").upsert(request) {
    onConflict = "auth_uuid"
}

// Query with limits
supabaseClient.from("leaderboard")
    .select()
    .decodeList<LeaderboardEntry>()
    .take(limit)
```

### C. Secrets Management
**File:** `SupabaseClientFactory.kt`
- Supabase URL & Anon Key loaded via SecretManager
- Keys retrieved from local.properties / BuildConfig
- Factory pattern ensures single client instance

---

## 7. DataStore Usage Patterns

### Local Preferences Implementation

**Data Store Setup (Context.dataStore):**
```kotlin
private val Context.dataStore: DataStore<Preferences> 
    by preferencesDataStore(name = "quiz_local_preferences")
```

**Key Definition Pattern:**
```kotlin
companion object {
    val KEY_USER_NAME = stringPreferencesKey("user_name")
    val KEY_USER_LEVEL = longPreferencesKey("user_level")
    // ... etc
}
```

**Flow Mapping Pattern:**
```kotlin
override val userProfile: Flow<UserProfileLocal>
    get() = context.dataStore.data.map { pref →
        UserProfileLocal(
            name = pref[KEY_USER_NAME] ?: "0XFF",
            level = pref[KEY_USER_LEVEL] ?: 1L,
            // ... with defaults
        )
    }
```

**Write Pattern (Atomic Transactions):**
```kotlin
context.dataStore.edit { preferences →
    preferences[KEY_TOTAL_GAME_PLAYED] = currentGamesPlayed + 1
    // All changes atomic (committed at block end)
}
```

**Special Feature: Level Up Logic**
- Integrated into `addGameStats()` method
- While loop to check level progression milestones
- Uses LevelConfig.getExpRequiredForLevel() for XP curves
- Timber logging for level-up events

---

## 8. Clean Architecture Boundaries

### Dependency Flow

```
UI Layer (ViewModels, Screens)
    ↓ depends on
Domain Layer (UseCases, Managers)
    ↓ depends on
Data Layer (Services, Repositories)
    ↓ depends on
Android Framework (Context, DataStore)
External Services (Supabase, Google)
```

### Interface Segregation

**All data layer subsystems expose interfaces:**
- AuthService (not impl directly)
- UserService (not impl directly)
- SyncManager (not impl directly)
- LeaderboardRepository (not impl directly)
- TextContentRepository (not impl directly)
- AudioManager (not impl directly)
- LocalDataManager (not impl directly)

**All domain layer subsystems expose interfaces:**
- UserProfileManager (not impl directly)

### Dependency Inversion (Koin)

**DataModule** (45 LOC):
```kotlin
single<AuthService> { AuthServiceSupabaseImpl(get(), get()) }
single<UserService> { UserServiceSupabaseImpl(get(), get()) }
single<SyncManager> { SyncManagerImpl(get(), get(), get(), get()) }
// ... each impl injected as interface type
```

**DomainModule** (25 LOC):
```kotlin
factory { SignInWithGoogleUseCase(get(), get()) }
factory { ObserveUserProfileUseCase(get()) }
// ... all use cases constructed on-demand
```

---

## 9. Error Handling Strategies

### Strategy 1: Result<T> Wrapper
Used for operations with meaningful failures:
```kotlin
// AuthService
suspend fun signInWithGoogleCredential(): Result<Unit>  // Success or failure
suspend fun signOut(): Result<Unit>

// UserService
suspend fun upsertUser(): Result<Unit>
```

### Strategy 2: Silent Failures with Logging
Used for read operations with fallback defaults:
```kotlin
// LeaderboardRepository
override suspend fun fetchLeaderboard(): List<LeaderboardEntry> {
    try {
        return supabaseClient.from("leaderboard").select().decodeList()
    } catch (e: Exception) {
        Timber.e(e, "Failed to fetch leaderboard")
        return emptyList()  // Graceful fallback
    }
}

// UserService
override suspend fun fetchAppUser(): AppUser? {
    return runCatching { ... }.getOrElse { null }  // Null on error
}
```

### Strategy 3: Precondition Checks (Domain)
```kotlin
// SyncManagerImpl
if (_syncState.value == SyncState.Syncing) return  // Early exit
if (currentAuthState !is AuthState.Authenticated) return  // Guard clause
```

### Strategy 4: Sealed Classes for State
```kotlin
sealed class AuthState {
    data object Guest : AuthState()
    data class Authenticated(val user: AuthUser) : AuthState()
}

sealed class SyncState {
    data object Idle : SyncState()
    data object Syncing : SyncState()
    data class Success(val message: String) : SyncState()
    data class Error(val message: String) : SyncState()
}
```

---

## 10. Data Flow Patterns

### Authentication Flow Diagram

```
User clicks "Sign In with Google"
    ↓
SignInWithGoogleUseCase(Context)
    ↓ gets Google Client ID from
SecretManager.getStaticSecret()
    ↓ calls
AuthService.signInWithGoogleCredential(context, clientId)
    ↓ 
CredentialManager.getCredential()
    ↓ retrieves (or shows picker)
Google ID Token
    ↓
Supabase.auth.signInWith(IDToken)
    ↓ JWT created, Session stored
SessionStatus emitted
    ↓
AuthState.Authenticated(AuthUser) via Flow
    ↓
ObserveAuthStateUseCase listens
    ↓
UI observes and renders authenticated state
```

### Profile Sync Flow

```
User logs in successfully
    ↓ triggers
SyncUserProfileUseCase()
    ↓
SyncManager.syncUserProfile()
    ↓ checks
AuthService.authState (must be Authenticated)
    ↓ reads
LocalDataManager.userProfile (from DataStore)
    ↓ fetches
UserService.fetchAppUser(uuid) (from Supabase)
    ↓ merges via
mergeProfiles(authUser, local, remote)
    ↓ saves merged locally
LocalDataManager.saveUserProfile()
    ↓ upserts to remote
UserService.upsertUser()
    ↓ updates
_syncState: Idle → Syncing → Success/Error
    ↓
UI observes SyncState changes
```

### Game Stats Update Flow

```
Game ends with winnings
    ↓
GameManager.endGame(moneyWon, questionCount)
    ↓
UserProfileManager.addGameStats(moneyWon, questionCount)
    ↓
LocalDataManager.addGameStats()
    ↓ in atomic edit {} transaction
  1. Increment games_played
  2. Add to total_money_won
  3. Add to total_question_count
  4. Calculate new level from LevelConfig
  5. Emit updated UserProfileLocal via Flow
    ↓
UserProfile domain model recalculated
    ↓
UI renders new level/rank/percentage
```

---

## 11. API Contracts & DTOs

### Request/Response Models

**User Sync Request:**
```kotlin
data class UpsertUserRequest(
    val auth_uuid: String,
    val name: String,
    val avatar_url: String,
    val level: Int,
    val current_exp: Int,
    val total_games_played: Int,
    val total_question_count: Int,
    val total_money_won: Long
)
```

**Leaderboard Entry (Supabase view result):**
```kotlin
@Serializable
data class LeaderboardEntry(
    @SerialName("rank") val rank: Long,
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("avatar_url") val avatarUrl: String?,
    @SerialName("level") val level: Int,
    @SerialName("total_money_won") val totalMoneyWon: Long,
    @SerialName("total_games_played") val totalGamesPlayed: Int
)
```

**UI Content DTOs (Message Repository):**
```kotlin
data class WatchAdContent(title, message, buttonText)
data class ConfirmWalkAwayContent(title, message, slideToConfirmText, ...)
data class ConfirmExitGameContent(title, message, confirmButtonText, ...)
data class GameEndedContent(title, subtitle, playAgainButtonText, ...)
```

---

## 12. Key Configuration Objects

### Level Progression Config
**File:** `data/config/LevelConfig.kt`

```kotlin
BASE_EXP = 30,000 XP
GROWTH_PER_LEVEL = 5,000 XP/level

Milestone Multipliers:
  Level 5  → 1.5x (STUDENT)
  Level 10 → 1.5x (SCHOLAR)
  Level 20 → 3.0x (EXPERT - MAJOR)
  Level 40 → 3.0x (MASTER - MAJOR)
  ...
  Level 100 → 5.0x (MILLIONAIRE MIND)

Formula: baseXp = 30K + (level × 5K)
         expForLevel = baseXp × milestone_multiplier
```

### Rank System
**File:** `domain/level/RankConfig.kt`

```
13 Ranks (1-100 levels):
  Novice (1-4)       - Gray
  Student (5-9)      - Green      [MINOR milestone]
  Scholar (10-14)    - Blue       [MINOR milestone]
  Graduate (15-19)   - Purple     [MINOR milestone]
  Expert (20-29)     - Orange     [MAJOR milestone]
  Professor (30-39)  - Red
  Master (40-49)     - Gold       [MAJOR milestone]
  Grandmaster (50-59) - Silver
  Sage (60-69)       - Green      [MAJOR milestone]
  Oracle (70-79)     - Blue
  Luminary (80-89)   - Light Blue
  Legend (90-99)     - Gold       [MAJOR milestone]
  Millionaire Mind (100) - Gold   [ULTIMATE]
```

Each rank has:
- Display name, color (hex), level range
- Badge type (ULTIMATE, MAJOR, MINOR, NORMAL)

---

## 13. Comparison: Local vs Remote Data

| Aspect | Local (DataStore) | Remote (Supabase) |
|--------|-------------------|-------------------|
| **Scope** | User preferences + profile | Global leaderboard + user profiles |
| **Freshness** | Immediate | Sync required (manual trigger) |
| **Conflict Resolution** | N/A (write-through) | totalMoneyWon comparison |
| **Failure Mode** | All defaults in app | Empty list / null returns |
| **Encryption** | Android KeyStore (automatic) | HTTPS + JWT tokens |
| **Atomicity** | Per-edit {} block | Per-statement |
| **Access** | Flow<T> | Suspend function |

---

## 14. File Statistics

### Data Module Breakdown
| Category | Files | LOC | Notes |
|----------|-------|-----|-------|
| DI Setup | 1 | 45 | DataModule.kt |
| Config | 1 | 57 | LevelConfig.kt |
| Local Storage | 4 | 149 | DataStore + models |
| Auth Service | 3 | 118 | Google OAuth + Supabase |
| User Service | 5 | 95 | CRUD + models + mapper |
| Sync Service | 3 | 107 | Orchestration + state |
| Leaderboard Repo | 3 | 82 | Supabase queries |
| Question Repo | 3 | ~150 | Mock data (estimated) |
| Message Repo | 5 | 81 | Hardcoded strings |
| Audio Repo | 3 | ~80 | Interface + SoundPool impl |
| Supabase Util | 1 | 24 | Client factory |
| **Total** | **32** | **~1466** | |

### Domain Module Breakdown
| Category | Files | LOC | Notes |
|----------|-------|-----|-------|
| DI Setup | 1 | 25 | DomainModule.kt |
| User Management | 3 | 75 | Manager + models |
| Auth UseCases | 2 | 33 | SignIn + SignOut |
| Profile UseCases | 2 | 24 | Observe + Sync |
| State UseCases | 1 | 16 | ObserveAuthState |
| Rank/Level | 1 | 43 | RankConfig enum |
| Notifications | 2 | ~10 | Interfaces only |
| **Total** | **12** | **~226** | |

---

## 15. Architectural Strengths

✅ **Clean Architecture:** Strict 4-layer separation  
✅ **DI Pattern:** Koin removes hard dependencies  
✅ **Reactive Flows:** StateFlow/SharedFlow for state management  
✅ **Type Safety:** Sealed classes for state machines  
✅ **Error Handling:** Result<T> + silent fallbacks appropriately used  
✅ **Interfaces First:** All implementations behind contracts  
✅ **Configuration Abstraction:** LevelConfig centralizes game logic  
✅ **Supabase Integration:** Factory pattern + modern auth (Google OAuth + IDToken)  
✅ **DataStore Security:** Encrypted preferences by default  
✅ **Merge Strategy:** Intelligent cloud sync with local preference fallback  

---

## 16. Architectural Notes & Observations

### A. Sync Merge Strategy
The `mergeProfiles()` algorithm prioritizes:
1. Remote profile if totalMoneyWon is higher (cloud wins on progress)
2. Local profile otherwise (preserves local edits)
3. Always updates name/avatar from authenticated user metadata

This is a **Last-Write-Wins (LWW)** variant optimized for game progression.

### B. Level-Up Integration
Level progression is tightly coupled to `addGameStats()`:
- Each game win triggers potential level-up
- Uses LevelConfig milestone multipliers
- Logs level changes for analytics
- Cascading updates via Flow emission

### C. Supabase Table Design Assumptions
From code inspection:
- `users` table: Has columns `auth_uuid`, `name`, `avatar_url`, `level`, `current_exp`, `total_games_played`, `total_question_count`, `total_money_won`
- `leaderboard` table: Pre-computed view with `rank`, `id`, `name`, `avatar_url`, `level`, `total_money_won`, `total_games_played`

### D. No Offline Queue
- Network failures result in graceful degradation (not retried)
- Sync failures emit Error state but don't queue for retry
- Game progression is local-only; sync is eventual consistency

### E. Google OAuth Security
- Nonce hashing with SHA-256 (CSRF protection)
- ID token validation via Supabase
- No explicit refresh token handling visible

---

## 17. Unresolved Questions

1. **Timestamp Management**: No audit fields (created_at, updated_at) visible. How are conflicts resolved if same user syncs from multiple devices?
2. **Retry Policy**: On network failure, how long before retry? Is it exponential backoff?
3. **Leaderboard Stale Data**: How often is the `leaderboard` view refreshed in Supabase?
4. **Audio Manager Implementation**: SoundPoolAudioManager extends AudioManager but details not scanned (external module?)
5. **Question Data Source**: MockQuestionRepository is hardcoded; is there a remote API planned?
6. **DataStore Backup**: Are encrypted preferences backed up to cloud?

---

## Summary Table

| Layer | Pattern | Implementation | # Files | LOC |
|-------|---------|---|---|---|
| **Data - Local** | DataStore Preferences | LocalDataStoreManagerImpl | 4 | 149 |
| **Data - Remote Auth** | Supabase OAuth | AuthServiceSupabaseImpl | 3 | 118 |
| **Data - Remote CRUD** | Postgrest REST | UserServiceSupabaseImpl | 5 | 95 |
| **Data - Sync** | Merge Algorithm | SyncManagerImpl | 3 | 107 |
| **Data - Repos** | Repository Pattern | Multiple impls | 15+ | 343 |
| **Data - Config** | Config Object | LevelConfig | 1 | 57 |
| **Domain - UseCases** | UseCase<In, Out> | All factory-scoped | 5 | 73 |
| **Domain - Managers** | Manager Interface | UserProfileManagerImpl | 3 | 75 |
| **Domain - Config** | Enum Config | RankConfig | 1 | 43 |
| **Domain - DI** | Koin Module | DomainModule | 1 | 25 |
| | | | **45 total** | **1692 LOC** |


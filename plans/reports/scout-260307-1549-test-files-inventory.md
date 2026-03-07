# Test Files Inventory Scout Report
**Date:** 2026-03-07 | **Time:** 15:49

## Executive Summary

Comprehensive test suite across AI Quiz Android project with **48 test files**, **12,976 lines of test code**, and **714 @Test methods**. Heavy focus on game logic (56% of test LOC) and data layer (19% of test LOC).

## Test Coverage by Module

| Module | Files | Test Methods | LOC | % of Total |
|--------|-------|--------------|-----|-----------|
| feature/game | 11 | 361 | 7,316 | 56.4% |
| data | 16 | 155 | 2,517 | 19.4% |
| domain | 12 | 75 | 994 | 7.7% |
| feature/menu | 1 | 45 | 910 | 7.0% |
| core | 4 | 37 | 537 | 4.1% |
| feature/settings | 1 | 27 | 429 | 3.3% |
| app | 2 | 6 | 162 | 1.3% |
| secrets | 1 | 4 | 62 | 0.5% |
| feature/leaderboard | 0 | 0 | 0 | 0% |
| ui-components | 0 | 0 | 0 | 0% |
| build-logic | 0 | 0 | 0 | 0% |
| **TOTAL** | **48** | **710** | **12,976** | **100%** |

## Test Files by Directory

### app/src/test/ (2 files, 6 @Test)
- `sync/ChargingSyncWorkerTest.kt` (62 LOC, 2 tests)
  - WorkManager integration test
  - Verifies success/retry/error handling
  - Uses MockK relaxed mocks

- `sync/ScheduleChargingSyncUseCaseTest.kt` (102 LOC, 4 tests)
  - Debug vs release mode scheduling
  - Exception handling for WorkManager failures
  - Validates unique periodic work names

### core/src/test/ (4 files, 37 @Test)
- `util/NumberFormattingTest.kt` (52 LOC, 8 tests)
  - Money formatting edge cases
  - Thousand separator validation
  - Deterministic output verification

- `di/FeatureRegistryTest.kt` (226 LOC, 15 tests)
  - Feature module discovery via reflection
  - Logging verification with MockK Timber
  - Handles missing modules gracefully

- `navigation/FeatureNavigationRegistryTest.kt` (248 LOC, 14 tests)
  - Navigation provider discovery
  - ClassNotFoundException handling
  - Deterministic provider loading

- `dispatchers/TestDispatchers.kt` (utility only, no tests)

### data/src/test/ (16 files, 155 @Test)

#### Config & Data Models
- `config/LevelConfigTest.kt` (232 LOC, 19 tests)
  - Experience calculations with milestone multipliers
  - Cumulative exp accumulation
  - Edge cases: overflow, max level

- `repo/audio/AudioTypeTest.kt` (118 LOC, 13 tests)
  - Resource name mapping for 10 sound effects + 2 music tracks
  - Type enumeration validation
  - Uniqueness assertions

#### Repositories
- `repo/leaderboard/LeaderboardRepositoryImplTest.kt` (64 LOC, 1 test)
  - Interface compliance only
  - Notes that Supabase queries require integration tests

- `repo/message/LocalTextContentRepositoryImplTest.kt` (100+ LOC, 5+ tests)
  - Affirmation message randomization
  - Watch ad dialog content consistency
  - Expected message validation

- `repo/question/MockQuestionRepositoryTest.kt` (100+ LOC, 25+ tests)
  - Difficulty-based filtering (EASY, MEDIUM, HARD)
  - Question count bounds checking
  - Exclusion list filtering
  - Randomization validation

#### Services
- `service/auth/AuthServiceSupabaseImplTest.kt` (25 LOC, 1 test)
  - Documentation test explaining why unit tests not feasible
  - Inline extensions prevent MockK mocking
  - Recommends integration testing with real Supabase

- `service/user/UserServiceSupabaseImplTest.kt` (64 LOC, 1 test)
  - Interface compliance only
  - Postgrest operations require integration tests

- `service/ai/AIHintServiceImplTest.kt` (100+ LOC, 8+ tests)
  - Primary provider fallback pattern
  - Availability checks
  - Template parsing validation
  - Error recovery strategies

- `service/ai/provider/GeminiHintProviderTest.kt` (100+ LOC, 6+ tests)
  - Ktor MockEngine for API responses
  - Gemini API response parsing
  - Confidence score extraction

- `service/ai/provider/LocalHintProviderTest.kt` (50 LOC, 4 tests)
  - Fallback hint provider with default messages
  - Confidence range validation (50-70%)
  - No external dependencies

- `service/analytics/FirebaseAnalyticsManagerTest.kt` (40 LOC, 4 tests)
  - Firebase delegation pattern
  - `setUserId` / `setUserProperty` verification
  - Bundle creation not testable on JVM (notes integration tests)

- `service/config/FirebaseRemoteConfigManagerTest.kt` (73 LOC, 7 tests)
  - JSON parsing with fallback defaults
  - Timer duration seconds→ms conversion
  - Feature flag delegation

- `service/sync/SyncManagerImplTest.kt` (100+ LOC, 20+ tests)
  - Sync state flow emissions (Idle, Syncing, Success, Error)
  - User profile merge logic
  - Transaction semantics
  - Turbine for StateFlow testing

#### DataStore & Supabase
- `local/LocalDataStoreManagerImplTest.kt` (92 LOC, 7 tests)
  - Interface compliance
  - Flow property access
  - Method reflection validation
  - Notes: DataStore suspend ops require instrumented tests (real Context)

- `supabase/SupabaseClientFactoryTest.kt` (100+ LOC, 4+ tests)
  - Secret manager delegation
  - URL and API key retrieval
  - Graceful failure handling

- `repo/audio/SoundPoolAudioManagerTest.kt` (355 LOC, 33 tests)
  - Sound/music enable/disable settings flow
  - Settings persistence verification
  - Resource management
  - Edge cases: disabled audio, multiple toggles
  - Notes: SoundPool/MediaPlayer require instrumented tests

### domain/src/test/ (12 files, 75 @Test)

#### Level & Profile Models
- `level/RankTest.kt` (model tests)
- `manage/user/UserProfileTest.kt` (model validation)
- `manage/user/UserProfileManagerImplTest.kt` (profile synchronization)

#### Auth Use Cases (6 files total, ~44 LOC each)
- `usecase/auth/SignInWithEmailUseCaseTest.kt` (44 LOC, ~2 tests)
- `usecase/auth/SignUpWithEmailUseCaseTest.kt` (44 LOC, ~2 tests)
- `usecase/auth/SignInWithGoogleUseCaseTest.kt` (123 LOC, 6+ tests)
- `usecase/auth/SignOutUseCaseTest.kt` (77 LOC, ~4 tests)
- `usecase/auth/ResetPasswordUseCaseTest.kt` (44 LOC, ~2 tests)
- `usecase/auth/UpdatePasswordUseCaseTest.kt` (44 LOC, ~2 tests)

#### Profile & State Use Cases
- `usecase/profile/ObserveUserProfileUseCaseTest.kt`
- `usecase/profile/SyncUserProfileUseCaseTest.kt`
- `usecase/state/ObserveAuthStateUseCaseTest.kt`

### feature/game/src/test/ (11 files, 361 @Test)

#### Core Game Logic (5 files, ~5K LOC)
- `domain/manage/GameManagerImplTest.kt` (1,821 LOC, 80+ tests)
  - Dual FSM state transitions
  - Question loading, answering, walkaway flows
  - Lifeline usage mechanics
  - Money ladder advancement
  - Victory/GameOver terminal states
  - **Largest test file in project**

- `domain/manage/CurrentGameSessionTest.kt` (1,035 LOC, 60+ tests)
  - Game session state initialization
  - Money progression tracking
  - Lifeline availability management
  - Used lifeline enumeration

- `domain/manage/GamePhaseTransitionsTest.kt` (618 LOC, 40+ tests)
  - State machine phase transitions
  - Invalid transition rejection
  - Phase-specific constraints

- `domain/manage/AnswerProcessorTest.kt` (445 LOC, 25+ tests)
  - Answer evaluation logic
  - Correct/incorrect determination
  - Explanation mapping

#### Game Control Systems (2 files, ~1.1K LOC)
- `domain/manage/OverlayControllerTest.kt` (505 LOC, 25+ tests)
  - UI overlay state management
  - Dialog rendering sequence

- `domain/manage/OverlayQueueManagerTest.kt` (598 LOC, 30+ tests)
  - Overlay queue prioritization
  - Sequential dialog presentation

#### Utilities & UI (4 files, ~1.2K LOC)
- `domain/util/GameTimerTest.kt` (timer countdown mechanics)
- `domain/util/MoneyCalculatorTest.kt` (money ladder calculations)
- `screen/GameScreenMapperTest.kt` (FSM → dialog mapping)
- `viewmodel/GameViewModelTest.kt` (910 LOC, 45+ tests)
  - ViewModel state emissions
  - Event handling
  - Turbine StateFlow testing
  - Lifecycle management

- `domain/lifeline/DefaultLifelineHelperTest.kt` (lifeline selection logic)

### feature/menu/src/test/ (1 file, 45 @Test)
- `MenuViewModelTest.kt` (910 LOC, 45 tests)
  - Quiz selection and loading
  - Game initialization
  - Navigation flows
  - Auth state handling
  - Turbine for state verification

### feature/settings/src/test/ (1 file, 27 @Test)
- `SettingViewModelTest.kt` (429 LOC, 27 tests)
  - Settings state management
  - User profile updates
  - Audio preferences
  - Auto-dismiss patterns
  - Error dialog handling

### secrets/src/test/ (1 file, 4 @Test)
- `secrets/SecretManagerImplTest.kt` (62 LOC, 4 tests)
  - Secret provider delegation
  - Enum coverage validation
  - Supabase URL/key retrieval
  - Google OAuth client ID lookup

## Test Patterns & Frameworks

### Primary Framework
- **JUnit 4** (100% of tests)
- `@RunWith(JUnit4::class)` annotations (except secrets module uses default)
- `@Before`/`@After` lifecycle hooks used consistently

### Mocking
- **MockK** (119 references across test suite)
  - `relaxed = true` mocks for lenient behavior
  - `coEvery` / `coVerify` for suspending functions
  - `every` / `verify` for synchronous functions
  - Slot capturing for argument verification
  - `unmockkAll()` in teardown

### Async Testing
- **kotlinx.coroutines.test** (primary)
  - `runTest {}` for suspend function testing
  - `StandardTestDispatcher` / `UnconfinedTestDispatcher`
  - `advanceUntilIdle()` for virtual time advancement

- **Turbine** (app.cash.turbine, used in complex flows)
  - `.test {}` for StateFlow collection
  - `awaitItem()` for event sequence verification
  - `expectMostRecentItem()` for latest value checks
  - `cancelAndIgnoreRemainingEvents()` for cleanup

### Custom Test Utilities
- `TestDispatchers(testScheduler)` in core module
  - Injects test dispatcher into production code
  - Uniform dispatcher interface compliance

### Notable Patterns
1. **Result Inline Class Workaround**: Cannot mock `UseCase<In, Result<Out>>` directly due to MockK inline class limitations. Solution: Use real UseCase instances with mocked service interfaces.

2. **Turbine + WhileSubscribed**: Tests must subscribe (`.test {}`) BEFORE triggering ViewModel actions. If subscription happens after state change, WhileSubscribed stops collecting.

3. **Firebase Bundle Limitation**: Firebase Kotlin extension `logEvent` creates Bundle (Android class). Cannot be unit tested on JVM. Tested via instrumented tests instead.

4. **Supabase Inline Extensions**: AuthService constructor uses inline extensions (`.auth.sessionStatus`). MockK cannot intercept inline properties. Requires integration testing with real Supabase.

## Test Coverage Gaps

### No Tests
- `ui-components` module (55+ reusable composables) — no test files
- `build-logic` module (convention plugins)
- `feature/leaderboard` module
- Any instrumented tests (androidTest) — all unit tests on JVM

### Partial/Limited Coverage
- Firebase services: Only delegation verified (not actual Bundle creation)
- Supabase operations: Only factory/interface compliance (requires integration tests)
- Audio playback: SoundPool/MediaPlayer require instrumented tests
- DataStore operations: Context.filesDir mocking impossible, use instrumented tests
- CompositionUI: No Compose testing framework (no ComposeTestRule tests)

## New Test Patterns Observed

1. **Reflection-based Discovery**: FeatureRegistry reflection tests verify dynamic module loading
2. **Ktor MockEngine**: GeminiHintProviderTest uses `io.ktor.client.engine.mock` for HTTP testing
3. **Slot Capturing**: ScheduleChargingSyncUseCaseTest captures WorkManager call arguments
4. **Relaxed Mocks Everywhere**: 95%+ of tests use `relaxed = true` for lenient mock behavior
5. **Enum Coverage Testing**: SecretManagerImplTest verifies all enum values handled via `.entries` iteration

## Test Statistics Summary

| Metric | Value |
|--------|-------|
| Total Test Files | 48 |
| Total Test Methods | 710 |
| Total Test LOC | 12,976 |
| Avg LOC per Test File | 270 |
| Avg Tests per File | 14.8 |
| Largest Test File | GameManagerImplTest.kt (1,821 LOC) |
| Test Methods per 100 LOC | 5.5 |
| MockK Usage Density | 119 references / 48 files = 2.5 refs/file |
| Turbine Usage Density | 11+ files using Turbine |

## File Organization Quality

✅ **Well-Organized**
- Test structure mirrors source structure (`app/src/test/` → `app/src/main/`)
- Kebab-case test naming (`ChargingSyncWorkerTest.kt`)
- Region comments (`// region`, `// endregion`) organize test groups
- Comprehensive setup/teardown in @Before/@After
- Consistent test naming convention: `subject_when_condition_then_expectation`

⚠️ **Opportunities**
- No shared test utilities/fixtures (BaseViewModelTest, etc.)
- Duplicate mock setup boilerplate across similar tests
- Limited integration tests (all JVM unit tests)
- Game tests could be split (GameManagerImplTest is 1,821 LOC)

## Unresolved Questions

1. **UI Components Testing**: Why no Compose tests for 55+ Qzds* components? Plan to add?
2. **Instrumented Tests**: Are there androidTest/ tests not captured by this scout?
3. **Build-Logic Tests**: Convention plugins defined but untested?
4. **Feature/Leaderboard**: Module exists but has zero tests?
5. **Code Coverage Metrics**: What is actual code coverage %? (SonarQube, Jacoco reports?)

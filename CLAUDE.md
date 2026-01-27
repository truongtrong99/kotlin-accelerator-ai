# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
./gradlew assembleDebug              # Build debug APK
./gradlew installDebug               # Install to device/emulator
./gradlew test                       # Run unit tests
./gradlew testDebugUnitTest          # Run debug unit tests only
./gradlew test --tests "*.UserManagerImplTest"  # Run single test class
./gradlew clean build                # Clean rebuild
```

## Coverage Commands

```bash
# Aggregated coverage (all modules)
./gradlew jacocoTestReportAll        # Combined coverage report
./gradlew jacocoReportAll            # Run all module reports + aggregated

# Per-module coverage
./gradlew :core:jacocoTestReport     # Core module coverage
./gradlew :data:jacocoTestReport     # Data module coverage
./gradlew :domain:jacocoTestReport   # Domain module coverage
./gradlew :feature:game:jacocoTestReport    # Game feature coverage
./gradlew :feature:menu:jacocoTestReport    # Menu feature coverage
./gradlew :feature:settings:jacocoTestReport # Settings feature coverage

# App-specific coverage
./gradlew :app:jacocoTestReport      # App module coverage
./gradlew :app:jacocoBizReport       # Business logic layer only
./gradlew :app:jacocoVerification    # Enforce 65% minimum (app)
```

### Coverage Reports Location

| Report | Path |
|--------|------|
| Aggregated HTML | `build/reports/jacoco/all/html/index.html` |
| Aggregated XML | `build/reports/jacoco/all/jacocoTestReportAll.xml` |
| Module HTML | `{module}/build/reports/jacoco/jacocoTestReport/html/` |
| App biz/ layer | `app/build/reports/jacoco/jacocoBizReport/html/` |

## Architecture Overview

**Stack**: Kotlin 2.3.0, Jetpack Compose 2025.12.01 (BOM), Koin 4.1.1, Supabase 3.2.6
**Pattern**: MVVM + Clean Architecture (4-layer), 100% Compose UI
**SDK**: Min 26, Target/Compile 36, JVM 17

### Layer Structure

```
UI Layer (ui/)           → 5 screens, 12 dialogs, 40+ components
  ↓ Koin DI
ViewModel Layer          → 4 ViewModels with StateFlow/SharedFlow
  ↓
Business Logic (biz/)    → 9 subsystems (Game, User, Auth, Sync, Lifeline, Audio, etc.)
  ↓
Data Layer               → DataStore (local) + Supabase (remote)
```

### Critical Patterns (Different from typical Android)

1. **Route Pattern**: Route composable integrates NavController → ViewModel → Screen. ViewModel created INSIDE Route via `koinViewModel()`, never as parameter.

2. **Non-nullable Session**: Use `CurrentGameSession.empty()` instead of nullable StateFlow. Check `session.isInitialized()` before use.

3. **require() Error Handling**: Use `require()` for preconditions, silent returns for no-op states. No `Result<T>` wrapping.

4. **Two-Phase Game Init**: `loadNewGame()` (MenuViewModel) → navigate → `startGame()` (GameRoute LaunchedEffect). Timer starts on phase 2.

5. **Direct Question Modification**: 50:50 lifeline modifies `question.options` directly, not separate filtered state.

6. **Reactive Timer**: 16ms tick callback updates session state directly via `_currentSession.update {}`.

### Key Files

| Purpose | File |
|---------|------|
| Game orchestration | `biz/manage/game/GameManagerImpl.kt` (~450 lines) |
| State machine | `biz/manage/game/GameState.kt` (10 sealed states) |
| Session model | `biz/manage/game/CurrentGameSession.kt` (with `empty()`) |
| DI setup | `di/AppModule.kt` (3 modules: core, app, viewModel) |
| Entry point | `LauncherActivity.kt` + `App.kt` |
| Supabase client | `biz/network/SupabaseClient.kt` |
| Auth service | `biz/service/auth/AuthService.kt` |
| Sync manager | `biz/service/sync/SyncManager.kt` |

### Package Structure

```
aiquiz/
├── biz/                    # Business logic (49 files)
│   ├── manage/             # Managers (game/, user/, local/)
│   ├── service/            # Services (auth/, sync/)
│   ├── repo/               # Repositories (lifeline/, leaderboard/, audio/, question/)
│   ├── dispatchers/        # QzDispatchers abstraction for testing
│   └── util/               # Timer, Config, DeviceId
├── di/                     # Koin modules (AppModule.kt)
├── ui/                     # Presentation (101 files)
│   ├── launcher/           # Screens: splash/, menu/, game/, setting/, leaderboard/
│   ├── component/          # Qzds* components (button/, avatar/, game/, effect/)
│   ├── navigation/         # NavRoutes.kt, AppNavHost.kt
│   ├── viewmodel/          # All ViewModels
│   └── theme/              # Colors, Dimens, TextTypos
└── test/                   # Unit tests (12 files, 2200+ lines)
```

### Component Naming

- **Qzds prefix**: All custom components use `Qzds*` (Quiz Design System) - `QzdsGameButton`, `QzdsAvatar`, `QzdsAnimatedText`
- **Route suffix**: Screen integration files - `MenuRoute.kt`, `GameRoute.kt`

### Environment Setup

Create `local.properties` with Supabase credentials:
```properties
supabase.url=your_supabase_url
supabase.anon.key=your_anon_key
google.server.clientId=your_google_client_id
```

## Documentation

Detailed docs in `./docs/`:
- `system-architecture.md` - Full technical design
- `code-standards.md` - Conventions and patterns
- `codebase-summary.md` - File organization
- `project-overview-pdr.md` - Requirements

Extended AI agent instructions: `.github/copilot-instructions.md`
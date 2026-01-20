# AI Quiz

A modern Android trivia game inspired by "Ai là triệu phú" (Who Wants to Be a Millionaire?). Built with Kotlin 2.3.0, Jetpack Compose 2025.12.01, Koin 4.1.1, and Supabase 3.2.6 backend for a seamless quiz experience with AI-powered lifelines, leaderboards, and persistent user profiles.

[![Test & Coverage](https://github.com/dan-tech-academy/Millionaire-AI-Quiz/actions/workflows/test.yml/badge.svg)](https://github.com/dan-tech-academy/Millionaire-AI-Quiz/actions/workflows/test.yml)
[![codecov](https://codecov.io/gh/dan-tech-academy/Millionaire-AI-Quiz/branch/master/graph/badge.svg)](https://codecov.io/gh/dan-tech-academy/Millionaire-AI-Quiz)
![Status](https://img.shields.io/badge/status-95%25%20Complete-brightgreen)
![Platform](https://img.shields.io/badge/platform-Android-blue)
![Language](https://img.shields.io/badge/language-Kotlin%202.3.0-purple)
![Compose](https://img.shields.io/badge/ui-Jetpack%20Compose%202025.12.01-brightgreen)
![Koin](https://img.shields.io/badge/DI-Koin%204.1.1-blue)

---

## Features

**Core Gameplay**: 10-state FSM game flow, progressive difficulty (Easy→Medium→Hard), 15-level money ladder, 16ms tick timer (60fps), category-based questions
**Lifelines**: 50:50 (eliminate options), Audience Poll (vote aggregation), AI Assistant (hints + explanations)
**User Features**: Google OAuth auth, persistent profiles (L1-100), game stats, avatar system
**Social**: Global leaderboard, time-based filters (Today/Week/All-Time), player profiles, competitive scoring
**Audio**: Low-latency SFX, looping background music, customizable toggles, persistent settings via DataStore
**Notifications**: Daily quiz reminders via WorkManager (8 PM), question content in notification body, BigTextStyle formatting, permission handling (API 33+)
**Splash Screen**: AndroidX SplashScreen API with cold start optimization, pre-Android 12 centered icon support

---

## Tech Stack

**Core**: Kotlin 2.3.0 | Jetpack Compose 2025.12.01 (BOM) | MVVM + Clean Architecture
**DI**: Koin 4.1.1 | State: StateFlow/SharedFlow | Async: Coroutines 1.10.2
**Navigation**: Compose Navigation 2.9.6 | Storage: DataStore 1.2.0
**Backend**: Supabase 3.2.6 (Auth + Postgrest) | Authentication: Google OAuth (Credential Manager 1.5.0)
**Security**: NDK native library (CMake 4.1.2) with XOR-obfuscated secrets | JNI bridge for secret retrieval
**UI**: Coil 3.3.0 (images), Haze 1.7.1 (effects), Material 3, Timber 5.0.1 (logging)
**Testing**: JUnit 4, MockK 1.14.7, Turbine 1.2.1 | Build: Gradle 8.13.2

**SDK**: Min 26 (Android 8.0) | Target/Compile 36 (Android 15) | JVM 17 | NDK r26

---

## Project Metrics (Jan 20, 2026)

**Codebase**: 228 Kotlin files (113 biz, 113 ui, 40 test) | **Business Logic**: 113 files, 11 subsystems, 14,726 LOC | **UI**: 113 files, 100% Compose, 12,835 LOC | **Tests**: 40 files, 736+ test methods, 11,922 LOC
**Screens**: 5 | **Dialogs**: 12+ | **Components**: 40+ Qzds* | **Resources**: 41 drawables, 9 audio files, 54 strings
**Build**: 95% Complete | **DI Modules**: 6 (core, app, domain, useCase, viewModel, notification) | **State Management**: Dual FSM (GamePhase + UIOverlay) | **Recent**: Daily notifications, splash screen, use case layer, ViewModel tests | **Coverage**: 53.56% baseline (biz/ layer, Jan 2026)

---

## Project Structure

```
app/src/
├── main/java/com/creative/aiquiz/
│   ├── biz/           # Business Logic: 113 files (11 subsystems: game, user, auth, sync, lifeline, audio, question, leaderboard, notification, useCase, plus dispatchers/util) - 14,726 LOC
│   ├── di/            # Koin DI: 6 modules (core, app, domain, useCase, viewModel, notification)
│   ├── ui/            # UI Layer: 113 files (5 screens, 12 dialogs, 40+ components, 100% Compose) - 12,835 LOC
│   ├── LauncherActivity.kt  [App entry point with NavHost setup + SplashScreen]
│   └── App.kt  [Koin initialization - 6 modules]
├── test/              # Unit tests: 40 files, 736+ methods, 11,922 lines
└── res/               # 41 drawables + 9 audio + 54 strings
```

**Key Files**:
- `LauncherActivity.kt` (~40 lines) - App entry point, SplashScreen API setup, NavHost initialization
- `App.kt` - Koin DI initialization (6 modules: core, app, domain, useCase, viewModel, notification)
- `biz/manage/game/GameManagerImpl.kt` (~560 lines) - Core orchestration, 4 StateFlows, Dual FSM
- `biz/manage/game/AnswerProcessor.kt` (119 lines) - Answer validation & reveal logic
- `biz/manage/game/OverlayQueueManager.kt` (~130 lines) - FIFO queue for popups
- `biz/manage/user/LevelConfig.kt` (~150 lines) - 100 levels, XP formula with 5.0× multiplier
- `biz/manage/user/RankConfig.kt` - 13-tier rank system (Novice → Millionaire Mind)
- `ui/launcher/game/GameRoute.kt` - Game screen with Route pattern

---

## Getting Started

**Prerequisites**: Android Studio 2024.1+, JDK 17, Android SDK 36, Device/Emulator (API 26+)

**Setup**:
```bash
git clone https://github.com/your-org/Millionaire-AI-Quiz.git
cd Millionaire-AI-Quiz

# Create local.properties with Supabase credentials
echo "supabase.url=your_url
supabase.anon.key=your_key
google.server.clientId=your_id" > local.properties

# Encode secrets for NDK layer (generates XOR-obfuscated constants)
python3 scripts/encode-secrets.py

# Build & run (CMake compiles NDK library automatically)
./gradlew clean installDebug
```

**NDK Configuration**: Secrets are protected via native NDK library with XOR obfuscation. CMake automatically compiles `app/src/main/cpp/secrets.cpp` during build. No additional setup required beyond `encode-secrets.py`.

**Build Commands**:
```bash
./gradlew assembleDebug              # Debug APK
./gradlew test                       # Unit tests
./gradlew jacocoTestDebugUnitTestReport  # Coverage report
```

---

## Architecture Highlights

**5-Layer MVVM + Clean + NDK**: UI → ViewModel → Business Logic → Data (Local + Remote) + Native Security

**Key Patterns**:
1. **Route Pattern**: NavController → ViewModel (via Koin) → Screen composable
2. **Non-nullable Session**: `CurrentGameSession.empty()` + `isInitialized()` checks
3. **Two-Phase Init**: Phase 1 (Menu) loads game, Phase 2 (GameRoute) starts timer
4. **Dual FSM**: GamePhase (logic) + UIOverlay (presentation) for clean separation
5. **Direct Lifeline Modification**: 50:50 modifies question.options directly
6. **Reactive Timer**: 16ms tick → StateFlow updates (60fps smooth display)
7. **NDK Secret Protection**: JNI bridge to XOR-obfuscated C++ library for API keys
8. **Timber Logging**: Comprehensive debug logging throughout biz layer

---

## Testing

**Coverage**: 40 test files with 736+ test methods across 11,922 lines (53.56% biz/ layer instruction coverage as of Jan 2026)

**Key Test Files**:
- GameManagerImplTest (976 LOC): State machine, lifelines, game flow, 85+ tests
- GameViewModelTest (450+ LOC): ViewModel lifecycle, timer cleanup, state updates
- MenuViewModelTest (566 LOC): UI state, navigation, auth
- SyncManagerImplTest (576 LOC): Data sync, conflict resolution
- UserProfileManagerImplTest (412 LOC): Level calc, XP math, rank logic
- LifelineHelperTest (328 LOC): 50:50, audience poll, AI assistant
- Use Case Tests (2,000+ LOC): SignIn, SignOut, ObserveAuth, SyncProfile
- GameDialogMapperTest (310 LOC): UIOverlay→GameDialog mapping

```bash
./gradlew test                       # Run all unit tests
./gradlew testDebugUnitTest          # Debug unit tests only
./gradlew jacocoBizReport            # biz/ layer coverage report
./gradlew jacocoVerification         # Enforce 80% threshold
```

**CI/CD**: GitHub Actions runs tests on every PR with Codecov integration. PRs require 80% coverage threshold.

---

## Code Standards

**Principles**: YANGI (no premature features), KISS (clarity), DRY (reuse)

**Naming**: Files = PascalCase (GameManager.kt) | Components = Qzds prefix (QzdsGameButton) | Variables = camelCase | Constants = UPPER_SNAKE_CASE

**Error Handling**: `require()` for preconditions, silent returns for no-ops, Timber logging everywhere

**Architecture**: Interface-based design for testability, dependency injection via Koin constructor injection, StateFlow for UI state, SharedFlow for events

---

## Documentation

- [Project Overview & PDR](docs/project-overview-pdr.md) - Vision, requirements, status, XP/badge system
- [System Architecture](docs/system-architecture.md) - Detailed design, layer breakdown, patterns
- [Code Standards](docs/code-standards.md) - Conventions, naming, patterns, error handling
- [Codebase Summary](docs/codebase-summary.md) - File organization, subsystem details
- [Project Roadmap](docs/project-roadmap.md) - Timeline and future plans
- [Design Guidelines](docs/design-guidelines.md) - Compose UI patterns, Qzds components, theme
- [Audio System](docs/AUDIO_SYSTEM.md) - Sound effects, background music, SoundPool integration
- [Deployment Guide](docs/deployment-guide.md) - Build, release, ProGuard configuration
- [CLAUDE.md](CLAUDE.md) - AI development guidelines

---

## Status & Timeline

**Current**: 1.0.0-alpha (95% Complete) - Beta testing ready

**Completed (Master Branch)**:
- Core game engine (10-state FSM), 3 lifelines, 15-level ladder
- Full UI (5 screens, 12 dialogs, 40+ components, 100% Compose)
- Google OAuth via Credential Manager + Supabase Auth
- User profiles, level system (1-100), game stats, XP milestone system with badges
- 13-tier rank system (Novice → Millionaire Mind) with badge types (Normal, Minor, Major, Ultimate)
- Global leaderboard with time-based filters
- Audio system (SFX + background music)
- DataStore persistence + background sync
- Daily quiz notifications via WorkManager (8 PM scheduling, question content in BigTextStyle)
- AndroidX SplashScreen API with cold start optimization
- Comprehensive test suite (24 classes, 350+ methods, 6,800+ LOC)
- Timber logging throughout

**Post-Launch (Planned)**:
- Replace mock questions with real Vietnamese quiz data
- Expand test coverage to 80%+
- Performance profiling & optimization
- Analytics integration
- Additional question categories

**Known Limitations**:
- Mock questions (placeholder), Audio files (placeholder), English-only (i18n ready)

---

## Performance

| Metric | Target | Status |
|--------|--------|--------|
| Startup | < 3s | ✓ |
| Frame Rate | 55-60 fps | ✓ |
| Memory | < 300MB | ✓ |
| Question Load | < 500ms | ✓ |
| Crash-Free | 99.5% | In Progress |

---

**Version**: 1.0.0-alpha | **Last Updated**: Jan 20, 2026 | **Status**: Beta Testing In Progress
Kotlin 2.3.0 • Compose 2025.12.01 • Koin 4.1.1 • Supabase 3.2.6 • WorkManager • 228 files (113 biz, 113 ui, 40 test) • 28,483 LOC • Dual FSM • 11 Subsystems

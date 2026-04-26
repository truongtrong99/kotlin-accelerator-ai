# Kotlin Accelerator

A production-ready Android quiz app ("Who Wants to Be a Millionaire?") built as course material for modern Android development. Study and extend it to master Compose, DRE-KT state management, modular architecture, and more.

![Course](https://img.shields.io/badge/course-Kotlin%20Accelerator-orange)
![Platform](https://img.shields.io/badge/platform-Android-blue)
![Language](https://img.shields.io/badge/language-Kotlin%202.3.0-purple)

---

## What You'll Learn

| Topic | What's Covered |
|-------|----------------|
| **Architecture** | MVVM + Clean Architecture, 10-module design, DRE-KT pure reducer |
| **Jetpack Compose** | 100% Compose UI, Qzds* component library, Material 3, animations |
| **State Management** | StateFlow/SharedFlow, Dual FSM (5 logic + 8 presentation states) |
| **DI** | Koin 4.1.1, multi-module DI, dynamic feature modules, dispatcher injection |
| **Backend** | Supabase (Auth + Postgrest), Google OAuth, Firebase Remote Config |
| **AI** | Gemini 2.0 Flash API, Ktor client, provider pattern, token counting |
| **Testing** | JUnit 4, MockK, Turbine, 610+ test methods, 50 test files |
| **Security** | NDK native secrets, XOR obfuscation, JNI bridge |
| **Audio & Haptics** | 12 MP3 files, SoundPool + MediaPlayer, 14 vibration patterns |

---

## Features

- **DRE-KT game engine** -- GameStateMachine (pure reducer) + 6 SideEffectHandlers (Timer, Feedback, Analytics, Navigation, Overlay, GameStats) + GameAsyncOpExecutor
- **Dual FSM** -- GamePhase (5 states) + GameUiOverlay (8 states)
- **3 lifelines** -- 50:50, Audience Poll, AI Assistant (Gemini 2.0 Flash)
- **Auth** -- Google OAuth + email/password (sign-up, sign-in, forgot password, OTP)
- **Leaderboard** -- Global rankings with time-based filters
- **Paywall** -- Premium subscription UI module
- **Game Statistics** -- History tracking, best score, daily streak with confetti
- **Onboarding** -- 4-step flow (Welcome, Sync, Notification, Ready)
- **Share Results** -- Android share sheet integration
- **Notifications** -- WorkManager scheduling, BigTextStyle
- **Remote Config** -- Firebase-driven Gemini parameters
- **Localization** -- Vietnamese + English (core & game modules)
- **Haptic Feedback** -- 14 distinct vibration patterns
- **Static Analysis** -- Detekt with Compose rules plugin

---

## Tech Stack

| Category | Technologies |
|----------|--------------|
| **Core** | Kotlin 2.3.0, Compose BOM 2026.01.00, Coroutines 1.10.2 |
| **Architecture** | MVVM + Clean, DRE-KT pure reducer, Dynamic Feature Modules, Koin 4.1.1 |
| **Backend** | Supabase 3.3.0, Ktor 3.4.0, Firebase BOM 34.8.0, Credential Manager 1.5.0 |
| **AI** | Gemini 2.0 Flash, Ktor MockEngine for testing |
| **UI** | Material 3, Coil 3.3.0, Haze 1.7.1, Navigation 2.9.6 |
| **Testing** | JUnit 4, MockK 1.14.7, Turbine 1.2.1, JaCoCo 0.8.12 |
| **Build** | Gradle 8.13.2, AGP 9.0.0, CMake 4.1.2 (NDK), Detekt |

**SDK**: Min 26 (Android 8.0) | Target/Compile 36 (Android 15) | JVM 17

---

## Project Structure

```
build-logic/            # Convention plugins (Gradle, JaCoCo, Compose, Detekt)
app/                    # Entry point, WorkManager, navigation host
core/                   # DI, navigation, dispatchers, ScopeQualifier
data/                   # Repositories, Supabase, DataStore, Firebase services
domain/                 # Managers, services, business logic
theme/                  # Material 3 design tokens
ui-components/          # Qzds* reusable Compose components
feature/
  game/                 # DRE-KT FSM, lifelines, dialogs, 6 handlers
  menu/                 # Auth flows, quiz selection, settings, leaderboard
  paywall/              # Premium subscription UI
secrets/                # NDK C++ XOR-obfuscated API keys
docs/                   # System design, code standards, roadmap
scripts/                # Build utilities (encode-secrets.py)
.claude/                # Claude Code skills & agent configs
```

---

## Getting Started

### Prerequisites

- Android Studio 2024.1+, JDK 17, Android SDK 36, Device/Emulator (API 26+)

### Setup

```bash
git clone https://github.com/dan-tech-academy/kotlin-accelerator-ai.git
cd kotlin-accelerator-ai

# Configure credentials (gitignored)
cat > local.properties << EOF
supabase.url=your_supabase_url
supabase.anon.key=your_anon_key
google.server.clientId=your_google_client_id
revenuecat.api.key=your_revenuecat_api_key
premium.gate.enabled=false
EOF

python3 scripts/encode-secrets.py   # Encode secrets for NDK layer
./gradlew clean installDebug        # Build and run
```

### Build Commands

```bash
./gradlew assembleDebug              # Build debug APK
./gradlew test                       # Run all unit tests
./gradlew testDebugUnitTest          # Debug tests only
./gradlew jacocoTestReportAll        # Aggregated coverage
./gradlew :app:jacocoVerification    # 65% minimum enforcement
./gradlew detekt                     # Static analysis
```

### Install Claude Code Skills (Optional)

Repo is private — install via [GitHub CLI](https://cli.github.com/) one-liner:

```bash
gh api repos/dan-tech-academy/kotlin-accelerator-ai/contents/install-skills.sh \
  -H "Accept: application/vnd.github.raw" | bash
```

Installs 12 skills (android-dfm, kotlin-unit-test, compose-screen-scaffolder, etc.) and 10 agents into your project's `.claude/` directory. Use `--dry-run` to preview, `-y` to skip confirmation (auto-applied when piped).

> **Updating:** re-run the same command. Stale skills get removed and a timestamped backup is auto-written to `.claude/.backup-YYYYMMDD-HHMMSS/`. Pass `--no-prune` to keep custom skills you added locally.

> **Prerequisites:**
> - `gh auth login` — authenticate GitHub CLI once
> - Your account must have access to `dan-tech-academy/kotlin-accelerator-ai`

---

## Key Patterns

1. **DRE-KT Pure Reducer** -- GameStateMachine (no I/O) -> ReduceResult -> 6 handlers process effects
2. **Dual FSM** -- GamePhase (logic) + GameUiOverlay (presentation), mapped via GameScreenMapper
3. **Route Pattern** -- Route composable creates ViewModel via `koinViewModel()`, connects NavController -> ViewModel -> Screen
4. **Two-Phase Init** -- `loadNewGame()` (Menu) -> navigate -> `startGame()` (GameRoute)
5. **NDK Secrets** -- JNI bridge to XOR-obfuscated C++ library
6. **QzDispatchers** -- Abstracted dispatchers, never use `Dispatchers.IO` directly
7. **Non-nullable Session** -- `empty()` factory + `isInitialized()` guard

---

## Documentation

| Document | Description |
|----------|-------------|
| [System Architecture](docs/system-architecture.md) | DRE-KT pattern, pure reducer, module interactions |
| [Code Standards](docs/code-standards.md) | Naming conventions, error handling, best practices |
| [Design Guidelines](docs/design-guidelines.md) | Compose patterns, Qzds component library, theming |
| [Codebase Summary](docs/codebase-summary.md) | File organization, subsystem details |
| [Project Overview](docs/project-overview-pdr.md) | Requirements, features, XP/badge system design |
| [Deployment Guide](docs/deployment-guide.md) | Build, release, ProGuard, Play Store prep |
| [Project Roadmap](docs/project-roadmap.md) | Development phases and milestones |

---

## Metrics

| Category | Count |
|----------|-------|
| Gradle Modules | 10 |
| Source Files | ~370 |
| Test Files | 50 |
| Source LOC | ~24K |
| Test LOC | ~10K |
| Test Methods | 610+ |
| Feature Modules | 3 (game, menu, paywall) |
| Side Effect Handlers | 6 + AsyncOpExecutor |
| Audio Files | 12 (1.4 MB) |
| Haptic Patterns | 14 |

---

## Contributing

Maintained by Dan Tech Academy. Open an issue for bugs, submit PRs for improvements, or star the repo if you find it helpful!

## License

This project is for educational purposes. See individual documentation files for specific licensing terms.

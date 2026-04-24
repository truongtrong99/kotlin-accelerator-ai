# Kotlin Accelerator

A comprehensive Android development course material featuring a production-ready quiz app. This repository contains the full knowledge base, reference implementations, and utility tools to boost your productivity as an Android Engineer.

![Course](https://img.shields.io/badge/course-Kotlin%20Accelerator-orange)
![Platform](https://img.shields.io/badge/platform-Android-blue)
![Language](https://img.shields.io/badge/language-Kotlin%202.3.0-purple)

---

## What You'll Learn

This course teaches modern Android development through a real-world project — a trivia game inspired by "Who Wants to Be a Millionaire?". By studying and extending this codebase, you'll master:

| Topic | What's Covered |
|-------|----------------|
| **Architecture** | MVVM + Clean Architecture, 5-layer separation, modular design |
| **Jetpack Compose** | 100% Compose UI, 55+ reusable components, Material 3, animations |
| **State Management** | StateFlow/SharedFlow, Dual FSM pattern, reactive programming |
| **Dependency Injection** | Koin 4.1.1, multi-module DI, dynamic feature modules, dispatcher injection |
| **Backend Integration** | Supabase (Auth + Postgrest), Google OAuth, data sync, Firebase Remote Config |
| **AI Integration** | Gemini 2.0 Flash API, Ktor REST client, provider pattern, token counting |
| **Testing** | JUnit 4, MockK, Turbine, 710+ test methods, 48 test files, ~13K test LOC |
| **Security** | NDK native secrets, XOR obfuscation, JNI bridge, Remote Config-driven secrets |
| **Navigation** | Compose Navigation 2.9.6, type-safe routes, screen transitions, deep linking |
| **Audio** | 10 production MP3 files (1.8MB), SoundPool + MediaPlayer, low-latency playback |
| **Haptics** | 14 vibration patterns, VibratorManager API, throttled feedback, settings toggle |
| **Statistics** | Game history DataStore, daily streaks, best score, win rate, category tracking |
| **Localization** | Vietnamese (vi) + English, 6 modules, 500+ translated strings |
| **Accessibility** | contentDescription on 30+ images, semantic labels, screen reader support |

---

## Course Materials

### 📚 Knowledge Base (`docs/`)

| Document | Description |
|----------|-------------|
| [System Architecture](docs/system-architecture.md) | DRE-KT pattern, pure reducer, 7 handlers, module interactions, data flow |
| [Code Standards](docs/code-standards.md) | Naming conventions, error handling, DRE reducer pattern, best practices |
| [Design Guidelines](docs/design-guidelines.md) | Compose patterns, Qzds component library, theming |
| [Codebase Summary](docs/codebase-summary.md) | File organization, subsystem details, DRE architecture, key classes |
| [Project Overview](docs/project-overview-pdr.md) | Requirements, features, paywall, XP/badge system design |
| [Deployment Guide](docs/deployment-guide.md) | Build, release, ProGuard, Play Store prep |

### 🔧 Utility Tools (`.claude/skills/`)

| Tool | Purpose |
|------|---------|
| `android-dfm` | Create dynamic feature modules with proper DI & navigation setup |
| `android-gradle` | Gradle build automation, dependency management |
| `android-adb` | Device management, logcat analysis, debugging |
| `kotlin-unit-test` | Generate comprehensive unit tests with coverage |
| `strict-kotlin-reviewer` | Code review for architecture, performance, security |

### 📱 Reference App

A fully-featured quiz game demonstrating production patterns:

- **DRE-KT** game engine: GameStateMachine (pure reducer) + 7 SideEffectHandlers (Timer, Feedback, Analytics, Navigation, Overlay, GameStats)
- **Dual FSM** state management: 5 logic states (GamePhase) + 8 presentation states (GameUiOverlay)
- **3 lifelines**: 50:50, Audience Poll, AI Assistant (Gemini 2.0 Flash powered)
- **AI Integration**: Gemini API with provider pattern, fallback hints, token counting, Remote Config-driven parameters
- **Auth system**: Google OAuth + email/password (sign-up, sign-in, forgot password, OTP, update password)
- **User system**: profiles (L1-100), 13-tier ranks, XP milestones
- **Leaderboard**: Global rankings with time-based filters
- **Premium Paywall**: Subscription UI component (NEW) for monetization integration
- **Audio**: 10 production MP3 files (1.8MB), low-latency SFX, background music
- **Notifications**: WorkManager scheduling, BigTextStyle with question preview
- **Remote Config**: Firebase-driven Gemini parameters (model, temperature, tokens, retry logic)
- **Game Statistics**: Game history tracking, best score, daily streak with confetti milestones
- **Category Picker**: Choose quiz topics (Geography, Science, History, etc.) before playing
- **Share Results**: Share game scores via Android share sheet
- **Onboarding**: 4-step onboarding flow following project design language
- **Navigation Transitions**: Slide+fade animations between screens using design tokens
- **Vietnamese Localization**: Full i18n support for 6/6 modules (500+ translations)
- **Accessibility**: contentDescription on 30+ interactive images
- **Haptic Feedback**: 14 distinct vibration patterns (button click, correct/wrong answer, victory, etc.)
- **Static Analysis**: Detekt with warning-only enforcement, Compose rules plugin

---

## Tech Stack

| Category | Technologies |
|----------|--------------|
| **Core** | Kotlin 2.3.0, Jetpack Compose BOM 2025.12.01, Coroutines 1.10.2 |
| **Architecture** | MVVM + Clean, DRE-KT (Pure Reducer + Side Effects), Dynamic Feature Modules, Koin 4.1.1 |
| **Backend** | Supabase 3.2.6, Ktor 3.4.0, Firebase BOM 34.8.0, Credential Manager 1.5.0, AGP 9.0.0 |
| **AI** | Gemini 2.0 Flash, Ktor MockEngine for testing |
| **UI** | Material 3, Coil 3.3.0, Haze 1.7.1, Navigation 2.9.6 |
| **Auth** | Google Credential Manager 1.5.0, Supabase email/password, OTP recovery flow |
| **Testing** | JUnit 4, MockK 1.14.7, Turbine 1.2.1, JaCoCo 0.8.12, Kotlinx Serialization 1.10.0 |
| **Build** | Gradle 8.13.2, AGP 9.0.0, CMake 4.1.2 (NDK), Detekt static analysis |
| **State Management** | dre-kt library (dev.drekt), GameStateMachine (pure reducer), 7 SideEffectHandlers |

**SDK**: Min 26 (Android 8.0) | Target/Compile 36 (Android 15) | JVM 17

---

## Project Structure (Modular)

```
├── build-logic/            # Convention plugins (Gradle, JaCoCo, Compose, Kotlin config, Detekt)
├── app/                    # Entry point, bootstraps all modules, WorkManager sync
├── core/                   # Infrastructure (DI, navigation, dispatchers, ScopeQualifier)
├── data/                   # Repositories, Supabase, DataStore, Firebase services, shared models
├── domain/                 # Managers, services, business logic
├── theme/                  # Material 3 design system
├── ui-components/          # 55+ Qzds* Compose components
├── feature/                # Dynamic feature modules (autonomous DI + routing)
│   ├── game/               # Game FSM (DRE-KT), lifelines, dialogs, 7 handlers (~72 files)
│   ├── menu/               # Quiz selection, auth (Google + email), routing, settings, leaderboard (~55 files)
│   └── paywall/            # Premium subscription UI (6 files, NEW)
├── docs/                   # Documentation (system design, code standards, roadmap)
├── scripts/                # Build utilities (encode-secrets.py)
└── .claude/                # Development agent configurations
```

**Key Metrics** (Apr 19, 2026):
- **12 Gradle modules** | **~300 source files + 48 test files** | **~18K source + ~13K test LOC**
- **3 feature modules** with FeatureModuleInitializer + FeatureNavigationProvider
- **710+ test methods** covering all layers
- **DRE-KT library** (pure reducer GameStateMachine + 7 SideEffectHandlers)
- **10 audio files** (1.8MB) | **55+ Compose components** | **Gemini + Notification Scheduling**
- **Email + Google OAuth** | **Charging sync** | **Convention plugins** | **Detekt static analysis** | **Paywall UI**

---

## Getting Started

### Prerequisites

- Android Studio 2024.1+
- JDK 17
- Android SDK 36
- Device/Emulator (API 26+)

### Setup

```bash
# Clone the repository
git clone https://github.com/dan-tech-academy/kotlin-accelerator-ai.git
cd kotlin-accelerator-ai

# Configure Supabase credentials
cat > local.properties << EOF
supabase.url=your_supabase_url
supabase.anon.key=your_anon_key
google.server.clientId=your_google_client_id
revenuecat.api.key=your_revenuecat_api_key
# Premium gate kill-switch. Default false — premium features (paywall,
# subscription gating, RevenueCat SDK init) hidden entirely. Set true to
# enable premium stack during dev/testing.
premium.gate.enabled=false
EOF

# Encode secrets for NDK layer
python3 scripts/encode-secrets.py

# Build and run
./gradlew clean installDebug
```

### Install Claude Code Skills (Optional)

AI-powered development tools (unit test generation, code review, Compose scaffolding, etc.) can be installed into **any Android/Kotlin project** with a single command:

```bash
curl -fsSL https://raw.githubusercontent.com/dan-tech-academy/kotlin-accelerator-ai/master/install-skills.sh | bash
```

This fetches skills & agents from the repo and installs them into your current project's `.claude/` directory. Options:

```bash
# Preview what will be installed (no changes)
curl -fsSL ... | bash -s -- --dry-run

# Skip confirmation prompt
curl -fsSL ... | bash -s -- -y

# Fetch from a specific branch
curl -fsSL ... | bash -s -- --branch feature/new-skills
```

> **What gets installed:** 12 skills (android-dfm, kotlin-unit-test, strict-kotlin-reviewer, compose-screen-scaffolder, etc.) and 10 agents (compose-developer, gradle-doctor, android-debugger, etc.). Restart Claude Code after install to pick them up.

### Build Commands

```bash
./gradlew assembleDebug                    # Build debug APK
./gradlew test                             # Run all unit tests
./gradlew testDebugUnitTest                # Debug tests only
./gradlew jacocoTestReportAll              # Aggregated coverage (all modules)
./gradlew :app:jacocoVerification          # App module 65% minimum verification
```

---

## Course Modules

### Module 1: Architecture Fundamentals
- Clean Architecture layers and boundaries
- MVVM with StateFlow/SharedFlow
- Dependency injection with Koin

### Module 2: Jetpack Compose Mastery
- Composable patterns and recomposition
- State hoisting and side effects
- Custom component library (Qzds*)

### Module 3: State Machines & Game Logic
- Finite State Machine implementation
- Dual FSM pattern (logic + presentation)
- Reactive timer with 60fps updates

### Module 4: Backend Integration
- Supabase setup and configuration
- Google OAuth with Credential Manager
- Background sync with WorkManager

### Module 5: Testing & Quality
- Unit testing with MockK and Turbine
- Code coverage with JaCoCo
- CI/CD with GitHub Actions

### Module 6: Modularization
- Dynamic feature modules
- Feature-scoped DI
- Navigation between modules

---

## Key Patterns Demonstrated

1. **DRE-KT Pattern**: Pure reducer (GameStateMachine) + async operations (GameAsyncOp) + side effects (GameSideEffect) + 7 handlers
2. **Route Pattern**: NavController → ViewModel → Screen composable
3. **Non-nullable Session**: `empty()` factory + `isInitialized()` checks
4. **Two-Phase Init**: Load (Menu) → Start (GameRoute) separation
5. **Dual FSM**: GamePhase (5 logic states) + GameUiOverlay (8 presentation states)
6. **Direct Modification**: Lifelines modify question state directly
7. **Reactive Timer**: 16ms tick → StateFlow (60fps smooth display)
8. **NDK Secrets**: JNI bridge to XOR-obfuscated C++ library

---

## Metrics

| Category | Count |
|----------|-------|
| **Gradle Modules** | 12 |
| **Source Files** | ~300 |
| **Test Files** | 48 |
| **Source LOC** | ~18K |
| **Test LOC** | ~13K |
| **Test Methods** | 710+ |
| **Compose Components** | 55+ |
| **Feature Modules** | 3 (game, menu, paywall) |
| **Side Effect Handlers** | 7 (TimerSideEffectHandler, FeedbackSideEffectHandler, AnalyticsSideEffectHandler, NavigationSideEffectHandler, OverlaySideEffectHandler, GameStatsSideEffectHandler, GameAsyncOpExecutor) |

---

## Contributing

This is course material maintained by Dan Tech Academy. For questions or improvements:
- Open an issue for bugs or clarifications
- Submit PRs for documentation improvements
- Star the repo if you find it helpful!

---

## License

This project is for educational purposes. See individual documentation files for specific licensing terms.

---

**Kotlin Accelerator** | Dan Tech Academy | April 19, 2026 (DRE-KT Migration + Paywall Feature + 7 Side Effect Handlers + Detekt + 3 Feature Modules)
Kotlin 2.3.0 • Compose BOM 2025.12.01 • Koin 4.1.1 • Supabase 3.2.6 • WorkManager 2.11.0 • DRE-KT • 12-Module Architecture • ~300 Source Files • 710+ Tests

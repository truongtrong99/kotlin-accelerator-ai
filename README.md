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
| [System Architecture](docs/system-architecture.md) | Complete 5-layer architecture breakdown, patterns, data flow |
| [Code Standards](docs/code-standards.md) | Naming conventions, error handling, best practices |
| [Design Guidelines](docs/design-guidelines.md) | Compose patterns, Qzds component library, theming |
| [Codebase Summary](docs/codebase-summary.md) | File organization, subsystem details, key classes |
| [Project Overview](docs/project-overview-pdr.md) | Requirements, features, XP/badge system design |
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

- **Dual FSM** game engine: 6 logic states (GamePhase) + 8 presentation states (UIOverlay)
- **3 lifelines**: 50:50, Audience Poll, AI Assistant (Gemini 2.0 Flash powered)
- **AI Integration**: Gemini API with provider pattern, fallback hints, token counting
- **Auth system**: Google OAuth + email/password (sign-up, sign-in, forgot password, OTP, update password)
- **User system**: profiles (L1-100), 13-tier ranks, XP milestones
- **Leaderboard**: Global rankings with time-based filters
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

---

## Tech Stack

| Category | Technologies |
|----------|--------------|
| **Core** | Kotlin 2.3.0, Jetpack Compose BOM 2026.01.00, Coroutines 1.10.2 |
| **Architecture** | MVVM + Clean, Dynamic Feature Modules, Koin 4.1.1 |
| **Backend** | Supabase 3.3.0, Ktor 3.4.0, Firebase BOM 34.8.0, Credential Manager 1.5.0, AGP 9.0.0 |
| **AI** | Gemini 2.0 Flash, Ktor MockEngine for testing |
| **UI** | Material 3, Coil 3.3.0, Haze 1.7.1, Navigation 2.9.6 |
| **Auth** | Google Credential Manager 1.5.0, Supabase email/password, OTP recovery flow |
| **Testing** | JUnit 4, MockK 1.14.7, Turbine 1.2.1, JaCoCo 0.8.12, Kotlinx Serialization 1.10.0 |
| **Build** | Gradle 8.13.2, AGP 9.0.0, CMake 4.1.2 (NDK) |

**SDK**: Min 26 (Android 8.0) | Target/Compile 36 (Android 15) | JVM 17

---

## Project Structure (Modular)

```
├── build-logic/            # Convention plugins (Gradle, JaCoCo, Compose, Kotlin config)
├── app/                    # Entry point, bootstraps all modules, WorkManager sync
├── core/                   # Infrastructure (DI, navigation, dispatchers, ScopeQualifier)
├── data/                   # Repositories, Supabase, DataStore, Firebase services
├── domain/                 # Managers, services, business logic
├── theme/                  # Material 3 design system
├── ui-components/          # 55+ Qzds* Compose components
├── feature/                # Dynamic feature modules (autonomous DI + routing)
│   ├── game/               # Game FSM, lifelines, dialogs (~68 files)
│   ├── menu/               # Quiz selection, auth (Google + email), routing (10 files)
│   ├── settings/           # Preferences, permissions (10 files)
│   └── leaderboard/        # Rankings display (5 files)
├── docs/                   # Documentation (system design, code standards, roadmap)
├── scripts/                # Build utilities (encode-secrets.py)
└── .claude/                # Development agent configurations
```

**Key Metrics** (Mar 7, 2026):
- **12 Gradle modules** | **292 source files + 48 test files** | **~17.6K source + ~13K test LOC**
- **4 feature modules** with FeatureModuleInitializer + FeatureNavigationProvider
- **710+ test methods** covering all layers
- **10 audio files** (1.8MB) | **55+ Compose components** | **Gemini + Notification Scheduling**
- **Email + Google OAuth** | **Charging sync** with network connectivity checks | **Convention plugins for build configuration**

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

1. **Route Pattern**: NavController → ViewModel → Screen composable
2. **Non-nullable Session**: `empty()` factory + `isInitialized()` checks
3. **Two-Phase Init**: Load (Menu) → Start (GameRoute) separation
4. **Dual FSM**: GamePhase (logic) + UIOverlay (presentation)
5. **Direct Modification**: Lifelines modify question state directly
6. **Reactive Timer**: 16ms tick → StateFlow (60fps smooth display)
7. **NDK Secrets**: JNI bridge to XOR-obfuscated C++ library

---

## Metrics

| Category | Count |
|----------|-------|
| **Gradle Modules** | 12 |
| **Source Files** | 292 |
| **Test Files** | 48 |
| **Source LOC** | ~17.6K |
| **Test LOC** | ~13K |
| **Test Methods** | 710+ |
| **Compose Components** | 55+ |
| **Feature Modules** | 4 (with FeatureModuleInitializer pattern) |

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

**Kotlin Accelerator** | Dan Tech Academy | March 7, 2026 (Build Logic Convention Plugins + Email Auth + Gemini + Audio + Notification Scheduling)
Kotlin 2.3.0 • Compose BOM 2026.01.00 • Koin 4.1.1 • Supabase 3.3.0 • WorkManager 2.11.0 • 12-Module Architecture • 292+48 Files

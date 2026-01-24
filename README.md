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
| **Jetpack Compose** | 100% Compose UI, 40+ reusable components, Material 3, animations |
| **State Management** | StateFlow/SharedFlow, Dual FSM pattern, reactive programming |
| **Dependency Injection** | Koin 4.1.1, multi-module DI, dynamic feature modules |
| **Backend Integration** | Supabase (Auth + Postgrest), Google OAuth, data sync |
| **Testing** | JUnit 4, MockK, Turbine, 700+ test methods, CI/CD integration |
| **Security** | NDK native secrets, XOR obfuscation, JNI bridge |
| **Navigation** | Compose Navigation 2.9.6, type-safe routes, deep linking |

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

- **10-state FSM** game engine with progressive difficulty
- **3 lifelines**: 50:50, Audience Poll, AI Assistant
- **User system**: Google OAuth, profiles (L1-100), 13-tier ranks
- **Leaderboard**: Global rankings with time-based filters
- **Audio**: Low-latency SFX, background music, DataStore settings
- **Notifications**: WorkManager scheduling, BigTextStyle formatting

---

## Tech Stack

| Category | Technologies |
|----------|--------------|
| **Core** | Kotlin 2.3.0, Jetpack Compose 2025.12.01 (BOM), Coroutines 1.10.2 |
| **Architecture** | MVVM + Clean, Dynamic Feature Modules, Koin 4.1.1 |
| **Backend** | Supabase 3.2.6, Ktor, Credential Manager 1.5.0 |
| **UI** | Material 3, Coil 3.3.0, Haze 1.7.1, Navigation 2.9.6 |
| **Testing** | JUnit 4, MockK 1.14.7, Turbine 1.2.1, JaCoCo |
| **Build** | Gradle 8.13.2, AGP 9.0.0, CMake 4.1.2 (NDK) |

**SDK**: Min 26 (Android 8.0) | Target/Compile 36 (Android 15) | JVM 17

---

## Project Structure (Modular)

```
├── app/                    # Entry point, bootstraps all modules
├── core/                   # Infrastructure (DI, navigation, dispatchers)
├── data/                   # Repositories, Supabase, DataStore
├── domain/                 # Managers, services, business logic
├── theme/                  # Material 3 design system
├── ui-components/          # 40+ Qzds* Compose components
├── feature/                # Dynamic feature modules (autonomous DI + routing)
│   ├── game/               # Game FSM, lifelines, dialogs (49 files, 3,200 LOC)
│   ├── menu/               # Quiz selection, auth, routing (9 files, 480 LOC)
│   ├── settings/           # Preferences, permissions (9 files, 520 LOC)
│   └── leaderboard/        # Rankings display (5 files, 180 LOC)
├── docs/                   # Documentation (system design, code standards, roadmap)
├── scripts/                # Build utilities (encode-secrets.py)
└── .claude/                # Development agent configurations
```

**Key Metrics**:
- **8 Gradle modules** | **210 Kotlin files** | **15,000+ LOC**
- **4 feature modules** with FeatureModuleInitializer + FeatureNavigationProvider
- **40+ Qzds components** in ui-components module
- **736+ test methods** across 12+ test files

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
git clone https://github.com/dan-tech-academy/kotlin-accelerator-ai-quiz.git
cd kotlin-accelerator-ai-quiz

# Configure Supabase credentials
cat > local.properties << EOF
supabase.url=your_supabase_url
supabase.anon.key=your_anon_key
google.server.clientId=your_google_client_id
EOF

# Encode secrets for NDK layer
python3 scripts/encode-secrets.py

# Build and run
./gradlew clean installDebug
```

### Build Commands

```bash
./gradlew assembleDebug              # Build debug APK
./gradlew test                       # Run all unit tests
./gradlew testDebugUnitTest          # Debug tests only
./gradlew jacocoTestDebugUnitTestReport  # Coverage report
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
| **Gradle Modules** | 8 |
| **Kotlin Files** | ~210 |
| **Total LOC** | 15,000+ |
| **Test Methods** | 736+ |
| **Compose Components** | 40+ |
| **Feature Modules** | 4 (with FeatureModuleInitializer pattern) |
| **Feature Files** | 72+ across game, menu, settings, leaderboard |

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

**Kotlin Accelerator** | Dan Tech Academy | Jan 24, 2026 (Post-Modularization)
Kotlin 2.3.0 • Compose 2025.12.01 • Koin 4.1.1 • Supabase 3.2.6 • 8-Module Architecture

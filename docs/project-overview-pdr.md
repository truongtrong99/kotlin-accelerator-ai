# AI Quiz - Project Overview & Product Development Requirements

**Date**: April 19, 2026 (DRE-KT Migration + Paywall Feature + 7 Side Effect Handlers + Detekt)
**Project Status**: 100% Feature Complete - DRE-KT pure reducer pattern, paywall UI, 7 handlers, static analysis, production-ready
**Version**: 1.0.0-beta
**Target Audience**: Android users (Min API 26, Target/Compile API 36, Min Android 8.0)
**Current Branch**: feature-improve-game-view-model (~300 source files, 48 test files, DRE-KT)
**Codebase Metrics**: 12 modules, ~300 source + 48 test files, ~18K source + ~13K test LOC | Feature modules: 3 (game, menu, paywall) | Components: 55+ | Audio files: 10 (1.8MB)

---

## 1. Project Overview

### 1.1 Project Purpose

AI Quiz is a mobile trivia game for Android devices inspired by the television format "Ai là triệu phú" (Who Wants to Be a Millionaire?). Players answer progressively difficult questions, win virtual currency, use strategic lifelines (50:50, Audience Poll, AI Assistant), navigate a 15-level money ladder, and compete on a global leaderboard. Built with Kotlin 2.3.0, Jetpack Compose 2025.12.01, Koin 4.1.1 DI, dre-kt state management library, and Supabase 3.2.6 backend. Premium monetization via integrated paywall.

### 1.2 Vision Statement

Deliver an engaging, AI-assisted trivia experience that maintains competitive integrity through strategic lifeline mechanics, fair difficulty scaling, and seamless social competition. Players should feel empowered by AI hints while maintaining challenge through limited lifeline usage.

### 1.3 Target Audience

- **Primary**: Vietnamese-speaking Android users aged 16-55, quiz enthusiasts
- **Secondary**: Players interested in AI-assisted gameplay, competitive trivia
- **Geographic**: Asia-Pacific region (Vietnam focus), expanding globally
- **Device**: Min API 26 (Android 8.0+), 55-60 fps Compose UI target

### 1.4 Technical Architecture

- **Modular Architecture**: 12 Gradle modules with clear separation of concerns
- **DRE-KT State Management**: Pure reducer (GameStateMachine) + 7 side effect handlers + async operations
- **Dynamic Feature Loading**: FeatureRegistry for runtime feature discovery (game, menu, paywall)
- **Dual FSM**: GamePhase (5 logic states) + GameUiOverlay (8 presentation states) decoupling
- **Route Pattern**: Integration layer for NavController-ViewModel-Screen coordination
- **100% Compose UI**: 5 screens, 10+ dialogs, 55+ Qzds* components
- **Multi-Module DI**: Koin 4.1.1 with feature-scoped dependency injection
- **Reactive Timer**: 16ms tick (60fps), StateFlow-based state management
- **Cross-Module Navigation**: FeatureNavigationRegistry for decoupled routing
- **Remote Config-Driven AI**: Firebase Remote Config dynamically configures Gemini parameters (model, temperature, tokens, base_url)
- **Static Analysis**: Detekt with warning-only enforcement, Compose rules plugin
- **Premium Paywall**: UI component for subscription monetization

---

## 2. Architectural Overview

### 2.0 Module Breakdown

| Module | Files | Responsibility |
|--------|-------|----------------|
| **build-logic** | - | Convention plugins (Android, Compose, JaCoCo, Kotlin, Detekt) |
| **app** | 19 | Entry point, DI bootstrap, feature discovery, WorkManager |
| **core** | 17 | Infrastructure (DI, navigation, dispatchers, ScopeQualifier) |
| **data** | 72 | Repositories, Supabase client, DataStore, Firebase (Analytics, Remote Config), shared models |
| **domain** | 30 | Business logic, use cases (incl. 5 email auth + AuthErrorMapper) |
| **theme** | 5 | Material 3 design system |
| **ui-components** | 58 | 55+ Qzds* reusable components (buttons, avatars, cards, auth UI, etc) |
| **feature/game** | ~72 | Game FSM (DRE-KT GameStateMachine + 7 handlers), lifelines, dialogs, tests |
| **feature/menu** | ~55 | Quiz selection, auth (Google + email), navigation, Settings + Leaderboard subpackages |
| **feature/paywall** | 6 | Premium subscription UI, monetization integration (NEW) |
| **secrets** | - | NDK C++ XOR-obfuscated API keys (optional) |

---

## 3. Product Requirements Document (PDR)

### 3.1 Functional Requirements

#### FR-1: Quiz Game Engine (Status: ✅ Complete)
- **Requirement**: Implement complete game flow with 10-state FSM
- **States**: NotStarted, Loaded, Playing, ShowMoneyLadder, UserAnswered (Pending→Resulted), ExplainCorrectAnswer, ExplainWrongAnswer, ConfirmWalkAway, ConfirmExitGame, WatchAdToContinue, Victory, GameOver
- **Implementation**: `GameManagerImpl.kt` (450 lines) + `GameState.kt` sealed class
- **Acceptance Criteria** (Met):
  - ✅ Game initializes without errors
  - ✅ Timer countdown operates accurately (16ms tick, 60fps display)
  - ✅ Questions load sequentially (5 easy, 5 medium, 5 hard)
  - ✅ User answers recorded with delay reveal animation
  - ✅ State transitions prevent invalid operations via sealed class
  - ✅ Timber logging on all state changes

#### FR-2: Lifeline System (Status: ✅ Complete)
- **Requirement**: Implement three distinct lifeline mechanics
- **Implementation**: `DefaultLifelineHelper.kt` + `LifelineHelper.kt` interface
- **Acceptance Criteria** (Met):
  - ✅ 50:50: Eliminates 2 wrong answers, modifies question.options directly
  - ✅ Audience Poll: Generates difficulty-based vote percentages (EASY 60-80%, MEDIUM 40-65%, HARD 25-55%)
  - ✅ AI Assistant: Provides correct answer + hint text with 69-100% confidence
  - ✅ Each lifeline available once per game
  - ✅ Used lifelines visually disabled
  - ✅ Lifeline state persists via CurrentGameSession

#### FR-3: Money Ladder (Status: ✅ Complete)
- **Requirement**: Visual money ladder with current level highlighting
- **Implementation**: `MoneyLadderConfig.kt` (15 levels) + `GameMoneyAmount` component
- **Acceptance Criteria** (Met):
  - ✅ 15 ladder levels displayed correctly with prize amounts
  - ✅ Safe haven levels at positions 5, 10, 15 clearly marked
  - ✅ Current level highlighted dynamically
  - ✅ Prize amounts accurate per level config
  - ✅ Ladder scrolls to current position in MoneyLadderDialog

#### FR-4: User Authentication (Status: ✅ Complete)
- **Requirement**: Google OAuth + Email/Password authentication with Supabase backend
- **Implementation**: `AuthServiceSupabaseImpl.kt` + Credential Manager 1.5.0 + 5 email auth use cases + AuthErrorMapper
- **Acceptance Criteria** (Met):
  - ✅ Login via Google credential manager (no external browser)
  - ✅ Supabase OAuth session established via IDToken
  - ✅ User profile (uid, email, name, photo) extracted from JWT
  - ✅ Session persists via Supabase session management
  - ✅ Guest mode available for unauthenticated play
  - ✅ Email/password sign-in and sign-up
  - ✅ Forgot password via OTP email flow (ResetPassword → VerifyOtp → UpdatePassword)
  - ✅ AuthErrorMapper maps Supabase errors to user-friendly strings
  - ✅ `AuthUser.hasEmailProvider` distinguishes email vs Google accounts
  - ✅ Update Password accessible from menu sign-out dialog (email users only)

#### FR-5: Data Persistence
- **Requirement**: Local and remote data synchronization
- **Acceptance Criteria**:
  - User profile persisted locally via DataStore
  - Sync manager handles conflicts
  - Device ID tracked for sync
  - Timestamp tracking accurate
  - Offline play supported with sync on reconnect

#### FR-6: Audio System (Status: ✅ Complete, Feb 2026)
- **Requirement**: Sound effects and background music
- **Implementation**: SoundPool + MediaPlayer with 10 production MP3 files (1.8MB)
- **Acceptance Criteria** (Met):
  - ✅ 10 production audio files loaded and playable
  - ✅ Sound toggle disables effects
  - ✅ Music toggle disables background music
  - ✅ No audio playback errors in testing
  - ✅ Low-latency playback (< 50ms SoundPool)

#### FR-7: Settings & Preferences
- **Requirement**: User preferences management
- **Acceptance Criteria**:
  - Sound toggle persists
  - Music toggle persists
  - Difficulty preferences configurable
  - Settings sync with Supabase
  - Reset to defaults option available

#### FR-8: XP Milestone System with Badges (Status: ✅ Complete)
- **Requirement**: Level progression with milestone-based XP multipliers and visual badges
- **Implementation**: `LevelConfig.kt` (XP formula), `RankConfig.kt` (13 ranks), `BadgeType` enum
- **Acceptance Criteria** (Met):
  - ✅ 13-tier rank system (Novice → Millionaire Mind, levels 1-100)
  - ✅ Milestone-based XP multipliers (1.5× to 5.0× at levels 5,10,15,20,30,40,50,60,70,80,90,100)
  - ✅ Major milestones at levels 20,40,60,90,100 with 3.0-5.0× multipliers
  - ✅ Badge types: NORMAL (gray), MINOR (silver), MAJOR (gold), ULTIMATE (animated)
  - ✅ Progress bar with milestone color feedback (orange when approaching, gold at milestone)
  - ✅ Level 1→2 achievable in 1 game (~35K XP), Level 99→100 requires ~2.625M XP

#### FR-9: Daily Quiz Notifications (Status: ✅ Complete, Jan 8-13)
- **Requirement**: Daily quiz reminder notifications at 8 PM with question content
- **Implementation**: `DailyQuizWorker.kt` (CoroutineWorker), `DailyNotificationScheduler.kt`, `NotificationChannelManager.kt`, `NotificationPermissionHandler.kt`, `NotificationModule` (Koin)
- **Acceptance Criteria** (Met):
  - ✅ WorkManager-based periodic task (24-hour interval, 8 PM target)
  - ✅ Question content displayed in BigTextStyle format (title + options A-D)
  - ✅ Notification permission handling (API 33+ runtime request)
  - ✅ Click intent opens LauncherActivity with FLAG_ACTIVITY_NEW_TASK
  - ✅ Random question selection by difficulty (Easy/Medium/Hard rotation)
  - ✅ Graceful handling when permission denied (silent no-op)
  - ✅ Scheduled on app pause, cancelled on app resume (debug: 5s delay for testing)

#### FR-10: WorkManager Charging Sync (Status: ✅ Complete, Mar 1)
- **Requirement**: Automatic data sync when device charges with network connectivity
- **Implementation**: `ChargingSyncWorker.kt` (CoroutineWorker), `ScheduleChargingSyncUseCase.kt`, periodic 24h + network constraint
- **Acceptance Criteria** (Met):
  - ✅ WorkManager periodic sync (24-hour interval) when charging detected
  - ✅ Network connectivity check before sync attempt
  - ✅ Fallback: Single immediate sync in debug mode for testing
  - ✅ Scheduled from App.onCreate() via ScheduleChargingSyncUseCase
  - ✅ Unit tests verify schedule and network checks
  - ✅ Silent graceful degradation if Supabase unavailable

#### FR-11: Use Case Layer (Status: ✅ Complete, Jan 5)
- **Requirement**: Standardized use case abstraction for business logic operations
- **Implementation**: `UseCase<Input, Output>` base class, `FlowUseCase`, 4 concrete use cases (SignInUseCase, SignOutUseCase, ObserveAuthUseCase, SyncProfileUseCase)
- **Acceptance Criteria** (Met):
  - ✅ Use case interface with Input/Output types
  - ✅ FlowUseCase for reactive operations
  - ✅ Dependency injection via Koin useCaseModule
  - ✅ Consistent error handling pattern
  - ✅ 100+ test cases for use case coverage

#### FR-12: Firebase Remote Config Integration (Status: ✅ Complete, Feb 6)
- **Requirement**: Externalize Gemini and game configuration to Firebase Remote Config for server-side tuning
- **Implementation**: `RemoteConfigManager` interface, `FirebaseRemoteConfigManager`, 13 config keys, `remote_config_defaults.xml`
- **Acceptance Criteria** (Met):
  - ✅ Remote Config keys defined for feature flags (3), game config (3), Gemini config (6), app config (2)
  - ✅ GeminiHintProvider fetches configuration from Remote Config at runtime
  - ✅ Gemini parameters: base_url, max_retries, model, temperature, max_output_tokens, top_p
  - ✅ Default values in XML provide graceful degradation without Remote Config
  - ✅ AnalyticsManager for event tracking (game_started, game_completed, answer_submitted, etc.)
  - ✅ Comprehensive unit tests (14 test cases, 93% coverage)
  - ✅ Dynamic configuration without app update (A/B testing, kill switches, regional tuning)

#### FR-14: Email/Password Authentication (Status: ✅ Complete, Mar 4)
- **Requirement**: Full email auth flow alongside existing Google OAuth
- **Implementation**: 5 use cases in domain module, AuthErrorMapper, 15+ UI components in ui-components module
- **Acceptance Criteria** (Met):
  - ✅ Email sign-in and sign-up with confirm password validation
  - ✅ Forgot password via Supabase OTP email (3-step: request → verify → set new)
  - ✅ AuthErrorMapper maps all Supabase error variants to user-friendly strings
  - ✅ `QzdsEmailAuthDialog` multi-step form (sign-in / sign-up / forgot-password / verify-otp / reset)
  - ✅ Update Password moved from Settings to Menu sign-out dialog (email users only)
  - ✅ Forgot Password loading state dims button text while in progress
  - ✅ `@Stable` on `MenuDialogState` and `UserProfile` for recomposition optimization
  - ✅ Memoized callbacks in `MenuRoute` via `remember { ::method }` pattern

#### FR-15: Navigation Transitions (Status: ✅ Complete, Mar 28)
- **Requirement**: Smooth screen animations with design tokens for visual polish
- **Implementation**: `app/navigation/NavTransitions.kt` with Compose transition animations
- **Acceptance Criteria** (Met):
  - ✅ Fade and slide transitions between major screens (Menu → Game → Results)
  - ✅ Design token-driven animation durations (300ms-500ms)
  - ✅ Smooth entrance animations for game dialogs and overlays

#### FR-16: Share Game Result (Status: ✅ Complete, Mar 28)
- **Requirement**: Enable players to share game outcomes via Android share sheet
- **Implementation**: Share button in Game Over and Victory dialogs, formatted share text with emoji/amounts
- **Acceptance Criteria** (Met):
  - ✅ Share button triggers Android share sheet from game end screens
  - ✅ Share text includes final amount, rank, and motivational message
  - ✅ Compatible with SMS, email, social media (WhatsApp, Facebook, Twitter)

#### FR-17: Game History & Statistics (Status: ✅ Complete, Mar 28)
- **Requirement**: Track and display player's game history with statistics
- **Implementation**: `data/repo/history/GameHistoryRepository`, `LocalGameHistoryRepository`, `GameHistoryEntry` model, `GameHistoryDialog` component, DataStore persistence
- **Acceptance Criteria** (Met):
  - ✅ Local DataStore tracking of all completed games (timestamp, final amount, questions answered, streak)
  - ✅ Best score displayed on menu screen with formatted currency
  - ✅ Daily streak tracking (increments on consecutive-day plays, resets on miss)
  - ✅ Game History dialog lists recent 20 games with filters (all/today/this week)
  - ✅ History persists across app sessions

#### FR-18: Quiz Category Picker (Status: ✅ Complete, Mar 28)
- **Requirement**: Allow players to select quiz topic before game starts
- **Implementation**: `CategoryPickerDialog.kt` screen with category selection, pre-game category assignment
- **Acceptance Criteria** (Met):
  - ✅ Category picker modal shown before game initialization
  - ✅ Multiple categories available (General, Science, History, Sports, Entertainment, Technology)
  - ✅ Selected category influences question set difficulty distribution
  - ✅ Category displayed on game screen during gameplay

#### FR-19: Vietnamese Localization (Status: ✅ Complete, Mar 28)
- **Requirement**: Full Vietnamese language support across all modules
- **Implementation**: `values-vi/strings.xml` for all 6 modules (app, data, domain, feature/game, feature/menu, ui-components)
- **Acceptance Criteria** (Met):
  - ✅ 500+ Vietnamese string translations
  - ✅ All 6 modules localized (game, menu, settings, leaderboard, ui-components, notifications)
  - ✅ Proper Vietnamese currency formatting (đ)
  - ✅ Right-to-left layout support prepared (infrastructure)

#### FR-13: Level & Rank System (Status: ✅ Complete, Jan 7)
- **Requirement**: 100-level progression with 13-tier rank system and milestone-based XP multipliers
- **Implementation**: `LevelConfig.kt` (XP formula, 30K base + 5K/level), `RankConfig.kt` (13 tiers), `BadgeType` enum (NORMAL, MINOR, MAJOR, ULTIMATE)
- **Acceptance Criteria** (Met):
  - ✅ 100 levels with proper XP scaling
  - ✅ 13 rank tiers (Novice → Millionaire Mind)
  - ✅ Milestone-based multipliers (1.5× to 5.0×)
  - ✅ Major milestones at levels 20, 40, 60, 90, 100
  - ✅ Badge type system with animation support
  - ✅ Level 1→2 achievable in 1 game (~35K XP)
  - ✅ Level 99→100 requires ~2.625M XP (balanced progression)

### 2.2 Non-Functional Requirements

#### NF-1: Performance
- **Requirement**: Smooth gameplay at 60fps
- **Acceptance Criteria**:
  - Frame rate never drops below 55fps during gameplay
  - Memory usage < 300MB during active game
  - Cold startup < 3 seconds
  - Question load time < 500ms

#### NF-2: Reliability
- **Requirement**: 99.5% uptime on production
- **Acceptance Criteria**:
  - No unhandled crashes in gameplay
  - Graceful network failure handling
  - Auto-recovery from interrupted games
  - Session recovery on app restart

#### NF-3: Compatibility
- **Requirement**: Support wide device range
- **Acceptance Criteria**:
  - Min SDK 26 (Android 8.0)
  - Target SDK 36 (Android 15)
  - Supports devices with 2GB+ RAM
  - Tested on 3+ device sizes

#### NF-4: Security
- **Requirement**: Protect user data, authenticate users, and obfuscate API keys via NDK
- **Acceptance Criteria** (Met - Jan 22):
  - OAuth tokens stored securely
  - Network requests use HTTPS
  - No sensitive data logged
  - API keys protected via NDK native library with XOR obfuscation
  - Supabase URL, Key, Google Client ID stored in C++ layer
  - JNI bridge retrieves decoded secrets at runtime
  - Backup rules disable cloud backup of sensitive data
  - encode-secrets.py generates XOR-encoded constants for NDK build
  - Fallback mechanism (StaticSecretKey) for NDK library failures

#### NF-5: Accessibility
- **Requirement**: Support users with disabilities
- **Acceptance Criteria**:
  - Sufficient color contrast (WCAG AA minimum)
  - Touch targets >= 48dp
  - Navigation keyboard-accessible
  - Content descriptions for images
  - Font scaling supported up to 200%

#### NF-6: Localization
- **Requirement**: Prepare infrastructure for multiple languages
- **Acceptance Criteria**:
  - All strings externalized in values/strings.xml
  - i18n infrastructure in place
  - Support for 60+ locales configured
  - RTL language support planned

### 2.3 Technical Constraints

| Constraint | Value | Rationale |
|-----------|-------|-----------|
| **Min API Level** | 26 (Android 8.0) | 99% market coverage |
| **Target API Level** | 36 (Android 15) | Latest Material Design 3 |
| **Compose BOM** | 2026.01.00 | Latest stable release |
| **Kotlin Version** | 2.3.0 | Full coroutine support |
| **Supabase SDK** | 3.3.0 | Production-ready backend |
| **CMake** | 4.1.2 (NDK r26) | Native library compilation |
| **Memory Target** | < 300MB | Standard device capacity |

### 2.4 Acceptance Criteria

#### Game Completion
- User completes 15 questions successfully
- All lifelines trigger correctly
- Money ladder updates accurately
- Final reward displayed and saved

#### User Session
- Login completes within 2 seconds
- Profile data loads within 500ms
- Session persists across app lifecycle
- Logout clears all sensitive data

#### Error Handling
- Network failures display user-friendly message
- App recovers gracefully from crashes
- Invalid states logged for debugging
- Error recovery doesn't lose user progress

---

## 3. Success Metrics & Goals

### 3.1 Quantitative Metrics

| Metric | Target | Measurement |
|--------|--------|-------------|
| **App Stability** | 99.5% crash-free sessions | Firebase Crashlytics |
| **Game Completion Rate** | >= 80% | Analytics event tracking |
| **Average Session Duration** | >= 5 minutes | Time in app |
| **User Retention (Day 7)** | >= 30% | Repeat user percentage |
| **Question Load Time** | < 500ms | Performance monitoring |
| **Frame Rate** | >= 55fps | GPU profiler |

### 3.2 Qualitative Goals

- Players find lifelines helpful but balanced
- UI animations feel smooth and responsive
- Audio feedback enhances engagement
- Difficulty progression feels fair
- Leaderboard motivates continued play

### 3.3 Launch Goals

- **Feature Finalization Phase** (January 5 - March 28, 2026 - Complete)
  - Core quiz engine complete (10-state FSM - GamePhase 5 + UIOverlay 7 states) ✅
  - Google OAuth via Android Credential Manager fully integrated ✅
  - Email/Password authentication with OTP recovery flow ✅
  - User profile sync with conflict resolution complete ✅
  - Leaderboard operational with time-based filters ✅
  - All 12+ UI dialogs implemented and tested ✅
  - 41 unit test files with 644 methods, 11,662 lines coverage ✅
  - XP milestone system with 13-tier rank progression and badge types (100 levels) ✅
  - Daily quiz notifications via WorkManager (8 PM scheduling) ✅
  - AndroidX SplashScreen API with cold start optimization ✅
  - 10 production audio files (1.8MB) verified ✅
  - Gemini 2.0 Flash AI integration with Remote Config ✅
  - WorkManager charging sync (24h periodic with network check) ✅
  - ScopeQualifier pattern for qualified CoroutineScope injection ✅
  - Screen transition animations with design tokens ✅
  - Share game results via Android share sheet ✅
  - Game history tracking with best score + daily streak ✅
  - Quiz category picker (6 categories) ✅
  - Full Vietnamese localization (500+ translations in 6 modules) ✅
  - Accessibility improvements (30+ contentDescriptions) ✅
  - Onboarding flow redesign ✅

- **Phase 1: Production Launch** (April 2026)
  - Real Vietnamese question database integration
  - Replace mock questions with production data
  - Final performance optimization
  - Internal testing track on Google Play Store
  - Production Supabase environment validation

- **Phase 2** (May 2026+):
  - Comprehensive instrumented test coverage
  - Analytics integration (Firebase) monitoring
  - Additional question categories and topics
  - Premium features & monetization model

---

## 4. Current Status

### 4.1 Implementation Progress

| Component | Status | Completion | Details |
|-----------|--------|-----------|---------|
| **Architecture (MVVM + Clean)** | Completed | 100% | 4-layer + UseCase, interface-based design |
| **Core Game Engine (Dual FSM)** | Completed | 100% | GamePhase (5 states) + UIOverlay (7 states) |
| **Lifeline System (3 types)** | Completed | 100% | 50:50, Audience Poll, AI Assistant |
| **Google OAuth + Credential Manager** | Completed | 100% | Secure credential handling |
| **User Profile Sync** | Completed | 100% | Timestamp-based conflict resolution |
| **UI Layer** | Completed | 100% | 5 screens, 12 dialogs, 40+ Qzds components, 110 files |
| **Supabase Backend Integration** | Completed | 100% | Auth + Postgrest database |
| **Use Case Layer** | Completed | 100% | 6 files, 131 LOC, 100+ tests |
| **Level & Rank System** | Completed | 100% | 100 levels, 13 tiers, milestone multipliers (1.5-5.0×) |
| **Daily Quiz Notifications** | Completed | 100% | WorkManager, BigTextStyle, permission handling (Jan 8-13) |
| **AndroidX SplashScreen API** | Completed | 100% | Cold start optimization, pre-Android 12 support (Jan 11-12) |
| **Audio System** | Completed | 100% | SoundPool + MediaPlayer, 10 production MP3 files (1.8MB), tested & working |
| **Unit Tests** | Completed | 100% | 41 files, 644 methods, 11,662 LOC, comprehensive coverage (Feb 14) |
| **Dependency Injection** | Completed | 100% | 6 Koin modules (core, app, domain, useCase, viewModel, notification) |
| **Firebase Analytics** | Completed | 100% | AnalyticsManager interface, FirebaseAnalyticsManager implementation, AnalyticsEvent enum |
| **Firebase Remote Config** | Completed | 100% | RemoteConfigManager interface, FirebaseRemoteConfigManager, RemoteConfigKey constants, 13 config keys (Feb 6) |
| **Remote Config - Gemini Integration** | Completed | 100% | GeminiHintProvider fetches AI config from Remote Config, dynamic parameter tuning (Feb 6) |
| **WorkManager Charging Sync** | Completed | 100% | 24h periodic sync on charging + network check, unit tested (Mar 1) |
| **ScopeQualifier Pattern** | Completed | 100% | SINGLETON vs FACTORY qualified CoroutineScope injection, replaces GlobalScope (Mar 1) |
| **Email/Password Auth** | Completed | 100% | 5 use cases, AuthErrorMapper, 15+ UI components, OTP flow, Update Password in menu (Mar 4) |
| **Compose Performance** | Completed | 100% | @Stable on MenuDialogState/UserProfile, memoized callbacks in MenuRoute (Mar 4) |
| **Screen Transitions** | Completed | 100% | NavTransitions.kt with design token animations (Mar 28) |
| **Share Game Results** | Completed | 100% | Share button in Game Over/Victory dialogs with formatted text (Mar 28) |
| **Game History & Stats** | Completed | 100% | GameHistoryRepository, DataStore tracking, best score + daily streak display, history dialog (Mar 28) |
| **Quiz Category Picker** | Completed | 100% | CategoryPickerDialog with 6 categories, pre-game selection flow (Mar 28) |
| **Vietnamese Localization** | Completed | 100% | 500+ translations in 6 modules (app, data, domain, feature/game, feature/menu, ui-components) (Mar 28) |
| **Accessibility** | Completed | 100% | 30+ contentDescription attributes on AsyncImage components (Mar 28) |
| **Onboarding Redesign** | Completed | 100% | Onboarding flow updated to follow project design language (Mar 28) |
| **Documentation** | Updated | 99% | 10 comprehensive files, all ≤800 LOC, updated with screen transitions, history, category picker, i18n patterns |

### 4.2 Known Limitations

- **Mock Questions**: Using placeholder question data; needs real Vietnamese questions
- **Testing Coverage**: MVP-first approach; comprehensive tests implemented, focus on biz layer coverage
- **i18n**: Infrastructure ready but only English currently implemented
- **Instrumented Tests**: Unit tests comprehensive; UI automation tests planned for Phase 2

### 4.3 Dependencies

| Dependency | Version | Purpose |
|-----------|---------|---------|
| **Jetpack Compose BOM** | 2026.01.00 | 100% UI framework |
| **Kotlin** | 2.3.0 | Language foundation |
| **Koin** | 4.1.1 | Dependency injection (6 modules) |
| **Supabase SDK** | 3.3.0 | Auth (OAuth) + Postgrest (Database) |
| **Google Credential Manager** | 1.5.0 | Secure OAuth credential handling |
| **Android DataStore** | 1.2.0 | Local persistence (JWT, profiles) |
| **Kotlin Coroutines** | 1.10.2 | Async operations |
| **Timber** | 5.0.1 | Debug/error logging |
| **Haze** | 1.7.1 | Glassmorphism effects |
| **Coil 3** | 3.3.0 | Image loading |
| **Firebase Analytics** | Latest | Event tracking, user properties, screen view logging |
| **Firebase Remote Config** | Latest | Feature flags, dynamic configuration, A/B testing |

---

## 5. Architecture Overview

### 5.1 High-Level Architecture

```
┌─────────────────────────────────────────────┐
│      PRESENTATION LAYER (100% Compose)      │
├─────────────────────────────────────────────┤
│   5 Screens | 12 Dialogs | 30+ Components   │
│   MVVM Pattern | StateFlow | Route Pattern  │
├─────────────────────────────────────────────┤
│    BUSINESS LOGIC LAYER (Biz Package)       │
├─────────────────────────────────────────────┤
│  9 Subsystems | Repository Pattern | DI     │
│  Game | User | Auth | Lifeline | Audio etc  │
├─────────────────────────────────────────────┤
│   DEPENDENCY INJECTION (Koin 3 Modules)     │
├─────────────────────────────────────────────┤
│  DATA LAYER (Local & Remote)                │
│  DataStore | Supabase | Mock Questions      │
└─────────────────────────────────────────────┘
```

### 5.2 Key Architectural Patterns

1. **MVVM + Clean Architecture**: Separation of concerns across 3 layers
2. **Repository Pattern**: All data access abstracted behind interfaces
3. **Dependency Injection (Koin)**: 15+ singletons configured in AppModule
4. **Reactive State Management**: StateFlow/SharedFlow for UI state
5. **Coroutine-First**: All async operations use Kotlin coroutines
6. **Interface-Based Design**: Every manager has interface + implementation

---

## 6. Risks & Mitigation

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|-----------|
| **Mock questions insufficient for testing** | High | Medium | Replace with real data early |
| **Audio placeholder files cause crashes** | High | Low | Replace before beta testing |
| **Supabase auth integration incomplete** | Medium | Medium | Dedicated backend integration sprint |
| **Performance issues on low-end devices** | Medium | Low | Profiling & optimization sprint |
| **Poor user retention** | High | Medium | Analytics-driven UX improvements |

---

## 7. Timeline & Milestones

| Phase | Duration | Deliverables | Status |
|-------|----------|--------------|--------|
| **Phase 1: Core Development** | Sep - Nov 2025 | Game engine, lifelines, UI | Complete |
| **Phase 2: Backend Integration** | Nov - Dec 2025 | Supabase auth, user profiles, sync | Complete |
| **Phase 3: Feature Completion** | Dec 2025 - Jan 2026 | Use case layer, notifications, splash screen, 24 test files | Complete |
| **Phase 4: Beta Testing** | Jan 5-31, 2026 | 350+ test cases, performance profiling, bug fixes | In Progress |
| **Phase 5: Production Launch** | Late Jan 2026 | Real question data, Play Store release | Planned |
| **Phase 6: Post-Launch** | Feb 2026+ | Analytics, additional features, monetization | Planned |

---

## 8. Unresolved Questions

1. When should real Vietnamese questions replace mock data? (Target: Phase 1 launch)
2. What is the target user growth for Year 1? (Pending product strategy review)
3. Are there specific feature requests from beta testers? (Pending beta testing phase feedback)
4. What monetization approach (ads, premium, in-app purchases)? (Pending business review)
5. What is the desired update cadence post-launch? (Pending product roadmap alignment)

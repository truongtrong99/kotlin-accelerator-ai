# Project Overview & Product Development Requirements

## Product Vision

**Kotlin Accelerator AI** is a production-ready Android educational app teaching modern Kotlin and Compose to learners through an engaging "Who Wants to Be a Millionaire?" quiz experience. Players answer multiple-choice questions with lifelines (ask audience, 50/50, phone friend) to accumulate virtual winnings. Premium subscribers unlock daily challenges, advanced analytics, and exclusive content.

**Target Users:**
- Android developers learning Kotlin + Jetpack Compose (intermediate level)
- Computer science students studying Kotlin syntax and best practices
- Enterprise teams upskilling on modern Android architecture

**Primary Use Case:** Self-paced course material — study architectural patterns, state management, and Compose best practices through a working, game-like codebase.

---

## Core Features (MVP + Premium)

### Game Feature
- Multi-choice quiz with 15 questions per game
- Progressive difficulty levels (USD stakes: $100 → $1M)
- Three lifelines: audience poll, 50/50 elimination, phone-a-friend AI hint
- Real-time countdown timer (configurable per level)
- Win/lose/walk-away endings with final score display
- Game history tracking + leaderboard (local + global)

### Authentication & Profile
- Email/password sign-up + sign-in
- Google OAuth integration (Android credentials API)
- User profile (avatar, stats, achievements, join date)
- Password reset + recovery via OTP
- Session persistence via Supabase + DataStore

### Premium Subscription (RevenueCat)
- Monthly/yearly tiers (planned: $4.99/mo, $39.99/yr)
- In-app purchase via Google Play Billing
- Restore purchases on app reinstall
- Subscription status in paywall + settings

### Premium Features (Gated)
- **Daily Challenges:** One free game per 24h, unlimited for premium
- **Advanced Analytics:** Win rate, average time-per-question, category breakdown
- **AI Hints:** Enhanced explanations post-question via Gemini API (premium) or local fallback
- **Leaderboard Filtering:** By friend/region/category (planned, not yet implemented)

### Supplementary Features
- Settings: Sound, music, haptic feedback, notification time picker
- Achievements: 12 badges (consistency, performance, milestone based)
- Local notifications: Daily quiz reminder at configurable time
- Background music: Plays during menu, silenced during gameplay

---

## Non-Functional Requirements

### Performance
- App start time: < 3 seconds (splash + nav)
- Question load: < 500ms (Supabase cache)
- Answer processing: < 200ms
- 60 FPS Compose animations (no jank on list scrolls, overlays)
- Memory footprint: < 150MB at peak

### Reliability
- 99% uptime target (remote dependencies)
- Graceful degradation: Offline mode for cached questions
- Fallback AI: Local hints when Gemini unavailable
- Session recovery: Restore interrupted games (future)

### Security
- All API keys XOR-obfuscated via NDK C++ (libkta-secrets.so)
- Supabase RLS policies for profile isolation
- Firebase rules: analytics-only, no direct DB access
- No hardcoded secrets; all from encrypted env vars
- PII: Hashed user IDs in analytics, no name/email tracking

### Accessibility
- Material 3 high contrast mode support
- Composable tree TalkBack-friendly (semantics labels)
- Min touch target: 48dp (compliance)
- Readable font sizes in game (16sp minimum questions)

### Compliance
- GDPR: User data export + deletion on request
- COPPA: Age-gating warnings for child audiences (future)
- App Store: Privacy policy + terms linked in settings

---

## Tech Stack Summary

| Layer | Tech | Version |
|-------|------|---------|
| **Lang** | Kotlin | 2.3.0 |
| **SDK** | Android | Min 26, Target 36 |
| **UI** | Compose + Material 3 | 2026.01.00 + 1.4.0 |
| **State Mgmt** | DRE-KT + Flow | dev.drekt |
| **DI** | Koin | 4.1.1 |
| **Auth** | Supabase Auth | 3.3.0 |
| **DB** | Postgres (Supabase) | 3.3.0 |
| **Analytics** | Firebase Analytics | 34.8.0 |
| **Remote Config** | Firebase Remote Config | 34.8.0 |
| **IAP** | RevenueCat | 9.28.1 |
| **AI** | Gemini (via Ktor) | 3.4.0 |
| **Local Storage** | DataStore | 1.2.0 |
| **Async** | Coroutines + Flow | 1.10.2 |
| **Navigation** | Navigation Compose | 2.9.6 |
| **Background Tasks** | WorkManager | 2.11.0 |
| **Testing** | JUnit 4 + MockK + Turbine | 4.13.2 + 1.14.7 + 1.2.1 |
| **Build** | Gradle + AGP | 9.0.0 |
| **Analysis** | Detekt + JaCoCo | 1.23.7 + 0.8.12 |

---

## Architecture Pillars

### 1. Modular MVVM + Clean Architecture
- **Presentation Layer:** ViewModels (DRE-KT reducers), Composables (screens, routes)
- **Domain Layer:** Use cases (wrap service calls), managers (business logic)
- **Data Layer:** Repositories (data access), services (Supabase, Firebase, Gemini)
- **Core Layer:** Abstractions (UseCase, QzDispatchers), DI setup, FeatureRegistry

### 2. DRE-KT Pure Reducer FSM (Game Feature)
- GameStateMachine: Deterministic, testable reducer (no I/O)
- GameState: Immutable union of phases + overlays
- Side effect handlers: 6 parallel processors for timers, audio, analytics, navigation
- Async ops: Separate executor for LoadGame, ProcessAnswer, RequestLifelines

### 3. Dynamic Feature Modules
- :feature:game, :feature:menu, :feature:paywall are Android dynamic features
- Each implements FeatureModuleInitializer for Koin module registration
- Each implements FeatureNavigationProvider for route registration
- App discovers modules via FeatureRegistry at startup

### 4. Stable Composition
- Data classes marked @Stable/@Immutable (Compose compiler optimization)
- Sealed interfaces with data class/object subtypes inherently stable
- Callback memoization in routes (remember { viewModel::action })
- Animation mandatory for all state transitions (no snapping)

---

## Success Metrics

| Metric | Target | Measurement |
|--------|--------|-------------|
| Test Coverage | 65%+ (app module) | JaCoCo reports |
| Frame Rate | 60 FPS | Compose Performance tool |
| Crash-Free Sessions | 99.5% | Firebase Crashlytics |
| Subscription Conversion | 8-12% | RevenueCat dashboard |
| Daily Active Users | 500+ | Firebase Analytics |
| Avg Session Duration | 10+ minutes | Firebase Analytics |

---

## Known Limitations & Future Work

**Current Gaps:**
- Leaderboard filtering (friend/region) not wired
- Offline game persistence incomplete (can't resume mid-game after kill)
- AI hint expansion (multi-language, audio hints) not yet started
- COPPA child account gating not implemented

**Planned (Next Phase):**
- Subscription promotions + discount codes (RevenueCat)
- Multiplayer live quiz (WebSocket + Firebase Realtime)
- Android TV adaptation (Compose TV layouts)
- Dark mode full theme audit (currently partial support)

---

## Ownership & Governance

- **Maintainer:** Dan Tech Academy
- **Repository:** dan-tech-academy/kotlin-accelerator-ai (private)
- **License:** Educational (non-commercial use)
- **Release Cadence:** Monthly feature releases, bi-weekly patches
- **Support:** GitHub issues + email (danhtran.developer@gmail.com)

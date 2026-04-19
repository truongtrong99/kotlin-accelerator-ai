# Millionaire AI Quiz - Project Roadmap

**Last Updated**: April 19, 2026 (DRE-KT Migration + Paywall Feature + 7 Side Effect Handlers)
**Current Status**: 100% Feature Complete - DRE-KT architecture deployed, paywall UI integrated, 7 handlers + async ops, static analysis enabled, production-ready
**Version**: 1.0.0-beta (branch: feature-improve-game-view-model)
**Recent Changes** (Apr 14 → Apr 19): GameViewModel migrated to DreStoreViewModel, GameStateMachine pure reducer (dre-kt Reducer trait), 7 side effect handlers, GameAsyncOpExecutor for async ops, Paywall feature module added, Detekt static analysis, settings/leaderboard moved to menu subpackages, 5 GamePhase states (Loaded removed), GameUiOverlay renamed from UIOverlay, ~300 source files.

---

## Phase Overview

### Current Phase: Feature Finalization - Complete (Feb 1 - Mar 7, 2026)
**Status**: 98% Complete (All features complete, convention plugins added, ready for production testing phase)
**Release Gate**: Gemini API tested, audio verified (10 files), charging sync implemented, ScopeQualifier pattern applied, 48 test files passing (710+ methods), convention plugins for build config

#### Completed Components (Mar 7, 2026 - Feature Finalization Complete)
- **Build Logic Convention Plugins (NEW - Mar 7)**:
  - AndroidApplicationConventionPlugin for shared Android app configuration
  - AndroidComposeConventionPlugin for Compose compiler settings
  - JacocoConventionPlugin with AGP 9/Gradle 9 compatibility fixes
  - KotlinAndroidProjectExtension for shared Kotlin configuration
  - Migrated from script-based Gradle (app/jacoco.gradle.kts) to plugin-based approach
  - build-logic module using includeBuild("build-logic") in settings.gradle.kts
  - Documentation updated (system-architecture.md, codebase-summary.md)
- **Email Auth (NEW - Mar 4)**:
  - SignInWithEmailUseCase, SignUpWithEmailUseCase, ResetPasswordUseCase, VerifyRecoveryOtpUseCase, UpdatePasswordUseCase
  - AuthErrorMapper maps Supabase errors to user-friendly strings
  - 15+ UI components: QzdsEmailAuthDialog, QzdsEmailAuthForm, QzdsSignInFields, QzdsSignUpFields, QzdsVerifyOtpFields, QzdsResetPasswordFields, QzdsForgotPasswordFields, QzdsUpdatePasswordDialog
  - Update Password moved from Settings to Menu sign-out dialog (email users only)
  - Forgot Password dims text when loading to indicate disabled state
  - @Stable on MenuDialogState/UserProfile, memoized callbacks in MenuRoute
- **WorkManager Charging Sync (NEW - Mar 1)**:
  - ChargingSyncWorker with 24h periodic + charging/network constraints
  - ScheduleChargingSyncUseCase for DI integration
  - Unit tests verify scheduling and network check logic
  - Silently retries on next charge cycle (no immediate retry)
  - Called from App.onCreate() during bootstrap
- **ScopeQualifier Pattern (NEW - Mar 1)**:
  - SINGLETON vs FACTORY CoroutineScope qualification
  - Replaces GlobalScope with explicit scope lifecycle
  - ScopeQualifier enum in core/di/
  - Applied to SyncManager (SINGLETON) and ScheduleChargingSyncUseCase (FACTORY)
  - Testable via dependency injection
- **Firebase Remote Config - Gemini Integration (Feb 6)**:
  - RemoteConfigManager interface with FirebaseRemoteConfigManager implementation
  - 13 Remote Config keys: feature flags (3), game config (3), Gemini config (6), app config (2)
  - GeminiHintProvider now fetches Gemini parameters from Remote Config (base_url, max_retries, model, temperature, tokens, top_p)
  - FirebaseAnalyticsManager for event tracking with AnalyticsEvent enum
  - Comprehensive unit tests (14 tests, 93% coverage for new code)
  - Default values in remote_config_defaults.xml (data module resources)
  - Updated AI hint service architecture with Remote Config integration
  - Documentation updated (system-architecture.md, code-standards.md, codebase-summary.md)
- **Full Modularization (Jan 24)**:
  - 12 Gradle modules: build-logic, app, core, data, domain, theme, ui-components, secrets, feature/game, feature/menu, feature/settings, feature/leaderboard
  - FeatureRegistry for dynamic DI discovery
  - FeatureNavigationRegistry for cross-module routing
  - FeatureModuleInitializer pattern for feature modules
  - Core module (14 files, 263 LOC) - reusable infrastructure
  - Data module (33 files, 1,466 LOC) - repositories, Supabase
  - Domain module (12 files, 226 LOC) - managers, services
  - Feature modules (game, menu, settings, leaderboard) - autonomous DI + routing
  - UI-components module (58 files, ~5,800 LOC) - 55+ Qzds* components
  - Theme module (5 files, 373 LOC) - Material 3 design system
- Dual FSM (GamePhase 5 states + UIOverlay 7 states)
- GameManagerImpl (~560 LOC), AnswerProcessor (119 LOC)
- All 3 lifeline types (50:50, Audience Poll, AI Assistant)
- Google OAuth via Android Credential Manager
- User profile sync with timestamp-based conflict resolution
- XP milestone system with 13-tier ranks and badge types
- 5 main screens (Splash, Menu, Game, Leaderboard, Settings)
- 12+ popup dialogs (Money Ladder, AI Explanation, Audience Poll, etc.)
- 55+ reusable Compose components (Qzds prefix)
- Audio system (SoundPool + MediaPlayer)
- Leaderboard with time-based filtering
- Daily quiz notifications via WorkManager (8 PM scheduling, question content in BigTextStyle)
- AndroidX SplashScreen API with cold start optimization
- Pre-Android 12 centered icon support for splash screen
- 710+ test methods passing (48 test files, ~13K LOC)
- Comprehensive documentation (9 files, consolidated under 800 LOC limit with NDK patterns)
- GamePhaseTransitions FSM validation
- MoneyCalculator centralized money logic
- Walk-away button restoration with mutable list pattern
- Overlay dismissal refactor with transition handler
- GameViewModel comprehensive tests covering lifecycle, timer cleanup
- Timer API standardization and simplified scope management

#### Production Readiness (Mar 7, 2026 Status)
- Codebase modularized: 12 modules, 292 source files + 48 test files, ~17.6K LOC source + ~13K LOC test
- Test suite comprehensive: 644 test methods across all modules
- Gemini integration complete: Ktor REST client, token counting, confidence badges
- Audio system production: 10 real MP3 files (1.8MB), all audio tested and working
- Dispatcher injection validated: QzDispatchers injected to AI service, Gemini provider, timers
- Remote Config-driven Gemini: API key, model, temperature, tokens, retry logic all configurable
- Internal testing with feature branch (feature-gemini-integration)
- Final bug fixes and polish (daily)
- Timber logging validation - complete
- JaCoCo coverage report (app module: 65% min threshold)
- **NDK Security Layer COMPLETE (Jan 22)**:
  - secrets.cpp with XOR-obfuscated Supabase URL, Key, Google Client ID
  - NativeSecretBridge JNI implementation with error handling
  - CMake 4.1.2 build integration (auto-triggered by Gradle)
  - encode-secrets.py script for secure secret encoding
  - Fallback mechanism for library load failures
  - Documentation with JNI patterns in code-standards.md ✅
- **Phase 01 Agent Development COMPLETE (Jan 22)**:
  - 8 production-ready Claude agents deployed to `~/.claude/agents/`
  - Agents: kotlin-composable-reviewer, kotlin-composable-previewer, strict-kotlin-reviewer, unit-test-agent, android-debugger, gradle-doctor, kotlin-refactorer, compose-performance
  - Agent framework integrated with project standards
  - Code review score: 8.5/10 ✅
- **Phase 02 Skills Development COMPLETE (Jan 22)**:
  - 8 production-ready Claude skills deployed to `~/.claude/skills/`
  - Skills: android-gradle, android-adb, android-project, android-supabase, android-firebase, android-release, android-admob, mobile-development (verified)
  - Skills framework: Build automation, device management, navigation, backend integration, release pipeline, monetization
  - All skills include SKILL.md with usage patterns ✅

#### Success Criteria
- Zero critical bugs
- Frame rate >= 55fps (consistent)
- Memory usage < 300MB peak
- Startup time < 3 seconds
- All user journeys validated
- 50+ test cases passing

---

## Phase 1: Pre-Launch Testing & Validation (March 1 - April 15, 2026)

**Objectives**:
- Validate all features on production environment
- Test WorkManager charging sync end-to-end
- Performance profiling on target devices (API 26-36)
- Integration testing with real Supabase environment
- Security audit (OAuth, NDK secrets, data protection)

**Key Tasks**:
- [ ] End-to-end testing: User login → game flow → sync on charge
- [ ] Verify WorkManager constraints (charging + network detection)
- [ ] Test ScopeQualifier scope lifecycle and cancellation
- [ ] Performance profiling (memory, CPU, battery drain)
- [ ] Device testing (min SDK 26, max SDK 36, varied screen sizes)
- [ ] Supabase integration test (auth, profiles, leaderboard)
- [ ] Final round of security testing (OAuth tokens, XOR secrets)
- [ ] Prepare Play Store listing (screenshots, descriptions, metadata)
- [ ] Setup Firebase Crashlytics for production monitoring
- [ ] Documentation review and finalization

**Deliverables**:
- Validation test report (all features passing)
- Performance metrics baseline
- Security audit results
- v1.0.0 release candidate (RC1)
- Google Play Store listing with final metadata
- User documentation (FAQ, tutorials, troubleshooting)
- Privacy policy & terms of service

**Success Metrics**:
- All end-to-end tests passing
- Crash-free sessions >= 99% (locally)
- Question load latency < 500ms
- Charging sync successful on test devices
- Memory usage < 300MB peak

---

## Phase 2: Production Launch (April 16 - May 31, 2026)

**Objectives**:
- Deploy v1.0.0 to Google Play Store (internal testing track)
- Real Vietnamese question database integration
- Monitor production crashes and performance
- Gather initial user feedback

**Key Tasks**:
- [ ] Integrate real Vietnamese question database (50+ questions, 3+ categories)
- [ ] Migrate mock questions → production questions
- [ ] Deploy to Play Store internal testing track
- [ ] Monitor Crashlytics for production issues
- [ ] Gather user feedback and identify high-impact bugs
- [ ] Setup analytics dashboard (Firebase Analytics)
- [ ] Begin rollout to closed beta (limited users)

**Deliverables**:
- v1.0.0 released to Google Play Store (internal testing)
- Production question database live
- Analytics dashboard operational
- Performance monitoring active

**Success Metrics**:
- Play Store submission approved
- Crash-free sessions >= 99.5%
- Question load latency < 500ms (production)
- Avg session duration >= 3 minutes
- Day-1 retention >= 40% (closed beta)

---

## Phase 3: Post-Launch Enhancements (June 2026+)

**Success Metrics**:
- Crash-free rate >= 99.5% (sustained)
- Average session >= 5 minutes
- Day-7 retention >= 30%
- App store rating >= 4.0 stars (500+ reviews)
- Daily active users (DAU) >= 100 by end of June

### Sprint 1: Analytics & Monitoring
- [ ] Firebase Analytics integration deep-dive (event tracking, user funnels, cohorts)
- [ ] Custom event tracking (game starts, completions, lifeline usage, errors)
- [ ] Leaderboard data aggregation & trending analysis
- [ ] User engagement metrics dashboard (retention, session duration, LTV)
- [ ] Crash reporting & detailed error analysis (Crashlytics, Custom Events)

### Sprint 2: Advanced Features
- [ ] Daily challenges system (rotating challenge questions with bonus XP)
- [ ] Streak tracking (consecutive game wins, win rewards, badges)
- [ ] Friend leaderboards & head-to-head challenges
- [ ] Social sharing (social media integration, friend invites, referral rewards)
- [ ] Achievement badges system (in-game achievements unlocked by gameplay)

### Sprint 3: Content & Localization
- [ ] Additional question categories (+10 new categories)
- [ ] Vietnamese language support (i18n infrastructure ready)
- [ ] Regional difficulty settings
- [ ] Expert mode (harder questions)

### Sprint 4: Monetization
- [ ] Premium subscription tier
- [ ] Ad-free experience option
- [ ] Cosmetic rewards (avatar skins)
- [ ] Power-ups system (extra lifelines, time bonuses)

### Sprint 5: Community
- [ ] User-generated questions (moderation system)
- [ ] Tournament mode (seasonal competitions)
- [ ] Team leaderboards
- [ ] Chat/messaging for top players

---

## Technical Debt & Performance

### Current Status
- **Unit Test Coverage**: 100% core business logic (13 files, 185+ methods, 4,800+ lines)
- **Documentation**: 95% complete (9+ comprehensive guides)
- **Code Quality**: YANGI/KISS/DRY principles enforced
- **Accessibility**: WCAG AA standards (48dp touch targets, color contrast)

### Planned Improvements
- [ ] Instrumented test coverage (UI automation)
- [ ] E2E testing for critical user journeys
- [ ] Performance optimization (battery, memory profiling)
- [ ] Accessibility audit (full WCAG AA compliance)
- [ ] Security audit (OAuth, data encryption, API keys)

### Known Limitations
| Issue | Priority | Timeline | Impact |
|-------|----------|----------|--------|
| Mock questions (placeholder data) | High | Beta phase | Game playability |
| Audio placeholders (4-byte files) | High | Beta phase | Audio feedback |
| Instrumented tests missing | Medium | Phase 2 | Test coverage |
| Analytics not integrated | Medium | Phase 1 | User insights |
| i18n infrastructure only (English) | Low | Phase 2 | Localization |

---

## Release Schedule

| Phase | Target Date | Version | Status |
|-------|------------|---------|--------|
| **Feature Finalization** | Jan 5 - Mar 4, 2026 | 1.0.0-beta | Complete (email auth + all features ✅) |
| **Pre-Launch Testing** | Mar - Apr 2026 | 1.0.0-rc1 | In Progress |
| **Production Launch** | Apr 2026 | 1.0.0 | Planned - pending real question data |
| **Analytics Sprint** | May 2026 | 1.1.0 | Planned |
| **Features Sprint** | Jun 2026 | 1.2.0 | Planned |
| **Localization** | Jul 2026 | 1.3.0 | Planned |
| **Monetization** | Aug 2026 | 2.0.0 | Planned |

---

## Dependencies & Blockers

### External Dependencies
- **Google Play Services**: OAuth credential manager (no blocker, stable)
- **Supabase**: Database + Auth (no blocker, proven in beta)
- **Android SDK**: Min 26, Target 36 (no blocker, standard)

### Internal Dependencies
- Question database design → Content team
- Vietnamese question curation → Domain experts
- Art/audio assets → Creative team
- Monetization design → Product team

### Potential Blockers
- Real Vietnamese question data unavailable → Delay Phase 1
- Supabase quota limits → Upgrade plan
- Google Play Store approval delays → 1-2 week contingency

---

## Success Metrics by Phase

### Beta Testing (Current)
- [ ] 50+ test cases passing
- [ ] Zero critical bugs
- [ ] >= 55fps frame rate
- [ ] < 300MB memory peak
- [ ] All user journeys validated

### Phase 1 Launch
- [ ] Play Store approval
- [ ] >= 99.5% crash-free sessions
- [ ] 50+ downloads (internal beta)
- [ ] < 500ms question load time

### Phase 2+
- [ ] >= 80% Day-7 retention
- [ ] >= 5 min average session duration
- [ ] >= 10k MAU (monthly active users)
- [ ] >= 4.0 star rating (500+ reviews)

---

## Team & Responsibilities

| Role | Current Status |
|------|-----------------|
| **Lead Developer** | Architecture complete, Supabase integration complete |
| **QA/Testing** | Beta testing phase starting Jan 5 |
| **Content Team** | Vietnamese questions pending |
| **Design/UX** | UI/Compose 100% complete |
| **DevOps** | Supabase + Play Store setup ready |
| **Product Manager** | Feature set locked for v1.0.0 |

---

## Risk Assessment

| Risk | Probability | Impact | Mitigation |
|------|-------------|--------|-----------|
| Mock questions delay Phase 1 | Medium | High | Start curation now |
| Audio files missing | Low | Medium | Budget & timeline included |
| Performance issues on low-end devices | Low | High | Profile on API 26 device |
| Supabase quota limits | Low | Medium | Monitor usage, upgrade plan ready |
| Google Play approval delays | Medium | Medium | Submit 2 weeks early, monitor policies |

---

## Next Steps (March 2026 - Pre-Launch)

1. **Merge Email Auth Branch** - Review, test, merge claude/supabase-email-auth-SekDz → master
2. **End-to-end Validation** - Full user journey: guest → email sign-up → game → sync on charge
3. **Production Question Database** - Replace mock Vietnamese questions with real data (50+)
4. **Performance Profiling** - Memory on API 26 device (< 300MB), cold startup (< 3s)
5. **Play Store Preparation** - Signing keys, ProGuard/R8, store listing graphics, privacy policy

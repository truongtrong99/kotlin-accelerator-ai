# Millionaire AI Quiz - Project Roadmap

**Last Updated**: January 22, 2026 (231 files, 28K+ LOC, comprehensive test suite with 736+ methods, NDK secrets)
**Current Status**: 95% Complete - Beta Testing + NDK Security Integration + Agent/Skills Framework
**Version**: 1.0.0-alpha (production-ready baseline with native security layer)
**Recent Changes**: NDK secret management layer complete (Jan 22) - Secrets protected via C++ native library with XOR obfuscation, JNI bridge, CMake 4.1.2, encode-secrets.py script. Phase 02 Skills framework deployed to ~/.claude/skills/ with 8 production-ready skills.

---

## Phase Overview

### Current Phase: Beta Testing + Agent Infrastructure (Jan 5 - Jan 31, 2026)
**Status**: 95% Complete with Agent Development (Jan 22, 2026 checkpoint)
**Release Gate**: Feature complete, performance validated, Claude agent framework deployed

#### Completed Components (Jan 22, 2026)
- MVVM + Clean Architecture (5-layer + UseCase abstraction + NDK security)
- Dual FSM (GamePhase 5 states + UIOverlay 7 states) - State Management Refactor COMPLETE
- GameManagerImpl (~560 LOC) - Merged from GameOrchestrator, centralized state coordination
- AnswerProcessor (119 LOC) - Answer validation + reveal logic
- All 3 lifeline types (50:50, Audience Poll, AI Assistant)
- Google OAuth via Android Credential Manager
- User profile sync with timestamp-based conflict resolution
- **NDK Secret Management (NEW - Jan 22)**:
  - Native C++ library (secrets.cpp) with XOR-obfuscated secrets
  - JNI bridge (NativeSecretBridge) for safe secret retrieval
  - CMake 4.1.2 configuration for NDK build
  - encode-secrets.py script for XOR encoding
  - Fallback mechanism (StaticSecretKey) for NDK failures
  - Protected secrets: Supabase URL, Key, Google Client ID
- XP milestone system with 13-tier ranks and badge types
- 5 main screens (Splash, Menu, Game, Leaderboard, Settings)
- 12+ popup dialogs (Money Ladder, AI Explanation, Audience Poll, etc.)
- 40+ reusable Compose components (Qzds prefix)
- Audio system (SoundPool + MediaPlayer)
- Leaderboard with time-based filtering
- Daily quiz notifications via WorkManager (8 PM scheduling, question content in BigTextStyle)
- AndroidX SplashScreen API with cold start optimization
- Pre-Android 12 centered icon support for splash screen
- 736+ test cases passing (40 test files, 11,922 LOC)
- Comprehensive documentation (9 files, consolidated under 800 LOC limit with NDK patterns)
- GamePhaseTransitions FSM validation
- MoneyCalculator centralized money logic
- Walk-away button restoration with mutable list pattern
- Overlay dismissal refactor with transition handler
- GameViewModel comprehensive tests covering lifecycle, timer cleanup
- Timer API standardization and simplified scope management

#### Beta Testing Deliverables (Jan 22, 2026 Status)
- Codebase fully expanded: 231 files (113 biz with 12 subsystems, 113 ui, 40 test, 2 C++, 1 Python), 28,483 LOC
- Test suite comprehensive: 40 files, 736+ methods, 11,922 LOC
- Internal testing with 5-10 beta testers (ongoing)
- Performance profiling (memory, CPU, battery) ongoing
- Final bug fixes and polish (daily)
- Audio file replacement (placeholder → real MP3s) - pending
- Timber logging validation - complete
- JaCoCo coverage report (baseline 53.56% biz/ layer, target >= 80%)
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

## Phase 1: Production Launch (Late January 2026)

**Objectives**:
- Deploy to Google Play Store (internal testing track first)
- Replace mock questions with real Vietnamese quiz data
- Finalize all UI/UX based on beta feedback

**Key Tasks**:
- [ ] Integrate real Vietnamese question database (50+ questions, 3+ categories)
- [ ] Migrate mock questions → production questions
- [ ] Final round of security testing
- [ ] Prepare Play Store listing (screenshots, descriptions, metadata)
- [ ] Setup Firebase Crashlytics for production monitoring
- [ ] Implement automatic crash reporting
- [ ] Configure Sentry or similar for production analytics

**Deliverables**:
- v1.0.0 release build
- Google Play Store listing with final metadata
- User documentation (FAQ, tutorials)
- Privacy policy & terms of service
- App Store graphics (icon, screenshots, feature images)

**Success Metrics**:
- Play Store submission approved
- Crash-free sessions >= 99.5%
- Question load latency < 500ms
- User login flow < 2 seconds

---

## Phase 2: Post-Launch Enhancements (February 2026+)

**Success Metrics**:
- Crash-free rate >= 99.5%
- Average session >= 5 minutes
- Day-7 retention >= 30%
- App store rating >= 4.0 stars (500+ reviews)
- Daily active users (DAU) >= 100 by end of February

### Sprint 1: Analytics & Monitoring
- [ ] Firebase Analytics integration (event tracking, user funnels)
- [ ] Custom event tracking (game starts, completions, lifeline usage, errors)
- [ ] Leaderboard data aggregation & trending analysis
- [ ] User engagement metrics dashboard (retention, session duration)
- [ ] Crash reporting & monitoring (Crashlytics, Sentry)

### Sprint 2: Advanced Features
- [ ] Daily challenges system (rotating challenge questions)
- [ ] Streak tracking (consecutive game wins, win rewards)
- [ ] Friend leaderboards & head-to-head challenges
- [ ] Social sharing (social media integration, friend invites)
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
| **Beta Testing + Agents** | Jan 5-31, 2026 | 1.0.0-alpha | Complete (Jan 22: Phase 01 ✅) |
| **Agent Skills Development** | Jan 22-25, 2026 | 1.0.0-alpha | Complete (Jan 22: Phase 02 ✅) |
| **Production Launch** | Late January 2026 | 1.0.0 | Ready - pending final QA |
| **Analytics Sprint** | Early February 2026 | 1.1.0 | Planned |
| **Features Sprint** | February 2026 | 1.2.0 | Planned |
| **Localization** | March 2026 | 1.3.0 | Planned |
| **Monetization** | March/April 2026 | 2.0.0 | Planned |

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

## Next Steps (Immediate - Jan 16-31, 2026 Beta Completion)

1. **Beta Testing Completion**
   - Recruit 5-10 beta testers (if not done)
   - Distribute APK via internal testing track
   - Collect feedback on gameplay, UI/UX, performance
   - **Target**: Zero critical bugs by Jan 25

2. **Production Audio Integration**
   - Replace 9 placeholder MP3 files with real audio
   - Test playback on API 26 & 36 devices
   - Validate SoundPool + MediaPlayer initialization
   - **Target**: Complete by Jan 20

3. **Vietnamese Question Database**
   - Finalize 50+ production Vietnamese questions (3+ categories)
   - Design content validation rules
   - Prepare data migration script
   - **Target**: Database ready by Jan 22

4. **Performance & JaCoCo Profiling**
   - Run `./gradlew jacocoTestDebugUnitTestReport` (target 80%+ coverage)
   - Profile memory on API 26 device (target < 300MB)
   - Benchmark cold startup (target < 3s)
   - **Target**: Report by Jan 23

5. **Production Launch Preparation**
   - Setup Play Store developer account (if needed)
   - Prepare release signing keys
   - Configure ProGuard/R8 rules
   - Create store listing graphics & descriptions
   - **Target**: Ready for submission by Jan 28

6. **Documentation Freeze**
   - Verify all 9 doc files accurate vs codebase (all ≤800 LOC)
   - Final review of API documentation
   - Finalize CLAUDE.md guidelines
   - **Target**: Complete by Jan 17

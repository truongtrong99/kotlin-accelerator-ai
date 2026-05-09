# Project Roadmap & Development Status

## Current Status (as of May 2026)

| Phase | Status | Completion |
|-------|--------|-----------|
| **MVP (Game + Auth)** | Complete | 100% |
| **Premium Subscription** | Complete | 100% |
| **Daily Challenges** | Complete | 100% |
| **Leaderboard (Local + Global)** | Complete | 100% |
| **Paywall UI** | Complete | 100% |
| **AI Hints (Gemini + Local)** | Complete | 100% |
| **Achievements System** | Complete | 100% |
| **Settings & Notifications** | Complete | 100% |
| **KTA AI Tooling (Agents + Skills)** | Complete | 100% |

**Overall Product Maturity:** Production-ready, actively maintained

---

## Completed Phases

### Phase 1: Game Core (Game Feature, DRE-KT FSM) ✓
- GameStateMachine pure reducer (19 action handlers)
- 5-state phase machine (NotStarted, Playing, Answered, GameOver, Victory)
- 8-state UI overlay system
- 6 side-effect handlers (timer, feedback, analytics, navigation, overlay, stats)
- Game async operation executor (load, process answer, lifelines)
- Money ladder with difficulty scaling
- 3 lifelines: audience poll, 50/50, AI hint (phone-a-friend)
- Game history tracking + repository persistence
- Real-time countdown timer (configurable per level)
- Win/lose/walk-away endings with score display

### Phase 2: Authentication (Menu Feature) ✓
- Email/password sign-up + sign-in
- Google OAuth (Android credentials API)
- Password reset + OTP verification
- Session persistence (Supabase + DataStore)
- User profile management
- Sign-out + account deletion

### Phase 3: Premium Subscription (Paywall Feature) ✓
- RevenueCat integration
- Monthly/yearly tiers (configurable in RevenueCat dashboard)
- In-app purchase via Google Play Billing
- Purchase restore on app reinstall
- Subscription status tracking (StateFlow)
- Paywall UI with tier display + pricing

### Phase 4: Premium Features (Gating) ✓
- Daily challenges (1 free game per 24h, unlimited for premium)
- Advanced analytics (win rate, time-per-question breakdowns)
- AI hints (Gemini API primary, local fallback)
- PremiumGateConfig for feature gating

### Phase 5: Leaderboard & Achievements ✓
- Global leaderboard (Supabase PostgREST)
- Local game history
- Leaderboard caching (5min TTL) + refresh
- 12 achievement badges (consistency, performance, milestone)
- Achievement tracking + unlock notifications

### Phase 6: UI/UX Polish ✓
- Material 3 design system integration
- 69 Qzds* reusable components
- Smooth animations (all state transitions animated)
- Dark mode support (system detection + manual toggle)
- Accessibility (48dp touch targets, TalkBack labels)
- Theme tokens (color, spacing, typography, elevation, motion)

### Phase 7: Testing & Quality ✓
- Unit tests (JUnit 4 + MockK + Turbine)
- 65%+ code coverage on app module
- Integration tests (game flow, auth flow)
- Detekt static analysis (warning-only)
- JaCoCo coverage enforcement

### Phase 8: Deployment & CI/CD ✓
- GitHub Actions workflow (build, test, upload)
- Signed APK/AAB generation
- Play Store submission pipeline
- Firebase Analytics + Crashlytics
- RevenueCat dashboard monitoring

### Phase 9: KTA AI Tooling ✓
- Canonical `ai/kta` source for `kta-*` skills and agents
- Platform tool maps for Claude and Codex tool capability rendering
- `kta-install` installers for Claude, Codex, or both platforms; Bash also refreshes the external `dre-integrate` skill for both
- Backward-compatible Claude installer entrypoints
- Codex generation from canonical source, not `.claude`

---

## Known Gaps & Not Yet Scheduled

### Feature Gaps
1. **Leaderboard Filtering** — Filter by friends, region, category (feature registered but not wired)
2. **Game Resume** — Continue interrupted game after app kill (session recovery not implemented)
3. **Multiplayer/Live Quiz** — Real-time quiz with other players (WebSocket + Firebase Realtime needed)
4. **Offline Mode** — Full game playability without network (partial support only)
5. **Subscription Promotions** — Discount codes, trial periods, seasonal offers (RevenueCat integrations exist, not exposed in UI)
6. **AI Hint Expansion** — Multi-language hints, audio explanations, hint history (basic single-hint working)

### Platform Gaps
1. **Android TV Adaptation** — Compose TV layouts, large-screen navigation
2. **Wearable Support** — Android Watch quiz app (not planned)
3. **iOS Port** — (Out of scope, Android-only)

### Analytics Gaps
1. **Detailed Session Tracking** — Session ID, feature usage funnels, retention cohorts
2. **A/B Testing Framework** — Remote config-driven experiments
3. **Custom Dashboard** — Beyond Firebase defaults

### Observability Gaps
1. **Performance Monitoring** — Detailed startup/runtime metrics via Firebase Performance
2. **Error Analytics** — Exception categorization + root cause analysis
3. **User Behavior Cohorts** — Segmentation (free vs premium, engagement levels)

---

## Future Roadmap (Planned, Not Yet Started)

### Next Phase: Subscription Enhancements

**Estimated Timeline:** Q3 2026

**Features:**
- Subscription promotions UI (discount codes, promo periods)
- Free trial flows (7-day, 14-day options)
- Subscription management (pause, resume, upgrade/downgrade)
- Retention messaging (lapsed user re-engagement)

**Dependencies:**
- RevenueCat API review (promotions, trial eligibility)
- UX design for promo code entry
- Analytics tracking for trial conversions

**Acceptance Criteria:**
- User can enter promo code in paywall
- Trial eligibility checked on first launch
- Lapsed users see re-engagement offer 7 days post-cancellation

### Phase: Multiplayer Live Quiz

**Estimated Timeline:** Q4 2026

**Features:**
- Live quiz lobby (invite friends, random matchmaking)
- Real-time answer synchronization (WebSocket)
- Leaderboard for live matches
- Multiplayer achievements + badges

**Tech Stack:**
- Firebase Realtime Database (or Supabase Realtime)
- WebSocket + Ktor for signaling
- DRE-KT state for multiplayer FSM

**Acceptance Criteria:**
- Two players can join same lobby
- Answers sync within 500ms
- Live leaderboard updates without jank

### Phase: Android TV Support

**Estimated Timeline:** 2027 Q1

**Features:**
- Compose TV layouts (large screens, dpad navigation)
- Remote control navigation (D-pad, OK button)
- TV-optimized fonts + touch targets
- Gamepad support (optional: physical gamepads for accessibility)

**Acceptance Criteria:**
- Full game playable on Android TV emulator
- Navigation works via D-pad only
- No touch required (dpad + OK)

### Phase: Advanced Analytics Dashboard

**Estimated Timeline:** 2027 Q2

**Features:**
- Custom admin dashboard (Django/Next.js)
- Real-time user metrics (DAU, MAU, session duration)
- Revenue tracking (MRR, LTV, churn rate)
- Feature usage analytics (question categories, lifeline usage)
- Cohort analysis (retention by signup date, subscription tier)

**Acceptance Criteria:**
- Admin can view daily active users
- Revenue reports generated automatically
- Subscription churn visible in dashboard

---

## Maintenance & Patch Schedule

### Current Maintenance Cadence

| Cadence | Type | Examples |
|---------|------|----------|
| **Weekly** | Security patches, urgent bugfixes | Kotlin compiler updates, critical security fixes |
| **Bi-weekly** | Dependency updates | AGP, Compose, Koin, Firebase versions |
| **Monthly** | Feature releases | New achievements, leaderboard improvements, UI refinements |
| **Quarterly** | Major updates | New game modes, subscription tier changes, multiplayer setup |

### Dependency Update Policy

- **Kotlin/AGP:** Update quarterly (follow Android stability guarantees)
- **Compose/Material 3:** Update monthly (follow Material releases)
- **Firebase/Supabase:** Update quarterly (follow breaking change announcements)
- **Libraries:** Update on-demand (security > features)

### Supported Versions

| Version | Release Date | Support Until | Status |
|---------|--------------|---------------|--------|
| 1.0.x | Jan 2026 | Jun 2026 | Legacy |
| 1.1.x | May 2026 | Oct 2026 | Current |
| 1.2.x | Planned Q3 | Q1 2027 | Planned |

---

## Known Technical Debt

| Item | Severity | Effort | Notes |
|------|----------|--------|-------|
| CLAUDE.md version drift (Compose 2025.12.01 vs actual 2026.01.00) | Low | 15min | Update docs on next sync |
| Leaderboard filtering not wired | Medium | 4h | Feature exists in domain, UI not integrated |
| Game resume after kill | Medium | 8h | Session recovery logic needed in ViewModel |
| Offline question cache | Low | 6h | DataStore proto schema needed |
| Analytics cohort tracking | Low | 4h | Custom Firebase events + dashboard queries |
| Multiplayer design spec | High | 2 weeks | Architecture decision needed (WebSocket vs Firebase) |

---

## Success Metrics & KPIs

### Product Metrics

| Metric | Target | Current* | Method |
|--------|--------|---------|--------|
| Daily Active Users (DAU) | 500+ | TBD | Firebase Analytics |
| Monthly Active Users (MAU) | 2000+ | TBD | Firebase Analytics |
| Avg Session Duration | 10+ min | TBD | Firebase Analytics |
| Daily Challenge Completion | 40%+ | TBD | Custom event tracking |
| Subscription Conversion | 8-12% | TBD | RevenueCat dashboard |
| Churn Rate (Premium) | < 5% monthly | TBD | RevenueCat dashboard |
| Retention Day 1 | 60%+ | TBD | Firebase Analytics |
| Retention Day 7 | 30%+ | TBD | Firebase Analytics |

*Current metrics not measured yet (tracking infrastructure in place, early-stage product)

### Technical Metrics

| Metric | Target | Method |
|--------|--------|--------|
| App Start Time | < 3s | Profiler + Firebase Performance |
| Question Load | < 500ms | Repository benchmarks |
| 60 FPS Animations | 100% | Android Profiler, visual inspection |
| Crash-Free Sessions | 99.5%+ | Firebase Crashlytics |
| Test Coverage (app) | 65%+ | JaCoCo reports |
| Build Time | < 2min | Gradle profiler (--profile) |

---

## Stakeholder Communication

### Release Notes Template

**Version X.Y.Z — Release Date**

**New Features:**
- [ Feature 1 description ]
- [ Feature 2 description ]

**Improvements:**
- [ Performance improvement ]
- [ UI refinement ]

**Bug Fixes:**
- [ Critical bug ]
- [ User-reported issue ]

**Known Issues:**
- [ Known limitation ]

**Migration Notes (if any):**
- [ Breaking change explanation ]
- [ User action required ]

### Update Frequency

- **In-app notifications:** On app launch if new version available
- **Email newsletter:** Monthly (feature highlight)
- **GitHub releases:** On every version tag
- **Play Store notes:** On every production release

---

## Architecture Evolution

### Past Decisions
- **DRE-KT adoption:** Chose pure reducer pattern over Redux/Redux-Kotlin for determinism + testability
- **Dynamic features:** Decided to make game/menu/paywall dynamic modules for modularity + A/B testing
- **Supabase over Firebase Realtime:** Simpler query interface + RLS for privacy

### Future Decisions Pending

| Decision | Options | Target Decision Date | Notes |
|----------|---------|---------------------|-------|
| Multiplayer sync tech | Firebase Realtime vs Supabase Realtime vs Custom WebSocket | Q3 2026 | Performance vs cost tradeoff |
| Offline persistence strategy | Room database vs DataStore proto vs hybrid | Q4 2026 | Complexity vs functionality |
| Admin dashboard stack | Django + Postgres vs Next.js + Firebase | 2027 Q1 | Maintenance burden vs flexibility |

---

## Risk Register

| Risk | Probability | Impact | Mitigation |
|------|------------|--------|-----------|
| Supabase outage (auth/DB) | Medium | High | Graceful degradation, cached questions, local session |
| RevenueCat service disruption | Low | Medium | Local purchase validation fallback (future) |
| Google Play policy violation | Low | High | Legal review of privacy policy, compliance audit |
| Gemini API price spike | Low | Medium | Local AI fallback + usage throttling |
| High latency on leaderboard queries | Medium | Low | Materialized views + Redis caching (future) |
| Negative user reviews (game difficulty) | Medium | Low | Difficulty balancing analytics, UX testing |

---

## Resource Allocation

### Current Team

- **Maintainer:** Dan Tech Academy (1 developer)
- **Capacity:** ~40% active development, 60% maintenance/support

### Planned Hiring (If Funded)

- **Android Developer:** For multiplayer feature development (Q3 2026)
- **DevOps Engineer:** For infrastructure scaling, CI/CD improvements (2027)
- **Product Manager:** For roadmap prioritization, user research (2027)

---

## Funding & Monetization Strategy

### Current Model

- **Subscription Revenue:** Primary (monthly/yearly tiers via RevenueCat)
- **Ads:** Not implemented (no interstitial ads, respects user experience)
- **Course Sales:** Educational material bundled with app

### Revenue Targets

| Year | Target | Model |
|------|--------|-------|
| 2026 | $5K MRR | Premium subscriptions (50+ users) |
| 2027 | $20K MRR | Premium + partnerships (200+ users) |
| 2028+ | $100K MRR | Enterprise licenses + team plans |

---

## Communication Channels

- **GitHub Issues:** Bug reports, feature requests
- **Email:** danhtran.developer@gmail.com (support)
- **Discord/Slack:** (Not yet active, planned for Q3 2026)
- **Twitter/Social:** (Not active, planned for marketing)

---

## Changelog Archive

**Unreleased** (May 7, 2026)
- Smooth game answer entry, question transition, timer pulse, lifeline button, and reward amount animations
- Reduce harsh glitch/reveal motion in game answer and money components
- Limit lifeline gradient animation work to enabled gradient buttons

**v1.1.0** (May 2, 2026)
- Add paywall feature + RevenueCat integration
- Improve game state machine documentation
- Update Material 3 tokens for consistency
- Fix leaderboard sync race condition
- Add 2 new achievements (premium tier)

**v1.0.5** (April 2026)
- Fix audio playback on device restart
- Improve offline question caching
- Update Supabase to 3.3.0
- Fix dark mode theme inconsistencies

**v1.0.0** (January 2026)
- Initial release
- Game feature with DRE-KT FSM
- Authentication (email + Google OAuth)
- Leaderboard, achievements, daily challenges
- 69 Qzds components, Material 3 design
- Firebase Analytics + RevenueCat setup

---

## Glossary

- **DAU:** Daily Active Users
- **MAU:** Monthly Active Users
- **MRR:** Monthly Recurring Revenue
- **LTV:** Lifetime Value (average revenue per user over subscription duration)
- **Churn:** Percentage of users who cancel subscription in given period
- **Cohort:** Group of users segmented by signup date, tier, or behavior
- **DRE-KT:** Deterministic Reducer Engine for Kotlin (state management library)
- **FSM:** Finite State Machine (game phases: NotStarted, Playing, Answered, GameOver, Victory)
- **RLS:** Row-Level Security (Supabase policies for user data isolation)
- **AAB:** Android App Bundle (preferred Play Store format)
- **APK:** Android Package (direct install format, legacy)

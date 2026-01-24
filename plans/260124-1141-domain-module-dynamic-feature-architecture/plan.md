---
title: "Domain Module DFM Architecture Assessment"
description: "Architectural analysis of domain layer in dynamic feature modules"
status: completed
priority: P2
effort: 1h
branch: dynamic-feature-modules
tags: [architecture, modularization, dfm, domain]
created: 2026-01-24
---

# Domain Module DFM Architecture Assessment

## Verdict: CURRENT ARCHITECTURE IS CORRECT

**Do NOT deliver domain TO dynamic feature modules. Keep domain as shared library.**

Your current setup is architecturally sound. DFMs correctly depend on `:domain` as a shared library module.

---

## Architecture Analysis

### Current State (Correct)
```
:feature:game (DFM)  ──┐
:feature:menu (DFM)  ──┼──> :domain (library) ──> :data ──> :core
:feature:leaderboard ──┤
:feature:settings    ──┘
```

### Why This Is Right

| Criteria | Domain as Library | Domain IN DFM |
|----------|-------------------|---------------|
| Cross-feature reuse | YES - all features access | NO - circular deps |
| Stateless business logic | Preserved | Violates DFM purpose |
| Play Store constraints | Compliant | Risk of rejection |
| Dependency direction | Clean (Feature→Domain) | Broken |
| Compile time | Fast (lib compiled once) | Slower |

### Key Findings from Research

1. **Domain is cross-feature by nature** - Use cases (SignIn, SyncProfile, GameManager) serve multiple features
2. **DFM purpose is feature delivery** - Not shared business logic
3. **Google's pattern**: Feature → Data → Domain → Core (strict hierarchy)
4. **No circular risk** - DFMs CAN depend on library modules freely

---

## Current Domain Module Review

**34 files, proper library structure:**
- `di/DomainModule.kt` - Koin setup (correct location)
- `manage/game/*` - Game orchestration (GameManager, CurrentGameSession)
- `manage/user/*` - User profile management
- `usecase/*` - Auth/profile use cases
- `repo/lifeline/*` - Lifeline helper
- `util/*` - GameConfig, Timer, Calculator

**Dependencies**: `:core`, `:data`, `:secrets` - appropriate for domain layer.

---

## Recommendations (Minor Improvements)

1. **No changes required** - Current architecture follows best practices
2. **Optional**: Move `notification/*` to `:core` if used by multiple non-domain modules
3. **Optional**: Extract `repo/` interfaces to `:core` for stricter dependency inversion

---

## Summary

| Question | Answer |
|----------|--------|
| Is domain in DFM a good architecture? | **NO** |
| Is current setup (domain as library) correct? | **YES** |
| Any changes needed? | **NONE** |

---

## Validation Summary

**Validated:** 2026-01-24
**Questions asked:** 5

### User's Actual Concern
- **Feature isolation** - Some features (like game) have domain code that other features don't need
- User wants to isolate game-specific logic (GameManager, Lifelines, CurrentGameSession) to `:feature:game`

### Confirmed Decisions

| Decision | User Choice |
|----------|-------------|
| Domain as shared library | KEEP - architecture is correct |
| Notifications placement | Keep in `:domain` - only used by `:app` |
| CurrentGameSession | MOVE to `:feature:game` |
| GameManager, Lifelines | MOVE to `:feature:game` |
| Cross-feature game access | Not needed - features are independent |

### Revised Architecture Assessment

**Original verdict stands with refinement:**
- Domain should remain a shared library module (NOT a DFM)
- However, **game-specific logic can move to `:feature:game`**

**Proposed structure:**
```
:domain (shared library)
├── usecase/auth/*     ← Shared across features
├── usecase/profile/*  ← Shared across features
├── manage/user/*      ← Shared across features
└── notification/*     ← Used by :app

:feature:game (DFM)
├── domain/            ← Game-specific domain
│   ├── GameManager
│   ├── GamePhase, UIOverlay
│   ├── CurrentGameSession
│   ├── Lifelines
│   └── AnswerProcessor
└── ui/
```

### Action Items
- [x] Create phase file for migrating game logic to `:feature:game`
- [x] Update DomainModule.kt to remove game-specific bindings
- [x] Create `:feature:game` internal DI module for game components

## Implementation Phases

| Phase | Status | Description |
|-------|--------|-------------|
| [Phase 01](phase-01-migrate-game-domain-to-feature.md) | COMPLETE | Move 22 game-specific files from :domain to :feature:game |

---

## References

- [research/researcher-01-domain-dfm-architecture.md](research/researcher-01-domain-dfm-architecture.md)
- [reports/researcher-02-dfm-dependency-constraints.md](reports/researcher-02-dfm-dependency-constraints.md)
- [Android: Domain Layer Architecture](https://developer.android.com/topic/architecture/domain-layer)
- [Android: Common Modularization Patterns](https://developer.android.com/topic/modularization/patterns)

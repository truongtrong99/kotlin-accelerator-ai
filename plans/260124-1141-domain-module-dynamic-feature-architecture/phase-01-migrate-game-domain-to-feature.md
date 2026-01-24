---
title: "Migrate Game Domain to :feature:game"
status: completed
priority: P2
effort: 2h
completed: 2026-01-24
---

# Phase 01: Migrate Game Domain to :feature:game

## Context Links
- Parent: [plan.md](plan.md)
- Research: [researcher-01-domain-dfm-architecture.md](research/researcher-01-domain-dfm-architecture.md)

## Overview

Move game-specific domain logic from `:domain` to `:feature:game`. This isolates game logic within the game DFM while keeping shared domain (auth, user, profile) in `:domain`.

## Files to Move (17 files)

### From `:domain/manage/game/` → `:feature:game/domain/`
1. `GameManager.kt` (interface)
2. `GameManagerImpl.kt` (implementation)
3. `GamePhase.kt` (sealed class)
4. `GamePhaseTransitions.kt`
5. `UIOverlay.kt`
6. `CurrentGameSession.kt`
7. `SessionData.kt`
8. `TimerData.kt`
9. `AnswerProcessor.kt`
10. `AnswerRevealState.kt`
11. `OverlayController.kt`
12. `OverlayQueueManager.kt`
13. `QueuedOverlay.kt`
14. `AIAssistantData.kt`
15. `MoneyLadderLevel.kt`

### From `:domain/repo/lifeline/` → `:feature:game/domain/lifeline/`
16. `Lifeline.kt`
17. `LifelineHelper.kt` (interface)
18. `DefaultLifelineHelper.kt` (implementation)

### From `:domain/util/` → `:feature:game/domain/util/`
19. `GameTimer.kt`
20. `GameConfig.kt`
21. `MoneyCalculator.kt`

### From `:domain/level/` → `:feature:game/domain/level/`
22. `MoneyLadderConfig.kt`

**Keep in :domain** (shared):
- `usecase/auth/*` - SignIn, SignOut
- `usecase/profile/*` - ObserveUserProfile, SyncUserProfile
- `usecase/state/*` - ObserveAuthState
- `manage/user/*` - UserProfile, UserProfileManager
- `level/RankConfig.kt` - Used by user profile
- `notification/*` - Used by :app
- `di/DomainModule.kt` - Will be updated

## Implementation Steps

### Step 1: Create target directories
```
feature/game/src/main/kotlin/com/creative/aiquiz/feature/game/domain/
├── manage/
├── lifeline/
├── util/
└── level/
```

### Step 2: Move files with package update
Update package declarations from:
- `com.creative.aiquiz.domain.manage.game` → `com.creative.aiquiz.feature.game.domain.manage`
- `com.creative.aiquiz.domain.repo.lifeline` → `com.creative.aiquiz.feature.game.domain.lifeline`
- `com.creative.aiquiz.domain.util` → `com.creative.aiquiz.feature.game.domain.util`
- `com.creative.aiquiz.domain.level` → `com.creative.aiquiz.feature.game.domain.level`

### Step 3: Update DomainModule.kt
Remove game-specific bindings:
- Remove: GameManager, GameManagerImpl
- Remove: GameTimer, LifelineHelper, DefaultLifelineHelper
- Remove: AnswerProcessor, OverlayController, OverlayQueueManager
- Keep: UserProfileManager, all UseCases

### Step 4: Update GameFeatureModule.kt
Add game domain bindings:
```kotlin
internal val gameFeatureModule = module {
    // Game utilities
    factory { GameTimer(get()) }
    single<LifelineHelper> { DefaultLifelineHelper(get()) }

    // Game state management
    factory { AnswerProcessor() }
    factory { OverlayQueueManager() }
    factory { OverlayController(get()) }
    factory<GameManager> {
        GameManagerImpl(
            questionRepository = get(),
            lifelineHelper = get(),
            answerProcessor = get(),
            overlayController = get(),
            dispatchers = get(),
            gameTimer = get(),
            userProfileManager = get()
        )
    }

    // ViewModel
    viewModel { GameViewModel(...) }
}
```

### Step 5: Update imports across codebase
Files that import from moved packages need import updates.

### Step 6: Verify compilation
```bash
./gradlew :feature:game:assembleDebug
./gradlew :domain:assembleDebug
```

## Todo List

- [ ] Create domain directories in :feature:game
- [ ] Move 22 game-specific files
- [ ] Update package declarations
- [ ] Update DomainModule.kt (remove game bindings)
- [ ] Update GameFeatureModule.kt (add game bindings)
- [ ] Fix import statements
- [ ] Verify compilation passes
- [ ] Run existing tests

## Success Criteria

1. `:domain` contains only shared logic (auth, user, profile, notification)
2. `:feature:game` contains all game-specific domain logic
3. Both modules compile successfully
4. All existing tests pass
5. No circular dependencies

## Risk Assessment

| Risk | Mitigation |
|------|------------|
| Missing imports | IDE refactoring + grep verification |
| DI graph breaks | Test Koin graph at runtime |
| Circular deps | Check module dependencies before move |

## Security Considerations

None - internal refactoring, no API changes.

---
title: Game Screen Compose Refactor
date: 2026-06-27 09:46 +07
severity: Low
component: Feature game screen Compose UI
status: Resolved
---

# Game Screen Compose Refactor

## Context

`GameScreenCompose` in `feature/game/src/main/kotlin/com/creative/kta/feature/game/screen/GameScreenCompose.kt` was refactored into a smaller same-file composable structure. The public API did not change. The file now splits into `GameScreenBackground`, `GameScreenCenterContent`, `GameScreenAnswerOptions`, `GameScreenAnswerOptionItem`, `GameScreenFeatureBar`, and `GameScreenTopControls`.

## What Changed

The goal was not to redesign the screen, only to stop one composable from carrying the whole UI tree. The screen-owned haze state stayed in place, and the answer animation behavior still uses the existing `key`/`remember`/`LaunchedEffect` flow. Callback payloads and top/bottom layout semantics were preserved exactly, so this is a structural refactor, not a behavioral rewrite.

## The Brutal Truth

This kind of refactor is boring until it breaks animation timing or event wiring, and then it becomes a wasteful debugging session. The screen had started to accumulate too much responsibility in one function, which made every future change riskier than it needed to be.

## Technical Details

The source file stayed under the same public entry point, but private composables now own the background, center content, answer options, feature bar, and top controls. Validation passed cleanly with `./gradlew :feature:game:compileDebugKotlin`, `./gradlew :feature:game:testDebugUnitTest`, and `git diff --check`. Code review found no issues.

## What We Tried

I kept the public API untouched instead of introducing new screen wrapper types or moving pieces into new files. Those options would have added indirection without improving the behavior that actually matters here. The same-file private split was the simplest way to improve readability while keeping the screen’s state and layout contracts intact.

## Root Cause Analysis

The root problem was file-level bloat, not broken logic. `GameScreenCompose` had become a grab bag of layout, state coordination, animation triggers, and callback plumbing. That makes the code harder to scan and easier to regress, especially around the `answer` transition path.

## Lessons Learned

When a Compose screen owns both state and multiple visual regions, split by responsibility before the file turns into a maintenance trap. Keep state close to the UI that owns it, but do not keep every layout concern in one top-level composable just because the public API is stable.

## Next Steps

No follow-up is blocked. If this screen changes again, the next decision should be whether any of the private composables are stable enough to extract into shared feature-local components, but only if real reuse appears.

**Status:** DONE
**Summary:** Refactored `GameScreenCompose` into smaller same-file composables, preserved all screen behavior and API contracts, and validated the result with compile, unit tests, and diff checks.
**Concerns/Blockers:** None.

---
title: Game Screen Compose Multi-File Split
date: 2026-06-27 10:16 +07
severity: Low
component: Feature game screen Compose UI
status: Resolved
---

# Game Screen Compose Multi-File Split

## Context

`feature/game/src/main/kotlin/com/creative/kta/feature/game/screen/GameScreenCompose.kt` was reduced to a 38-line public root composable. The runtime UI moved into `GameScreenBackground.kt`, `GameScreenCenterContent.kt`, `GameScreenAnswerOptions.kt`, `GameScreenFeatureBar.kt`, and `GameScreenTopControls.kt`, with previews split into three dedicated files.

## What Happened

The screen finally got split into file-level pieces without changing the public `GameScreenCompose(...)` API. The root composable still owns the haze state, and the answer animation path still relies on the same `key`/`remember`/`LaunchedEffect` behavior. Callback payloads and top/bottom layout semantics were preserved, so this was a structural cleanup, not a behavior change.

## The Brutal Truth

The old file was doing too much and every tiny change had started to feel like defusing a device with no diagram. This kind of refactor is annoying because it only looks simple after the fact; before that, one missed state handoff can silently break animation timing or input wiring.

## Technical Details

Validation passed cleanly: `./gradlew :feature:game:compileDebugKotlin`, `./gradlew :feature:game:testDebugUnitTest`, and `git diff --check`. Code review found no regressions. `docs-manager` also confirmed there was no evergreen docs or changelog update needed for this split.

## What We Tried

The split stayed inside the existing feature module instead of introducing a new shared layer or changing the public API. That avoided extra indirection and kept the state that actually matters close to the screen that owns it.

## Root Cause Analysis

The root cause was plain file bloat. `GameScreenCompose` had accumulated layout, animation coordination, and callback plumbing in one place, which made the screen harder to reason about and easier to accidentally break.

## Lessons Learned

When a Compose screen starts mixing multiple regions plus stateful animation logic, split it before the file becomes a maintenance tax. Keep the public API stable, but do not confuse stability with a reason to keep everything in one file.

## Next Steps

No follow-up is blocked. If the screen changes again, the next decision should be reuse-driven only: extract further only when a second caller actually appears.

**Status:** DONE
**Summary:** Split `GameScreenCompose` into a small root composable plus runtime and preview files, preserved state and animation behavior, and validated the result with compile, tests, diff checks, and review.
**Concerns/Blockers:** None.

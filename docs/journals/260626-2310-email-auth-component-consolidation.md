# Email Auth Component Consolidation

**Date**: 2026-06-26 23:10
**Severity**: Low
**Component**: Menu email auth dialog stack
**Status**: Resolved

## What Happened

We collapsed the `MenuEmailAuthDialog -> QzdsEmailAuthDialog -> QzdsEmailAuthForm` chain into one active shared component: `QzdsEmailAuthDialog`. `MenuDialogLayer` now maps `MenuDialogState.EmailAuth` directly to `QzdsEmailAuthUiState` and renders the dialog without the wrapper hop. The dialog itself now owns the former form state and content while keeping the public signature stable.

## Decision

This stack had turned into wrapper-only composition. Nothing was technically broken, but the extra layer made the auth flow harder to reason about and easier to duplicate later. The cleanup stayed narrow because auth state has security-sensitive lifetime rules.

## Technical Details

Deleted wrapper-only files: `MenuEmailAuthDialog.kt` and `QzdsEmailAuthForm.kt`. Preserved the behavior that mattered: email trimming, saveable email state, non-saveable secret fields, mode-change secret clearing, modifier chaining, and the card/helper composition. The shared component kept its public signature, so the menu layer change was a direct substitution instead of an API rewrite.

Validation passed on `./gradlew :ui-components:compileDebugKotlin :feature:menu:compileDebugKotlin`, `./gradlew :ui-components:testDebugUnitTest :feature:menu:testDebugUnitTest`, and `git diff --check`. Code review came back clean with no findings.

## What We Tried

We considered leaving the wrappers in place and just routing state through them, but that would have preserved the duplication and kept the maintenance tax. We also avoided changing the dialog API, because that would have forced a wider refactor for no functional gain.

## Root Cause Analysis

The root cause was component layering drift. A shared dialog had been wrapped into progressively narrower adapters until the wrappers were doing no real work except forwarding state. That is a bad sign in Compose code: once the wrapper owns no behavior, it is usually just obscuring the real component boundary.

## Lessons Learned

If a wrapper only forwards props and state, delete it unless it is buying a real abstraction. Keep the state owner and renderer close together for auth flows, because splitting them creates unnecessary regression surface.

## Next Steps

Watch for the same pattern in other dialog stacks and collapse wrapper-only components early. No follow-up work is currently blocked on this change.

**Status:** DONE
**Summary:** Consolidated the email auth dialog stack into one shared component, removed wrapper-only files, and kept the existing behavior intact.
**Concerns/Blockers:** None.

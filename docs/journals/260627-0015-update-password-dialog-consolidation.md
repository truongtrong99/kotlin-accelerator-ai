---
title: Update Password Dialog Consolidation
date: 2026-06-27 00:15 +07
severity: Low
component: Menu update-password dialog stack
status: Resolved
---

# Update Password Dialog Consolidation

## Context

We collapsed the update-password flow from `MenuUpdatePasswordDialog -> QzdsUpdatePasswordDialog -> QzdsUpdatePasswordForm` into a single renderer path. `MenuDialogLayer` now maps `MenuDialogState.UpdatePassword` directly to `QzdsUpdatePasswordUiState` and calls `QzdsUpdatePasswordDialog` inside `DialogHazeBox`.

## What Changed

`MenuUpdatePasswordDialog.kt` was deleted, and the private `QzdsUpdatePasswordForm` handoff was removed by inlining its content into `QzdsUpdatePasswordDialog`. The public dialog signature stayed stable, so this was a structural cleanup, not an API rewrite. Behavior stayed intact: `rememberSaveable` password state, loading/error/success UI, IME submit, button submit, cancel, backdrop dismiss, and the existing module boundaries.

## Validation

Validation was clean: compile passed, focused tests passed, `git diff --check` passed, and code review found no issues. That matters here because the risk was silent behavior drift in a dialog path that looks trivial until state handling or dismissal breaks.

## Decisions

I kept the public `QzdsUpdatePasswordDialog` API unchanged instead of threading a new wrapper layer through the menu stack. The wrapper-only route would have preserved extra indirection for no user-visible gain. Inlining the form content also kept the password state co-located with the UI that owns it, which is the right tradeoff for a modal input flow.

## Next

No follow-up work is blocked on this change. The useful lesson is blunt: once a wrapper stops owning real behavior, it should not survive just to feel architecturally tidy.

**Status:** DONE
**Summary:** Consolidated the update-password dialog stack into one shared dialog path, deleted the wrapper file, and preserved behavior and module boundaries.
**Concerns/Blockers:** None.

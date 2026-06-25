# Email Auth Dialog Performance

**Date**: 2026-06-26 15:23
**Severity**: Medium
**Component**: Compose email auth dialog
**Status**: Resolved

## Context

The email sign-in dialog had the same performance shape as the earlier auth actions issue: multiple `QzdsGameButton` instances inside a modal were still using the full emphasized draw path. That path includes large shadow work, inner shadow, custom ripple, and radial glow.

## Changes

Applied the existing lightweight `QzdsGameButton` path to the email auth submit and back actions. This keeps labels, colors, sizing, bounce feedback, and callbacks unchanged while skipping the expensive emphasized effects for this dialog.

## Validation

Passed focused compile and unit checks for `:ui-components` and `:feature:menu`. Code review found no callback, public API, mode switching, or password state regressions. Docs impact stayed minor: changelog plus completed plan notes.

## Follow-up

If device jank remains, collect frame timing before changing header animation or card chrome. The useful lesson is to reuse the lightweight auth button path for modal action stacks before reaching for broader UI rewrites.

**Status:** DONE
**Summary:** Email auth submit/back actions now use lightweight button rendering, reducing dialog draw cost while preserving behavior.
**Concerns/Blockers:** None.


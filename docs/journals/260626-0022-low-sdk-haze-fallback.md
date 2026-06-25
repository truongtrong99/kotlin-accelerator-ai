# Low SDK Haze Fallback

**Date**: 2026-06-26 00:22
**Severity**: Medium
**Component**: Compose blur/frosted surfaces
**Status**: Resolved

## Context

We centralized all Haze usage behind shared wrappers so the app stops calling Haze directly from feature screens. The real fix was not the refactor itself, it was the SDK gate: API < 30 now skips the actual Haze source/effect path and falls back to a dimmed surface, while API >= 30 keeps the original blur behavior.

## Changes

Replaced direct Haze source/effect call sites across game, menu, settings, onboarding, and `ui-components` with the centralized wrappers. Added `HazeUtilsTest` coverage for the gating behavior on API 29 (`false`) and API 30 (`true`). Updated `docs/design-guidelines.md` and `docs/project-changelog.md` so the fallback is documented instead of being a hidden implementation detail.

## Validation

Validation passed on the touched module compile, `ui-components`/`game`/`menu` unit tests, and `detekt` exited green with only the existing warnings. A direct Haze scan now only finds `HazeUtils.kt`, which is the point.

The ugly gap: API 29 visual smoke was not run. The connected device is API 30 and the emulator command was unavailable, so we have test coverage for the branch logic but not a live low-SDK visual check yet.

## Follow-up

Run an API 29 smoke pass as soon as an emulator or device becomes available, and confirm the dim fallback still reads correctly in the affected screens. If it looks wrong, the next step is tuning the fallback opacity rather than reintroducing direct Haze calls. The main lesson here is that cross-cutting UI effects need a single gate, not a scattered set of call-site assumptions. That was the source of the churn, and it was avoidable.

**Status:** DONE_WITH_CONCERNS
**Summary:** Centralized Haze behind SDK-aware wrappers, kept blur on API 30+, and added unit coverage for the gate. The implementation is validated, but API 29 visual smoke is still missing.
**Concerns/Blockers:** API 29 smoke test not run because no emulator command was available and the connected device is API 30.

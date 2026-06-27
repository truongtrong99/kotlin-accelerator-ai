# Project Changelog

## 2026-06-27

### Added
- Published the public Mobile Action Pro repository at `dan-tech-academy/mobile-action-pro-public` with English and Vietnamese README files, logo, screenshots, course link, and GitHub Release APK asset `mobile-action-pro-v1.0.0.apk`.

### Fixed
- Stabilized small-screen typography by deriving theme `LocalDensity` from `LocalConfiguration.fontScale` and compact screen width so nested `QzdsTheme` wrappers do not compound font scaling.

### Changed
- Consolidated the update-password dialog path so `MenuDialogLayer` renders `QzdsUpdatePasswordDialog` directly inside `DialogHazeBox` and the public dialog now owns the former private form handoff.
- Removed the wrapper-only `MenuUpdatePasswordDialog` layer without changing the public `QzdsUpdatePasswordDialog` contract or the surrounding menu auth flow.

## 2026-06-26

### Fixed
- Reduced auth dialog jank by letting auth action buttons use a lightweight `QzdsGameButton` render path while preserving existing callbacks and default button visuals elsewhere.
- Fixed the email login CTA so it replaces the current auth dialog immediately instead of waiting behind it in the dialog queue.
- Reduced email auth dialog jank by applying the lightweight `QzdsGameButton` render path to its submit and back actions.

### Changed
- Collapsed the email auth dialog entry path so `MenuDialogLayer` calls `QzdsEmailAuthDialog` directly and the shared dialog now owns the former form state/content.
- Inlined the auth dialog's `QzdsAuth` usage into `MenuDialogLayer` and removed the redundant `MenuAuthDialog` wrapper.
- Consolidated auth card outer spacing into `QzdsAuthCard` so `QzdsAuth` no longer owns a padding-only wrapper.
- Replaced the auth dialog's private action wrapper with direct `QzdsGameButton` usage.
- Raised the Haze blur enablement policy to Android SDK 33+ while keeping the dimmed fallback for older devices.
- Consolidated the sign-out dialog path so `MenuDialogLayer` renders `QzdsSignOutConfirm` through `DialogHazeBox` after removing the wrapper-only sign-out dialog layers.

## 2026-06-25

### Changed
- Centralized Haze source/effect usage behind Qzds wrappers so Android SDK below 30 skips real blur and uses a dimmed fallback.
- Updated game, menu, settings, onboarding, and shared dialog surfaces to use the low-SDK visual-effect policy.
- Documented the Haze fallback rule in design guidelines.

## 2026-05-11

### Changed
- Refactored domain/data boundaries so `:domain` owns use cases, abstractions, and shared domain-facing models while `:data` provides concrete implementations.
- Removed direct `:data` dependencies from feature and UI modules after migrating their imports to domain contracts.
- Moved DataStore preference keys into the data-layer implementation so domain local models stay storage-agnostic.
- Moved subscription, user profile, and achievement manager implementations into `:data`, leaving `:domain` with manager contracts, use cases, and domain achievement rules.

## 2026-05-10

### Changed
- Updated `kta-install.sh` to install the external `dre-integrate` skill for both Claude and Codex after successful non-dry-run KTA installs.
- Switched the DRE-KT skill fetch to the upstream README's `gh api` installer flow.
- Documented Bash installer dry-run behavior for the DRE-KT skill install.

## 2026-05-09

### Added
- Added canonical `ai/kta` source tree for `kta-*` skills and agents.
- Added Claude and Codex platform tool maps for tool capability rendering.
- Added `kta-install.sh` and `kta-install.ps1` platform-aware installers.
- Added shared Python renderer modules for Claude and Codex target generation.

### Changed
- Updated Codex generation to read from `ai/kta` instead of treating `.claude` as source.
- Added platform-specific rendering for the Compose developer agent id.
- Regenerated `.claude` and `.codex` `kta-*` targets from canonical source.

### Removed
- Removed legacy `install-skills.sh` and `install-skills.ps1` wrappers.
- Removed tracked Python bytecode artifacts from generated AI tooling outputs.

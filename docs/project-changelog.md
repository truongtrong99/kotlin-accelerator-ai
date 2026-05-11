# Project Changelog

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

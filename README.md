# Kotlin Accelerator

A production-ready Android quiz app ("Who Wants to Be a Millionaire?") built as course material for modern Android development. Master Compose, DRE-KT state management, modular architecture, premium subscriptions, and clean MVVM patterns.

![Course](https://img.shields.io/badge/course-Kotlin%20Accelerator-orange)
![Platform](https://img.shields.io/badge/platform-Android-blue)
![Language](https://img.shields.io/badge/language-Kotlin%202.3.0-purple)

**Stack:** Kotlin 2.3.0 | Compose 2026.01.00 | DRE-KT | Koin | Supabase | Firebase | RevenueCat | Material 3

---

## Install KTA AI Skills And Agents

Repo is private. Authenticate once with [GitHub CLI](https://cli.github.com/), then run the installer from your target project root.

The canonical source lives in `ai/kta/`. The installer renders platform-specific targets from that source and only manages assets whose names start with `kta-*`.

macOS, Linux, or WSL:

```bash
gh api repos/dan-tech-academy/kotlin-accelerator-ai/contents/kta-install.sh \
  -H "Accept: application/vnd.github.raw" | bash
```

Native Windows PowerShell:

```powershell
iex (gh api repos/dan-tech-academy/kotlin-accelerator-ai/contents/kta-install.ps1 `
  -H "Accept: application/vnd.github.raw")
```

By default the Bash installer installs KTA assets for both Claude and Codex. It then installs the external `dre-integrate` skill into both `.claude/skills/` and `.codex/skills/` using the DRE-KT `gh api` installer flow.

Use `--platform` to select KTA asset targets:

```bash
# Claude only
kta-install.sh --platform claude

# Codex only
kta-install.sh --platform codex

# Claude and Codex
kta-install.sh --platform all
```

Use `--dry-run` to preview changes. In dry-run mode, the Bash installer reports the planned `dre-integrate` install but does not download or execute it. Pass `--no-prune` to keep stale custom `kta-*` assets.

Only `kta-*` items are pruned. Non-`kta-*` skills and agents already in your project are left untouched, except the Bash installer refreshes `dre-integrate` from the upstream DRE-KT installer after a successful non-dry-run install.

> **Updating:** re-run the same command. Stale `kta-*` skills and agents get removed and a timestamped backup is auto-written under the target platform directory. Non-`kta-*` assets are not removed.

> **Prerequisites:**
> - `gh auth login` — authenticate GitHub CLI once
> - Or set `GH_TOKEN` for GitHub CLI authentication
> - Your account must have access to `dan-tech-academy/kotlin-accelerator-ai`

## Generate Codex KTA Skills

Codex assets are generated from `ai/kta/`, not by treating `.claude/` as the source of truth.

Run from this repo or any checkout with the canonical source:

```bash
# Preview without writing files
python3 scripts/migrate-claude-to-codex.py --dry-run

# Generate .codex/ and .codex-plugin/plugin.json
python3 scripts/migrate-claude-to-codex.py
```

The generation reads only `ai/kta/skills/kta-*` and `ai/kta/agents/kta-*.md`, then writes:

- `.codex/skills/<skill-name>/SKILL.md`
- `.codex/skills/<skill-name>/agents/openai.yaml`
- `.codex/agents/<agent-name>.toml`
- `.codex-plugin/plugin.json`

Restart Codex so the generated skills and agents are loaded.

### Installed Components

| Component | Type | When to use |
|-----------|------|-------------|
| `kta-idea-pipeline` | Skill | Greenfield ideation — discover → 2 candidates → scope → emit `idea-brief.md`. |
| `kta-prd-pipeline` | Skill | Decompose validated `idea-brief.md` into 4–8 per-feature PRDs with screens. |
| `kta-design-spec` | Skill | Per-screen design specs for Stitch / Figma AI / Claude artifacts (no Kotlin code). |
| `kta-compose-design-tokens` | Skill | Generate 3-layer Compose tokens (Primitive/Semantic/Component) from Stitch, Figma, or Claude design. |
| `kta-module` | Skill | Bootstrap a new Gradle module — library, feature, or dynamic-feature — using project conventions. |
| `kta-compose-optimizer` | Skill | Optimize ONE `@Composable` — recomposition, animation, stability, splits. |
| `kta-unit-test` | Skill | Generate JUnit4 + MockK + Turbine tests for `biz/` layer with coverage + AI edge cases. |
| `kta-code-review` | Skill | Senior Kotlin review — idioms, concurrency, null/exception safety, perf, security; file:line findings. |
| `kta-compose-developer` | Agent | Implement production Jetpack Compose screens/components from token-backed specs. |

Invoke with `/<skill-name>` where supported, or let the active AI platform auto-activate based on the task.

---
## Architecture at a Glance

10 modular layers with 100% Compose UI:

- **:app** — Entry point, WorkManager, RevenueCat init, navigation host
- **:feature:game** — DRE-KT state machine FSM, 6 handlers, lifelines
- **:feature:menu** — Auth flows, quiz selection, settings, leaderboard
- **:feature:paywall** — Premium subscription UI, RevenueCat integration
- **:domain** — 20+ use cases, 3 managers (profile, achievement, subscription)
- **:data** — Supabase, Firebase, DataStore, audio/haptic services
- **:core** — UseCase bases, QzDispatchers, FeatureRegistry discovery
- **:ui-components** — 69 Qzds* reusable components
- **:theme** — Material 3 tokens, 40+ token providers
- **:build-logic** — Convention plugins (library, feature, compose, jacoco, detekt)

See [docs/system-architecture.md](./docs/system-architecture.md) for detailed design.

---
## Getting Started

### Setup

```bash
git clone https://github.com/dan-tech-academy/kotlin-accelerator-ai.git
cd kotlin-accelerator-ai

# Configure credentials (gitignored)
cat > local.properties << EOF
supabase.url=your_supabase_url
supabase.anon.key=your_anon_key
google.server.clientId=your_google_client_id
revenuecat.api.key=your_revenuecat_api_key
premium.gate.enabled=false
EOF

python3 scripts/encode-secrets.py   # Encode secrets for NDK layer
./gradlew clean installDebug        # Build and run
```

### Build Commands

```bash
./gradlew assembleDebug              # Build debug APK
./gradlew test                       # Run all unit tests
./gradlew testDebugUnitTest          # Debug tests only
./gradlew jacocoTestReportAll        # Aggregated coverage
./gradlew :app:jacocoVerification    # 65% minimum enforcement
./gradlew detekt                     # Static analysis
```

## Documentation

Full documentation in [docs/](./docs/):

| File | Purpose |
|------|---------|
| [project-overview-pdr.md](./docs/project-overview-pdr.md) | Product vision, features, target users |
| [codebase-summary.md](./docs/codebase-summary.md) | Module breakdown, file organization, layer patterns |
| [code-standards.md](./docs/code-standards.md) | DRE-KT patterns, Compose conventions, naming, testing |
| [system-architecture.md](./docs/system-architecture.md) | DRE-KT reducer FSM, 7 handlers, feature discovery |
| [design-guidelines.md](./docs/design-guidelines.md) | Material 3 + Qzds tokens, animation rules, components |
| [deployment-guide.md](./docs/deployment-guide.md) | Build, signing, secrets layer, release pipeline |
| [project-roadmap.md](./docs/project-roadmap.md) | Development phases, status, planned features |

## Contributing

Maintained by Dan Tech Academy. Open an issue for bugs, submit PRs for improvements, or star the repo if you find it helpful!

## License

This project is for educational purposes. See individual documentation files for specific licensing terms.

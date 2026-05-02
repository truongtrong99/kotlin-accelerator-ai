# Kotlin Accelerator

A production-ready Android quiz app ("Who Wants to Be a Millionaire?") built as course material for modern Android development. Master Compose, DRE-KT state management, modular architecture, premium subscriptions, and clean MVVM patterns.

![Course](https://img.shields.io/badge/course-Kotlin%20Accelerator-orange)
![Platform](https://img.shields.io/badge/platform-Android-blue)
![Language](https://img.shields.io/badge/language-Kotlin%202.3.0-purple)

**Stack:** Kotlin 2.3.0 | Compose 2026.01.00 | DRE-KT | Koin | Supabase | Firebase | RevenueCat | Material 3

---

## Install Claude Code Skills

Repo is private — install via [GitHub CLI](https://cli.github.com/) one-liner:

```bash
gh api repos/dan-tech-academy/kotlin-accelerator-ai/contents/install-skills.sh \
  -H "Accept: application/vnd.github.raw" | bash
```

Installs 12 skills (android-dfm, kotlin-unit-test, compose-screen-scaffolder, etc.) and 10 agents into your project's `.claude/` directory. Use `--dry-run` to preview, `-y` to skip confirmation (auto-applied when piped).

> **Updating:** re-run the same command. Stale skills get removed and a timestamped backup is auto-written to `.claude/.backup-YYYYMMDD-HHMMSS/`. Pass `--no-prune` to keep custom skills you added locally.

> **Prerequisites:**
> - `gh auth login` — authenticate GitHub CLI once
> - Your account must have access to `dan-tech-academy/kotlin-accelerator-ai`

### Skills Reference

| Skill | When to use |
|-------|-------------|
| `kta-idea-pipeline` | Greenfield ideation — discover → 2 candidates → scope → emit `idea-brief.md`. |
| `kta-prd-pipeline` | Decompose validated `idea-brief.md` into 4–8 per-feature PRDs with screens. |
| `kta-design-spec` | Per-screen design specs for Stitch / Figma AI / Claude artifacts (no Kotlin code). |
| `kta-compose-design-tokens` | Generate 3-layer Compose tokens (Primitive/Semantic/Component) from Stitch, Figma, or Claude design. |
| `kta-module` | Bootstrap a new Gradle module — library, feature, or dynamic-feature — using project conventions. |
| `kta-compose-optimizer` | Optimize ONE `@Composable` — recomposition, animation, stability, splits. |
| `kta-unit-test` | Generate JUnit4 + MockK + Turbine tests for `biz/` layer with coverage + AI edge cases. |
| `kta-code-review` | Senior Kotlin review — idioms, concurrency, null/exception safety, perf, security; file:line findings. |
| `dre-integrate` | Integrate dre-kt (Dispatch → Reduce → Effects). Subcommands: `setup`, `feature <name>`, `migrate`. |

Invoke with `/<skill-name>` or let Claude auto-activate based on the task.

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

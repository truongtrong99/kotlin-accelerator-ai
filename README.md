# Kotlin Accelerator

<p align="center">
  <img src="graphics/kotlin-accelerator-logo.png" width="96" alt="Kotlin Accelerator logo" />
</p>

A production-ready Android quiz app and AI-skill toolkit for Kotlin Accelerator course material.

![Course](https://img.shields.io/badge/course-Kotlin%20Accelerator-orange)
![Platform](https://img.shields.io/badge/platform-Android-blue)
![Language](https://img.shields.io/badge/language-Kotlin%202.3.0-purple)

**Stack:** Kotlin 2.3.0 | Compose | DRE-KT | Koin | Supabase | Firebase | RevenueCat | Material 3

## Project Overview

| Area | Summary |
|------|---------|
| App | Quiz game with leaderboard, profile, settings, premium paywall, audio, haptics, and dynamic feature modules. |
| Architecture | `:app`, `:feature:*`, `:domain`, `:data`, `:core`, `:ui-components`, `:theme`, `:build-logic`. |
| AI assets | KTA skills and agents live in `ai/kta/` and install into Claude, Codex, or both. |
| Config | Real secrets stay in gitignored `local.properties`; sample credentials live in `local.properties.sample.enc`. |

| Screens | | | |
|---------|---------|---------|---------|
| <img src="graphics/Screenshot_20260627_161839.png" width="160" alt="Leaderboard screen" /> | <img src="graphics/Screenshot_20260627_161854.png" width="160" alt="Quiz screen" /> | <img src="graphics/Screenshot_20260627_161904.png" width="160" alt="Question screen" /> | <img src="graphics/Screenshot_20260627_161910.png" width="160" alt="Game action screen" /> |
| <img src="graphics/Screenshot_20260627_161923.png" width="160" alt="Game result screen" /> | <img src="graphics/Screenshot_20260627_162011.png" width="160" alt="Menu screen" /> | <img src="graphics/Screenshot_20260627_162040.png" width="160" alt="Profile screen" /> | <img src="graphics/Screenshot_20260627_162100.png" width="160" alt="Settings screen" /> |
| <img src="graphics/Screenshot_20260627_162133.png" width="160" alt="Paywall screen" /> | <img src="graphics/Screenshot_20260627_162151.png" width="160" alt="Auth screen" /> | <img src="graphics/Screenshot_20260627_162207.png" width="160" alt="Game completion screen" /> | |

## Install KTA

Prerequisites: GitHub access to `dan-tech-academy/kotlin-accelerator-ai`, `gh auth login` or `GITHUB_TOKEN` / `GH_TOKEN`, and Python 3.

| Context | Command |
|---------|---------|
| macOS, Linux, WSL | `gh api repos/dan-tech-academy/kotlin-accelerator-ai/contents/kta-install.sh -H "Accept: application/vnd.github.raw" \| bash` |
| Windows PowerShell | `iex (gh api repos/dan-tech-academy/kotlin-accelerator-ai/contents/kta-install.ps1 -H "Accept: application/vnd.github.raw")` |
| Local checkout | `./kta-install.sh --platform all` |
| Windows checkout | `.\kta-install.ps1 --platform all` |
| Preview | `./kta-install.sh --dry-run` |
| Keep stale targets | `./kta-install.sh --no-prune` |

`--platform` accepts `claude`, `codex`, or `all`. The Bash installer also refreshes `dre-integrate` into `.claude/skills/` and `.codex/skills/`.

## Build Debug / Release

| Target | Command | Output |
|--------|---------|--------|
| Debug universal APK with dynamic features | `./scripts/build-debug-apk.sh` | `scripts/apks/app-debug-universal.apk` |
| Release AAB + universal APK | `./scripts/build-release.sh` | `app/build/outputs/bundle/release/app-release.aab`, `app/build/outputs/bundle/release/app-release-universal.apk` |
| Normal debug build | `./gradlew assembleDebug` | `app/build/outputs/apk/debug/` |
| Install debug build | `./gradlew installDebug` | connected device or emulator |
| Debug unit tests | `./gradlew testDebugUnitTest` | module test reports |

`scripts/build-release.sh` needs `bundletool`; on macOS it installs via Homebrew if missing. Store release signing is outside this helper script.

Public APK downloads are mirrored at [mobile-action-pro-public](https://github.com/dan-tech-academy/mobile-action-pro-public/releases/latest).

## Credentials And `crypto.py`

| Task | Command |
|------|---------|
| Decrypt sample credentials | `python3 crypto.py decrypt` |
| Encrypt sample credentials | `python3 crypto.py encrypt` |
| Create real local config | `cp local.properties.sample local.properties` |
| Encode Android native secrets | `python3 scripts/encode-secrets.py` |

`crypto.py decrypt` writes `local.properties.sample` from `local.properties.sample.enc`. Edit the copied `local.properties` with real local values:

```properties
supabase.url=your_supabase_url
supabase.anon.key=your_anon_key
google.server.clientId=your_google_client_id
revenuecat.api.key=your_revenuecat_api_key
premium.gate.enabled=false
```

## Setup SQL

Run `scripts/sql/setup.sql` in Supabase before testing cloud-backed auth, profile, settings, and leaderboard flows.

| Method | Command |
|--------|---------|
| Supabase SQL Editor | Paste and run `scripts/sql/setup.sql` |
| CLI | `psql "$SUPABASE_DB_URL" -f scripts/sql/setup.sql` |
| Manual leaderboard refresh | `SELECT public.refresh_leaderboard();` |

The script creates `public.users`, `public.settings`, auth sync triggers, RLS policies, a leaderboard materialized view, and a daily refresh job when `pg_cron` is available.

## Script Index

| Task | Command |
|------|---------|
| Install KTA assets | `./kta-install.sh --platform all` |
| Install KTA assets on Windows | `.\kta-install.ps1 --platform all` |
| Build debug universal APK | `./scripts/build-debug-apk.sh` |
| Build release universal APK | `./scripts/build-release.sh` |
| Decrypt sample credentials | `python3 crypto.py decrypt` |
| Encrypt sample credentials | `python3 crypto.py encrypt` |
| Encode native secrets | `python3 scripts/encode-secrets.py` |
| Apply Supabase schema | `psql "$SUPABASE_DB_URL" -f scripts/sql/setup.sql` |

More detail: [system architecture](docs/system-architecture.md), [code standards](docs/code-standards.md), [deployment guide](docs/deployment-guide.md), [project roadmap](docs/project-roadmap.md).

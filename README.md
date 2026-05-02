# Kotlin Accelerator

A production-ready Android quiz app ("Who Wants to Be a Millionaire?") built as course material for modern Android development. Study and extend it to master Compose, DRE-KT state management, modular architecture, and more.

![Course](https://img.shields.io/badge/course-Kotlin%20Accelerator-orange)
![Platform](https://img.shields.io/badge/platform-Android-blue)
![Language](https://img.shields.io/badge/language-Kotlin%202.3.0-purple)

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

## Contributing

Maintained by Dan Tech Academy. Open an issue for bugs, submit PRs for improvements, or star the repo if you find it helpful!

## License

This project is for educational purposes. See individual documentation files for specific licensing terms.

# Deployment Guide

## Build Pipeline Overview

```
Source Code → Gradle Build → Unit Tests → Code Coverage → Release APK → Play Store
                ↓              ↓              ↓               ↓            ↓
          assembleDebug/    ./gradlew      jacocoTest    signRelease  aab Upload
          assembleRelease    test          Report          + align
```

---

## Local Development Build

### Prerequisites

1. **Android SDK:**
   - Min SDK: 26 (Android 8.0)
   - Target SDK: 36 (Android 15)
   - Compile SDK: 36

2. **Gradle:**
   - Version: 8.9+
   - JVM: 17 (Kotlin 2.3.0 requirement)

3. **Credentials (local.properties):**
   ```properties
   supabase.url=https://your-project.supabase.co
   supabase.anon.key=eyJhbGc...
   google.server.clientId=123456789-xxx.apps.googleusercontent.com
   revenuecat.api.key=appl_YourRevenueKey
   premium.gate.enabled=false
   ```

4. **Google Services (app/google-services.json):**
   - Download from Firebase Console
   - Place in `app/` directory
   - Not committed to git (gitignored)
   - Template provided: `app/google-services.json.template`

### Build Commands

```bash
# Debug APK (for emulator/device testing)
./gradlew clean assembleDebug

# Install to connected device/emulator
./gradlew installDebug

# Run debug build directly (build + install)
./gradlew runDebug

# Release APK (for Play Store submission)
./gradlew assembleRelease

# App Bundle (preferred for Play Store)
./gradlew bundleRelease

# Release universal APK from the App Bundle
./scripts/build-release.sh
```

### Verify Build Without Secrets

To test data module compilation without full local.properties:

```bash
# Compiles :data module only (no google-services.json needed)
./gradlew :data:compileDebugKotlin
```

---

## Testing & Code Quality

### Unit Tests

```bash
# Run all unit tests
./gradlew test

# Run debug unit tests only
./gradlew testDebugUnitTest

# Run single module tests
./gradlew :feature:game:testDebugUnitTest

# Run single test class
./gradlew test --tests "*.GameManagerImplTest"

# Run with coverage report
./gradlew test jacocoTestReport
```

### Code Coverage

```bash
# Aggregated coverage (all modules)
./gradlew jacocoTestReportAll

# Per-module coverage
./gradlew :feature:game:jacocoTestReport

# Enforce 65% minimum on app module
./gradlew :app:jacocoVerification

# View coverage HTML
open build/reports/jacoco/all/html/index.html  # Aggregated
open app/build/reports/jacoco/jacocoTestReport/html/index.html  # App module
```

### Static Analysis

```bash
# Detekt (warning-only, never fails build)
./gradlew detekt

# View detekt report
open build/reports/detekt/detekt.html
```

### Full QA Pipeline

```bash
./gradlew clean test jacocoTestReportAll detekt assembleDebug
```

---

## Public APK Release Mirror

Public APK releases are mirrored in `dan-tech-academy/mobile-action-pro-public`.

Only publish these files to that repository:
- `README.md`
- `README.vi.md`
- `graphics/*.png`

Do not publish app source, Gradle files, docs, scripts, AI assets, `local.properties`, `app/google-services.json`, keystores, or generated build directories.

Release flow:

```bash
./scripts/build-release.sh
SHA=$(shasum -a 256 app/build/outputs/bundle/release/app-release-universal.apk | awk '{print $1}')
cp app/build/outputs/bundle/release/app-release-universal.apk mobile-action-pro-v1.0.0.apk
cat > release-notes.md <<EOF
Initial public APK release for Mobile Action Pro.

- Android 8.0+
- Android companion app for the Kotlin Accelerator learning path
- Course: https://www.dantech.academy/kotlin-accelerator?ref=Q9HB4B65
- SHA-256: $SHA
EOF
gh release create v1.0.0 \
  mobile-action-pro-v1.0.0.apk \
  --repo dan-tech-academy/mobile-action-pro-public \
  --title "Mobile Action Pro v1.0.0" \
  --notes-file release-notes.md
rm mobile-action-pro-v1.0.0.apk release-notes.md
```

---

## Native Secrets Layer (NDK)

### Encode Secrets (XOR Obfuscation)

```bash
# Run encode script (outputs libkta-secrets.so)
python3 scripts/encode-secrets.py

# Script reads from local.properties:
# - supabase.url
# - supabase.anon.key
# - google.server.clientId
# - revenuecat.api.key

# Produces: app/src/main/jniLibs/{abi}/libkta-secrets.so
```

### Access in Code

```kotlin
// Via JNI bridge (NativeSecretBridge)
val supabaseUrl = NativeSecretBridge.getSupabaseUrl()
val supabaseAnonKey = NativeSecretBridge.getSupabaseAnonKey()
val googleClientId = NativeSecretBridge.getGoogleClientId()
val revenuecatApiKey = NativeSecretBridge.getRevenueKeyNative()
```

### Build-Flag Gating

```kotlin
// In build.gradle.kts
buildTypes {
    debug {
        buildConfigField("Boolean", "PREMIUM_GATE_ENABLED", "false")
    }
    release {
        buildConfigField("Boolean", "PREMIUM_GATE_ENABLED", "true")
    }
}

// In code
if (BuildConfig.PREMIUM_GATE_ENABLED) {
    RevenueCat.setup()
}
```

---

## Release Build Configuration

### Signing Configuration

Located in `app/build.gradle.kts`:

```kotlin
android {
    signingConfigs {
        release {
            storeFile = file(System.getenv("KEYSTORE_PATH") ?: "")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS")
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }
    
    buildTypes {
        release {
            signingConfig = signingConfigs.release
            minifyEnabled = true
            shrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```

### ProGuard Rules

- Location: `app/proguard-rules.pro`
- Keeps: Supabase models, Firebase config, Koin classes
- Compresses: UI glue layers, removed game logic
- Obfuscates: Yes (default behavior)

### MinifyEnabled

- **Debug:** false (faster build, easier debugging)
- **Release:** true (smaller APK, obfuscated code)

### Environment Variables (CI/CD)

```bash
export KEYSTORE_PATH=/path/to/release.keystore
export KEYSTORE_PASSWORD=your_keystore_password
export KEY_ALIAS=release_key
export KEY_PASSWORD=your_key_password

./gradlew bundleRelease
```

---

## Play Store Submission

### Prerequisites

1. **Google Play Developer Account** (one-time $25 fee)
2. **Signed AAB (App Bundle)** — output from `bundleRelease`
3. **App Listing:**
   - Title, description, screenshots
   - Content rating (ESA)
   - Privacy policy URL
   - Category (Education, Games)

### Build & Upload

```bash
# 1. Increment version in app/build.gradle.kts
android {
    defaultConfig {
        versionCode = 2  // Must increment each release
        versionName = "1.1.0"
    }
}

# 2. Generate signed AAB
./gradlew bundleRelease

# 3. Output location
# app/build/outputs/bundle/release/app-release.aab

# 4. Upload via Play Console (manual) or CLI
# CLI option: Install playdev (Google CLI) and upload
gcloud play releases upload --aab=app/build/outputs/bundle/release/app-release.aab
```

### Release Track Strategy

| Track | Purpose | Duration | Audience |
|-------|---------|----------|----------|
| Internal Testing | Team QA | Unlimited | 100% internal |
| Closed Testing | Beta users | 2-4 weeks | 1-5% users |
| Open Testing | Public beta | 1-2 weeks | 10% users |
| Production | Live release | Permanent | 100% users |

**Recommended Flow:**
1. Closed Testing (1% users) — 1 week
2. Open Testing (10% users) — 3 days
3. Production (100% users) — permanent

### Version Numbering

**Format:** `MAJOR.MINOR.PATCH`

- **Major:** Significant feature (e.g., paywall added) — 1.0 → 2.0
- **Minor:** New features or significant updates — 1.0 → 1.1
- **Patch:** Bug fixes, hotfixes — 1.0 → 1.0.1

**Example Changelog:**
```
v1.1.0 (Build 2)
- Add daily challenges feature
- Improve AI hint quality (Gemini v2)
- Fix leaderboard sync lag
- Update Material 3 tokens
```

---

## Continuous Deployment (CI/CD)

### GitHub Actions Workflow

Location: `.github/workflows/release.yml`

```yaml
name: Release Build

on:
  push:
    tags:
      - 'v*'  # Trigger on version tags (v1.1.0)

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Setup JDK
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      
      - name: Run tests
        run: ./gradlew test jacocoTestReportAll
      
      - name: Build release bundle
        env:
          KEYSTORE_PATH: ${{ secrets.KEYSTORE_PATH }}
          KEYSTORE_PASSWORD: ${{ secrets.KEYSTORE_PASSWORD }}
          KEY_ALIAS: ${{ secrets.KEY_ALIAS }}
          KEY_PASSWORD: ${{ secrets.KEY_PASSWORD }}
          SUPABASE_URL: ${{ secrets.SUPABASE_URL }}
          SUPABASE_ANON_KEY: ${{ secrets.SUPABASE_ANON_KEY }}
          GOOGLE_SERVER_CLIENT_ID: ${{ secrets.GOOGLE_SERVER_CLIENT_ID }}
          REVENUECAT_API_KEY: ${{ secrets.REVENUECAT_API_KEY }}
        run: |
          ./gradlew bundleRelease
      
      - name: Upload to Play Store
        uses: r0adkll/upload-google-play@v1
        with:
          serviceAccountJson: ${{ secrets.PLAY_STORE_SA_JSON }}
          packageName: com.creative.kta
          releaseFiles: 'app/build/outputs/bundle/release/*.aab'
          track: 'production'
```

### GitHub Secrets Required

```
KEYSTORE_PATH              # Base64-encoded .keystore file
KEYSTORE_PASSWORD          # Keystore password
KEY_ALIAS                  # Release key alias
KEY_PASSWORD               # Release key password
SUPABASE_URL               # Supabase project URL
SUPABASE_ANON_KEY          # Supabase anon key
GOOGLE_SERVER_CLIENT_ID    # Google OAuth client ID
REVENUECAT_API_KEY         # RevenueCat API key
PLAY_STORE_SA_JSON         # Google Play service account JSON
```

### Tag Release

```bash
# Create version tag
git tag -a v1.1.0 -m "Release version 1.1.0: Add daily challenges"

# Push tag (triggers CI/CD)
git push origin v1.1.0

# GitHub Actions automatically builds, tests, and uploads to Play Store
```

---

## Firebase Console Setup

### Analytics

Enable in `App.kt`:

```kotlin
Firebase.analytics.logEvent(FirebaseAnalytics.Event.APP_OPEN) {
    param(FirebaseAnalytics.Param.METHOD, "splash_screen")
}
```

**Dashboard:** Track daily active users, session duration, event flow.

### Crashlytics

Automatic crash reporting (no code needed). View in Firebase Console under "Crashlytics".

### Remote Config

Fetch feature flags:

```kotlin
val remoteConfig = Firebase.remoteConfig
remoteConfig.fetchAndActivate().addOnCompleteListener {
    val paywallEnabled = remoteConfig.getBoolean("paywall_enabled")
}
```

**Use for:**
- Feature flags (A/B testing)
- Question pool version updates
- Paywall messaging

---

## Supabase Database Setup

### Authentication

```sql
-- Enable email/password auth
-- Enable Google OAuth (configure in Google Cloud Console)

-- RLS Policy: Users can only view own profile
CREATE POLICY "Users view own profile" ON auth.users
  FOR SELECT USING (auth.uid() = id);
```

### Database Tables

```sql
-- Users
CREATE TABLE public.users (
  id UUID PRIMARY KEY REFERENCES auth.users(id),
  name TEXT,
  avatar_url TEXT,
  created_at TIMESTAMP DEFAULT NOW()
);

-- Questions
CREATE TABLE public.questions (
  id SERIAL PRIMARY KEY,
  text TEXT NOT NULL,
  options JSONB NOT NULL,
  correct_answer INT NOT NULL,
  difficulty INT,
  category TEXT
);

-- Game History
CREATE TABLE public.game_history (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES public.users(id),
  score INT,
  duration INT,
  created_at TIMESTAMP DEFAULT NOW()
);

-- Leaderboard (materialized view)
CREATE VIEW leaderboard AS
  SELECT user_id, SUM(score) as total_score, COUNT(*) as games
  FROM game_history
  GROUP BY user_id
  ORDER BY total_score DESC;
```

### Backup & Recovery

- **Automated backups:** Daily (Supabase Free tier)
- **Manual export:** Via Supabase CLI or Dashboard
- **Recovery:** Contact Supabase support for point-in-time restore

---

## RevenueCat Setup

### Configuration

1. **Create app** in RevenueCat Dashboard
2. **Link Google Play:** Add service account JSON
3. **Create offerings:**
   ```
   Premium Monthly — $4.99/mo
   Premium Yearly — $39.99/yr
   ```
4. **Add to app:**

```kotlin
// In App.kt
Purchases.debugLogsEnabled = BuildConfig.DEBUG
Purchases.configure(
    PurchasesConfiguration.Builder(context, revenuecatApiKey).build()
)
```

### Testing Purchases

```bash
# Use Google Play test accounts
# Set in Google Play Console → Settings → License Testing

# Test with sandbox credentials
adb install -r app-debug.apk
# Open app, navigate to paywall
# Try purchasing — use test card from Play Console
```

---

## Monitoring & Analytics

### Firebase Dashboard

- **Real-time users:** Users currently in app
- **Crashes:** Uncaught exceptions with stack traces
- **Events:** Game starts, answers selected, achievements unlocked
- **Funnels:** User flow from signup → game → premium

### RevenueCat Dashboard

- **Revenue:** MRR, lifetime value, churn rate
- **Conversions:** Trial to paid conversion rates
- **Subscribers:** Active subscriptions by tier

### Supabase Logs

```bash
# View database query logs
supabase logs --table=realtime
```

---

## Rollback Procedure

### If Critical Bug Found in Production

1. **Revert in Play Console:**
   - Navigate to app → Release management → Production
   - Click "Deactivate" on problematic release
   - Revert to previous version

2. **Fix Bug Locally:**
   ```bash
   git revert <commit-hash>  # Revert problematic commit
   ./gradlew bundleRelease
   ```

3. **Resubmit:**
   - Upload new AAB with incremented versionCode
   - Set release as "Production"

---

## Hotfix Release Process

```bash
# 1. Create hotfix branch
git checkout -b hotfix/v1.1.1

# 2. Fix bug, commit
git commit -m "fix: critical issue in game state machine"

# 3. Bump patch version
# app/build.gradle.kts: versionCode = 3, versionName = "1.1.1"

# 4. Merge back to main
git checkout main
git merge hotfix/v1.1.1

# 5. Tag and push
git tag -a v1.1.1 -m "Hotfix: critical issue"
git push origin main v1.1.1

# GitHub Actions auto-builds and submits
```

---

## Performance Monitoring

### In-App Profiling

```kotlin
// Measure startup time
val startTime = SystemClock.elapsedRealtime()
// ... initialization code ...
val elapsed = SystemClock.elapsedRealtime() - startTime
Log.d("Perf", "App startup took ${elapsed}ms")
```

### Firebase Performance Monitoring

Enable in `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.google.firebase:firebase-perf")
}
```

Auto-tracks:
- Activity creation time
- Network requests via Ktor

---

## Deployment Checklist

Before releasing to production:

- [ ] All tests pass (./gradlew test)
- [ ] Coverage target met (65%+ on app module)
- [ ] Code review approved
- [ ] Detekt warnings addressed
- [ ] ProGuard rules updated if new dependencies
- [ ] Secrets encoded via encode-secrets.py
- [ ] Version code incremented
- [ ] Changelog written
- [ ] Screenshots/store listing updated
- [ ] Firebase Remote Config updated (if needed)
- [ ] RevenueCat offerings verified
- [ ] Privacy policy current
- [ ] Testing on real device (not just emulator)
- [ ] Dark mode verified
- [ ] Offline mode tested
- [ ] Accessibility audit passed (TalkBack test)
- [ ] Tag pushed to GitHub (triggers CI/CD)

---

## Troubleshooting

### Build Fails: "google-services.json not found"

```bash
# Solution: Copy template
cp app/google-services.json.template app/google-services.json

# Or: Use compile-only data task
./gradlew :data:compileDebugKotlin  # Skips google-services.json requirement
```

### Build Fails: "Cannot find NDK"

```bash
# Solution: Install NDK via Android Studio
# Or specify in local.properties
ndk.dir=/path/to/android-ndk-r26
```

### Release APK is Large (> 30MB)

```bash
# Verify minify is enabled in release buildType
./gradlew bundleRelease --info | grep minify

# Analyze size
./gradlew analyzeBundle
```

### Tests Fail in CI but Pass Locally

```bash
# Run exact CI commands locally
./gradlew clean test jacocoTestReportAll --parallel=false
```

### Cannot Connect to Supabase

```bash
# Check local.properties
cat local.properties | grep supabase

# Verify URL + key are correct
# Test connection: curl https://your-project.supabase.co/rest/v1/
```

---

## Contacts & Resources

- **Support Email:** danhtran.developer@gmail.com
- **Firebase Console:** https://console.firebase.google.com
- **Play Store Console:** https://play.google.com/console
- **Supabase Dashboard:** https://app.supabase.com
- **RevenueCat Dashboard:** https://app.revenuecat.com
- **Android SDK Manager:** Android Studio → SDK Manager

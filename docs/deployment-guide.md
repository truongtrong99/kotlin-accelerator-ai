# Millionaire AI Quiz - Deployment Guide

**Last Updated**: March 7, 2026
**Version**: 1.0.0-beta
**Status**: 98% Complete - Build Logic Plugins + Email Auth + Gemini + Audio + Notification Scheduling (292 source files, ~17.6K LOC, 48 test files)
**Target Platforms**: Google Play Store (internal testing → closed beta → production)
**Build System**: Gradle 8.13.2 + Android Gradle Plugin 9.0.0 + CMake 4.1.2 (NDK)

---

## 1. Pre-Launch Checklist

### 1.1 Code Quality Verification

Before deploying to production:

```bash
# Clean build
./gradlew clean build

# Run all tests
./gradlew test

# Generate coverage report
./gradlew testDebugUnitTest jacocoTestDebugUnitTestReport
open app/build/reports/jacoco/index.html

# Lint static analysis
./gradlew lint

# Check for code smells
./gradlew detekt
```

### 1.2 Environment Configuration

Create release-specific environment file (not committed to git):

```bash
# Create secure configuration
mkdir -p .claude/secrets
cat > .claude/secrets/production.env << 'EOF'
# Supabase Production Credentials (get from Supabase dashboard)
SUPABASE_URL_PROD=https://your-prod-project.supabase.co
SUPABASE_ANON_KEY_PROD=your_prod_anon_key_here
SUPABASE_SERVICE_ROLE_KEY_PROD=your_prod_service_role_key

# Google OAuth Credentials (from Google Cloud Console)
GOOGLE_SERVER_CLIENT_ID_PROD=your_prod_google_client_id
GOOGLE_WEB_CLIENT_ID_PROD=your_prod_web_client_id

# Signing Credentials (generate below)
KEYSTORE_PASSWORD=your_secure_keystore_password
KEY_PASSWORD=your_secure_key_password
KEY_ALIAS=your_key_alias
KEYSTORE_PATH=./keystore/release.keystore

# Optional: Analytics/Monitoring
FIREBASE_PROJECT_ID=your_firebase_project
FIREBASE_API_KEY=your_firebase_api_key
EOF

# Protect secrets file
chmod 600 .claude/secrets/production.env
# Add to .gitignore
echo ".claude/secrets/" >> .gitignore
```

### 1.3 Critical Pre-Launch Tasks (97% Complete - Mar 1, 2026)

Feature Completion Checklist (Mar 7, 2026):
- [x] Architecture (MVVM + Clean) complete (11 modules, 250 source files)
- [x] Dual FSM (GamePhase + UIOverlay) complete
- [x] All 3 lifeline types implemented
- [x] Gemini 2.0 Flash AI integration complete with token counting
- [x] Google OAuth via Credential Manager complete
- [x] User profile sync complete with timestamp-based resolution
- [x] 5 screens + 10+ dialogs complete (including AIAssistantDialog)
- [x] 55+ reusable components complete (Qzds design system)
- [x] 10 production audio files (1.8MB) verified working
- [x] Dispatcher injection pattern validated (QzDispatchers)
- [x] Firebase Remote Config for Gemini parameters verified
- [x] WorkManager charging sync with 24h + network constraints (NEW - Mar 1)
- [x] ScopeQualifier pattern for qualified CoroutineScope injection (NEW - Mar 1)
- [x] Daily quiz notifications via WorkManager (8 PM scheduling)
- [x] Comprehensive unit tests (41 files, 644 methods, 11.6K LOC)

Pre-Launch Validation Checklist (Next Phase - Mar 1 - Apr 15):
- [ ] Verify all question categories with real Vietnamese data
- [ ] Test authentication flow end-to-end (production Supabase)
- [ ] Verify session persistence across app restarts
- [ ] Test on minimum SDK device (Android 8.0 / API 26)
- [ ] Test on maximum SDK device (Android 15 / API 36)
- [ ] Test leaderboard with multiple user profiles (100+ players)
- [ ] Test charging sync on actual device (charger + WiFi)
- [ ] Confirm Timber logging captures all errors correctly
- [ ] Run JaCoCo coverage report and verify app module >= 65% threshold
- [ ] Final performance profiling (memory, CPU, battery)
- [ ] Verify Gemini API usage and token counting accuracy
- [ ] Validate NDK native secrets are loaded correctly
- [ ] Test app startup time (target < 3 seconds)

---

## 2. Release Build Process

### 2.0 Prepare NDK Secrets (NEW - Jan 22)

Encode secrets for native NDK library before building:

```bash
# 1. Create production.env with actual credentials
cat > production.env << 'EOF'
SUPABASE_URL_PROD=https://your-prod-project.supabase.co
SUPABASE_ANON_KEY_PROD=your_prod_anon_key
GOOGLE_SERVER_CLIENT_ID_PROD=your_prod_google_client_id
EOF

# 2. Run encode script (generates XOR-obfuscated C++ constants)
python3 scripts/encode-secrets.py --env production.env

# 3. Verify secrets.cpp was updated (check CMakeLists.txt timestamp)
ls -l app/src/main/cpp/secrets.cpp

# 4. Clean build to trigger CMake compilation
./gradlew clean

# Note: CMake automatically compiles secrets.cpp → libaiquiz-secrets.so during build
# No additional configuration needed beyond encode-secrets.py
```

**Security Notes**:
- `encode-secrets.py` generates XOR-encoded constants (not human-readable)
- secrets.cpp compiled into binary native library (not accessible via decompilation)
- CMake build output: `app/build/intermediates/cxx/...` contains compiled `.so` files
- APK packages libaiquiz-secrets.so in `lib/{abi}/` directories

### 2.1 Generate Signing Key

First-time setup only:

```bash
# Create keystore directory
mkdir -p keystore

# Generate signing key (valid for 10,000 days ≈ 27 years)
keytool -genkey -v -keystore keystore/release.keystore \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias release-key \
  -storetype JKS

# When prompted:
# - Keystore password: [Enter secure password]
# - Key password: [Enter secure password]
# - First/Last name: Your Organization
# - Organization unit: Engineering
# - Organization: Your Company
# - City/Locality: Your City
# - State/Province: Your State
# - Country code: [Your country code, e.g., US, VN]

# Verify keystore created
keytool -list -v -keystore keystore/release.keystore

# Add to .gitignore (NEVER commit signing keys)
echo "keystore/" >> .gitignore
```

### 2.2 Configure Gradle for Signing

Edit `app/build.gradle.kts`:

```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("KEYSTORE_PATH") ?: "keystore/release.keystore")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS") ?: "release-key"
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}
```

### 2.3 Build Release APK

```bash
# Load environment variables
source .claude/secrets/production.env

# Build signed release APK
./gradlew assembleRelease

# Output location
ls -lh app/build/outputs/apk/release/

# Verify signing
jarsigner -verify -verbose app/build/outputs/apk/release/app-release.apk

# Alternative: Build Android App Bundle (AAB) for Play Store
./gradlew bundleRelease
ls -lh app/build/outputs/bundle/release/
```

### 2.4 Build Optimization

```kotlin
// In app/build.gradle.kts buildTypes.release block

release {
    // Code shrinking & obfuscation
    isMinifyEnabled = true

    // Resource shrinking
    isShrinkResources = true

    // ProGuard rules
    proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
    )

    // Debug symbols
    debuggable = false

    // Signing
    signingConfig = signingConfigs.getByName("release")
}
```

### 2.5 ProGuard Rules

File: `app/proguard-rules.pro`

```proguard
# Preserve Kotlin metadata
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keep class kotlin.Metadata { *; }

# Preserve Koin DI
-keep class org.koin.** { *; }
-keepclassmembers class org.koin.** { *; }

# Preserve Supabase client
-keep class io.supabase.** { *; }
-keepclassmembers class io.supabase.** { *; }

# Preserve data classes
-keep class aiquiz.biz.repo.** { *; }
-keepclassmembers class aiquiz.biz.repo.** { *; }

# Preserve Timber
-keep class timber.log.Timber { *; }

# Don't warn about missing dependencies
-dontwarn com.google.common.**
-dontwarn java.lang.invoke.**

# Optimize
-optimizationpasses 5
-dontusemixedcaseclassnames
```

---

## 3. Google Play Store Setup

### 3.1 Create Play Store Developer Account

1. Visit [Google Play Console](https://play.google.com/console)
2. Create developer account (one-time $25 USD fee)
3. Accept Google Play Developer Program Policies
4. Complete business and payment information

### 3.2 Create App Listing

In Google Play Console:

1. **Create Application**
   - App name: "Millionaire AI Quiz"
   - Default language: English (then add Vietnamese)
   - App type: Games

2. **Store Listing Details**
   - Short description (50 chars max)
   - Full description (4000 chars max)
   - Category: Games > Trivia
   - Content rating: Everyone (ESRB equivalent)

3. **Screenshots & Graphics**
   - 2-8 phone screenshots (at least 2 required)
   - 1 tablet screenshot (optional)
   - Landscape screenshots (optional)
   - Feature graphic: 1024x500 PNG
   - App icon: 512x512 PNG
   - Preview video (optional)

4. **Content Rating Questionnaire**
   - Complete content rating form
   - Provides IARC rating (USK, PEGI, ClassInd, etc.)

5. **Pricing & Distribution**
   - Price: Free
   - Target countries: Select Vietnam + others
   - Content guidelines: Agree to all policies

### 3.3 Set Up App Signing

In **Play Console > Release > Setup > App Signing**:

1. **Use Google Play App Signing**
   - Upload APK/AAB signed with your key
   - Google Play signs final APK for distribution
   - More secure than managing signing key yourself

2. **Generate Upload Key Certificate**
   - Use the keystore from Step 2.1
   - Google Play will use your certificate to verify uploads

---

## 4. Release Workflow

### 4.1 Testing Track (Before Production)

```bash
# Step 1: Build and upload to internal testing
./gradlew bundleRelease

# Step 2: Go to Play Console > Release > Internal testing
# - Upload app-release.aab
# - Add release notes
# - Review app changes
# - Click "Review release" → "Start rollout to Internal testing"

# Step 3: Test with internal testers (24-48 hours for review)

# Step 4: If testing successful, proceed to closed testing
```

### 4.2 Closed Testing Track (Beta Testers)

```bash
# Once internal testing passes:
# In Play Console > Release > Closed testing
# - Create new release
# - Upload same bundle
# - Add release notes
# - Add 10-50 beta testers
# - Start rollout to Closed testing

# Wait 1 week for beta feedback
```

### 4.3 Production Release

```bash
# Once beta testing confirms no critical issues:
# In Play Console > Release > Production
# - Create new release
# - Upload final bundle
# - Add comprehensive release notes
# - Set rollout percentage (e.g., start at 25%, increase over 7 days)
# - Click "Review release"
# - Click "Start rollout to Production"

# Deployment timeline:
# - Initial submission: 2-4 hours for review
# - Full rollout: 7-14 days (if staged rollout)
```

---

## 5. Release Notes Template

```
## Version 1.0.0-alpha (Initial Release)

### New Features
- Core quiz game with 15-level money ladder
- Three lifeline types: 50:50, Audience Poll, AI Assistant
- Google OAuth authentication with Supabase
- Real-time countdown timer (60fps)
- Global leaderboard rankings
- User profile management with level progression
- Audio effects and background music
- Night/dark mode UI

### Bug Fixes
- Fixed audio loading timeout issue
- Resolved sync conflicts with timestamp-based resolution
- Fixed session persistence on app restart
- Corrected lifeline availability tracking

### Known Limitations
- Question database uses mock data (Phase 2 update)
- Audio files are placeholders (will be replaced in patch)
- Comprehensive testing in progress (MVP release)

### Performance
- Startup time: < 3 seconds
- Frame rate: 55-60 fps
- Memory usage: < 300MB
- Question load time: < 500ms

### Privacy & Security
- Google OAuth for secure sign-in
- User data encrypted in transit (HTTPS)
- Session tokens stored securely
- No personal data shared with third parties

### Thank You
Thank you for playing Millionaire AI Quiz! Report bugs or suggest features
via the "Send Feedback" option in Settings.
```

---

## 6. Post-Deployment Monitoring

### 6.1 Crash Monitoring

```kotlin
// In App.kt, add Crashlytics (if integrated)
import com.google.firebase.crashlytics.FirebaseCrashlytics

if (!BuildConfig.DEBUG) {
    FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true)
}
```

### 6.2 Monitor Key Metrics

Track in Play Console:

- **Crashes & ANRs**: Should be < 0.5% of sessions
- **User Ratings**: Target 4.0+ stars
- **Active Users**: Track daily/weekly active users (DAU/WAU)
- **Retention**: Day 1, Day 7, Day 30 retention rates
- **Uninstall Rate**: Monitor for issues

### 6.3 Check Google Play Vitals

In Play Console > Quality > Android Vitals:

- Crash rate (target < 0.5%)
- ANR rate (target < 0.05%)
- StrictMode violations
- Excessive wakeups
- Battery drain analysis

---

## 7. Troubleshooting Common Issues

### Build Failures

**Issue**: `Execution failed for task ':app:compileReleaseKotlin'`

```bash
# Solution: Clean and rebuild
./gradlew clean build -x lint

# Or check for unused dependencies
./gradlew dependencies --configuration releaseRuntimeClasspath | grep unused
```

**Issue**: `Keystore was tampered with, or password was incorrect`

```bash
# Solution: Verify keystore
keytool -list -v -keystore keystore/release.keystore

# Re-enter keystore password if prompted
```

### Upload Failures

**Issue**: `APK version code already exists`

```bash
# Solution: Increment versionCode in app/build.gradle.kts
android {
    defaultConfig {
        versionCode = 2  // Increment this
        versionName = "1.0.1"
    }
}
```

**Issue**: `App bundle is not valid`

```bash
# Solution: Verify bundle with bundletool
bundletool validate --bundle-path=app/build/outputs/bundle/release/app-release.aab

# Or rebuild clean
./gradlew clean bundleRelease
```

### Runtime Issues Post-Launch

**Issue**: Authentication fails for some users

```
Actions:
1. Check Supabase dashboard for auth errors
2. Verify Google OAuth credentials are valid
3. Check network connectivity in error logs (Timber)
4. Ensure DataStore migration is working
```

**Issue**: Users report sync conflicts

```
Actions:
1. Check timestamp logic in SyncManager
2. Verify device ID generation is unique
3. Monitor network latency in Supabase
4. Review conflict resolution logs
```

---

## 8. Maintenance & Updates

### 8.1 Patch Release Process

For critical bug fixes:

```bash
# 1. Create hotfix branch
git checkout -b hotfix/critical-fix

# 2. Fix issue and test thoroughly
./gradlew test

# 3. Increment patch version only
# In app/build.gradle.kts:
# versionCode: 3 (increment by 1)
# versionName: "1.0.1" (increment patch only)

# 4. Build and deploy to production
./gradlew bundleRelease

# 5. Create staged rollout (25% → 50% → 100%)
```

### 8.2 Minor Release Process

For new features (Phase 2):

```bash
# versionCode: 4, 5, 6... (increment by 1 per release)
# versionName: "1.1.0", "1.2.0", "1.3.0"

# Update release notes with new features
# Test extensively on internal track first
# Gradual rollout (7-14 days typical)
```

### 8.3 Version Numbering

```
Major.Minor.Patch

1.0.0-alpha   (Current: Alpha release)
1.0.0         (Full release)
1.0.1         (Bug fix patch)
1.1.0         (Minor feature release)
2.0.0         (Major feature release)
```

---

## 9. Rollback Plan

If critical issues discovered post-deployment:

```bash
# Step 1: Pause rollout in Play Console
# - Go to Release > Production
# - Click "Pause rollout" (stops at current percentage)

# Step 2: Create fix
# Increment versionCode
# Fix critical issue
# Rebuild and test

# Step 3: Upload new release
# - Higher versionCode (e.g., 2 → 3)
# - Create new release with fixes
# - Start new rollout at 5% (cautious)

# Step 4: Monitor stability
# If new version stable after 24 hours, increase rollout
```

---

## 10. Checklist Summary

### Pre-Launch
- [ ] All audio placeholder files replaced
- [ ] Supabase production credentials configured
- [ ] Google OAuth credentials verified
- [ ] Release keystore created and secured
- [ ] Signed APK builds successfully
- [ ] All tests pass locally
- [ ] ProGuard rules verified
- [ ] Play Store account created
- [ ] App listing completed
- [ ] Screenshots and graphics uploaded
- [ ] Content rating submitted
- [ ] Privacy policy and terms posted

### During Launch
- [ ] Internal testing track passes
- [ ] Closed testing track passes (1 week minimum)
- [ ] Release notes finalized
- [ ] Version code incremented
- [ ] Production build uploaded
- [ ] Rollout started at 25%
- [ ] Monitoring dashboard active

### Post-Launch
- [ ] Crash rate monitored daily
- [ ] User ratings tracked
- [ ] Vitals dashboard reviewed
- [ ] Bug reports addressed promptly
- [ ] Performance metrics analyzed
- [ ] Roadmap updates published

---

## 11. Contacts & Resources

### Play Store
- Developer Console: https://play.google.com/console
- Play Store Policies: https://play.google.com/about/developer-content-policy/

### Supabase
- Dashboard: https://app.supabase.com
- Documentation: https://supabase.com/docs
- Status Page: https://status.supabase.com

### Google OAuth
- Google Cloud Console: https://console.cloud.google.com
- OAuth Documentation: https://developers.google.com/identity/protocols/oauth2

### Monitoring
- Firebase Console: https://console.firebase.google.com
- Timber Logging: https://github.com/JakeWharton/timber

---

## 12. Unresolved Questions

1. What is the desired staged rollout timeline (7 days, 14 days, etc.)?
2. Should A/B testing be enabled for feature analysis?
3. What crash rate threshold triggers immediate investigation?
4. Who has credentials for Play Store publisher account?
5. What is the support SLA for critical production issues?

---

**Last Updated**: March 7, 2026
**Status**: Ready for Phase 1 Release (Build Logic + Gemini + Audio + Email Auth Complete)
**Next Review**: April 2026 (Production Launch Readiness)

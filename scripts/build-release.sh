#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
AAB_OUTPUT="$PROJECT_ROOT/app/build/outputs/bundle/release/app-release.aab"
APKS_OUTPUT="$PROJECT_ROOT/app/build/outputs/bundle/release/app-release.apks"
APK_OUTPUT="$PROJECT_ROOT/app/build/outputs/bundle/release/app-release-universal.apk"

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

info()  { echo -e "${GREEN}[INFO]${NC} $1"; }
warn()  { echo -e "${YELLOW}[WARN]${NC} $1"; }
error() { echo -e "${RED}[ERROR]${NC} $1"; exit 1; }

# Ensure bundletool is available
ensure_bundletool() {
    if command -v bundletool &>/dev/null; then
        return
    fi
    info "Installing bundletool via Homebrew..."
    brew install bundletool || error "Failed to install bundletool. Install manually: brew install bundletool"
}

cd "$PROJECT_ROOT"

info "=== Release APK Builder (via AAB + bundletool) ==="

# Step 1: Build AAB (fuses dynamic feature modules)
info "Building release AAB..."
./gradlew bundleRelease --no-daemon

[[ -f "$AAB_OUTPUT" ]] || error "AAB not found at $AAB_OUTPUT"
info "AAB built: $AAB_OUTPUT"

# Step 2: Convert AAB to universal APK
ensure_bundletool

info "Converting AAB to universal APK..."
rm -f "$APKS_OUTPUT" "$APK_OUTPUT"

# Use debug keystore for local testing
DEBUG_KEYSTORE="$HOME/.android/debug.keystore"
if [[ -f "$DEBUG_KEYSTORE" ]]; then
    bundletool build-apks \
        --bundle="$AAB_OUTPUT" \
        --output="$APKS_OUTPUT" \
        --mode=universal \
        --ks="$DEBUG_KEYSTORE" \
        --ks-pass=pass:android \
        --ks-key-alias=androiddebugkey \
        --key-pass=pass:android
else
    warn "Debug keystore not found, building unsigned APKs"
    bundletool build-apks \
        --bundle="$AAB_OUTPUT" \
        --output="$APKS_OUTPUT" \
        --mode=universal
fi

# Extract universal APK from .apks archive
unzip -o "$APKS_OUTPUT" universal.apk -d "$(dirname "$APK_OUTPUT")"
mv "$(dirname "$APK_OUTPUT")/universal.apk" "$APK_OUTPUT"
rm -f "$APKS_OUTPUT"

APK_SIZE=$(du -h "$APK_OUTPUT" | cut -f1)
info "Build successful!"
info "  APK: $APK_OUTPUT"
info "  Size: $APK_SIZE"
info ""
info "Install: adb install -r $APK_OUTPUT"

#!/bin/bash
# Build debug APK with dynamic feature modules included
# Uses bundletool to create universal APK from AAB
# Output: apks/app-debug.apk

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
OUTPUT_DIR="$SCRIPT_DIR/apks"
BUNDLETOOL_VERSION="1.17.2"
BUNDLETOOL_JAR="$SCRIPT_DIR/bundletool.jar"

echo "=== Building Debug APK (with Dynamic Features) ==="

# Create output directory
mkdir -p "$OUTPUT_DIR"

# Download bundletool if not present
if [ ! -f "$BUNDLETOOL_JAR" ]; then
    echo "Downloading bundletool..."
    curl -L -o "$BUNDLETOOL_JAR" \
        "https://github.com/google/bundletool/releases/download/${BUNDLETOOL_VERSION}/bundletool-all-${BUNDLETOOL_VERSION}.jar"
fi

# Clean and build debug bundle (AAB)
echo "Building debug AAB..."
cd "$PROJECT_ROOT" && ./gradlew clean bundleDebug

# Convert AAB to universal APK
AAB_SOURCE="$PROJECT_ROOT/app/build/outputs/bundle/debug/app-debug.aab"
APKS_OUTPUT="$OUTPUT_DIR/app-debug.apks"
APK_OUTPUT="$OUTPUT_DIR/app-debug-universal.apk"

if [ -f "$AAB_SOURCE" ]; then
    echo "Converting AAB to universal APK..."

    # Create universal APKS (includes all dynamic features)
    java -jar "$BUNDLETOOL_JAR" build-apks \
        --bundle="$AAB_SOURCE" \
        --output="$APKS_OUTPUT" \
        --mode=universal \
        --overwrite

    # Extract the universal APK from the APKS archive
    unzip -o -j "$APKS_OUTPUT" "universal.apk" -d "$OUTPUT_DIR"
    mv "$OUTPUT_DIR/universal.apk" "$APK_OUTPUT"
    rm -f "$APKS_OUTPUT"

    echo "=== Build Complete ==="
    echo "Output: $APK_OUTPUT"
    ls -lh "$APK_OUTPUT"
else
    echo "ERROR: AAB not found at $AAB_SOURCE"
    exit 1
fi

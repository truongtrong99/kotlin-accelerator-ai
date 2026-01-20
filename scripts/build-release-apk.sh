#!/bin/bash
# Build release (unsigned) APK
# Output: apks/app-release-unsigned.apk

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUTPUT_DIR="$SCRIPT_DIR/apks"

echo "=== Building Release APK (Unsigned) ==="

# Create output directory
mkdir -p "$OUTPUT_DIR"

# Clean and build release APK
./gradlew clean assembleRelease

# Copy APK to output folder
APK_SOURCE="$SCRIPT_DIR/app/build/outputs/apk/release/app-release-unsigned.apk"
if [ -f "$APK_SOURCE" ]; then
    cp "$APK_SOURCE" "$OUTPUT_DIR/app-release-unsigned.apk"
    echo "=== Build Complete ==="
    echo "Output: $OUTPUT_DIR/app-release-unsigned.apk"
    ls -lh "$OUTPUT_DIR/app-release-unsigned.apk"
else
    echo "ERROR: APK not found at $APK_SOURCE"
    exit 1
fi

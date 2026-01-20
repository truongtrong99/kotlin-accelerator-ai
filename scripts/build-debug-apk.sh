#!/bin/bash
# Build debug (unsigned) APK
# Output: apks/app-debug.apk

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUTPUT_DIR="$SCRIPT_DIR/apks"

echo "=== Building Debug APK ==="

# Create output directory
mkdir -p "$OUTPUT_DIR"

# Clean and build debug APK
./gradlew clean assembleDebug

# Copy APK to output folder
APK_SOURCE="$SCRIPT_DIR/app/build/outputs/apk/debug/app-debug.apk"
if [ -f "$APK_SOURCE" ]; then
    cp "$APK_SOURCE" "$OUTPUT_DIR/app-debug.apk"
    echo "=== Build Complete ==="
    echo "Output: $OUTPUT_DIR/app-debug.apk"
    ls -lh "$OUTPUT_DIR/app-debug.apk"
else
    echo "ERROR: APK not found at $APK_SOURCE"
    exit 1
fi

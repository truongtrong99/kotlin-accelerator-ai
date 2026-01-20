#!/bin/bash
# Build release (signed) AAB for Play Store
# Output: apks/app-release.aab
#
# Required environment variables (set in .claude/secrets/production.env or export manually):
#   KEYSTORE_PATH     - Path to keystore file (default: keystore/release.keystore)
#   KEYSTORE_PASSWORD - Keystore password
#   KEY_ALIAS         - Key alias (default: release-key)
#   KEY_PASSWORD      - Key password

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUTPUT_DIR="$SCRIPT_DIR/apks"

echo "=== Building Release AAB (Signed) ==="

# Load environment if secrets file exists
if [ -f "$SCRIPT_DIR/.claude/secrets/production.env" ]; then
    echo "Loading credentials from .claude/secrets/production.env"
    source "$SCRIPT_DIR/.claude/secrets/production.env"
fi

# Validate required environment variables
if [ -z "$KEYSTORE_PASSWORD" ] || [ -z "$KEY_PASSWORD" ]; then
    echo "ERROR: Missing signing credentials"
    echo ""
    echo "Required environment variables:"
    echo "  KEYSTORE_PASSWORD - Keystore password"
    echo "  KEY_PASSWORD      - Key password"
    echo ""
    echo "Optional (with defaults):"
    echo "  KEYSTORE_PATH     - Path to keystore (default: keystore/release.keystore)"
    echo "  KEY_ALIAS         - Key alias (default: release-key)"
    echo ""
    echo "Set these by either:"
    echo "  1. Creating .claude/secrets/production.env with the variables"
    echo "  2. Exporting them before running this script"
    exit 1
fi

# Set defaults
KEYSTORE_PATH="${KEYSTORE_PATH:-keystore/release.keystore}"
KEY_ALIAS="${KEY_ALIAS:-release-key}"

# Validate keystore exists
if [ ! -f "$KEYSTORE_PATH" ]; then
    echo "ERROR: Keystore not found at $KEYSTORE_PATH"
    echo ""
    echo "Generate a keystore with:"
    echo "  mkdir -p keystore"
    echo "  keytool -genkey -v -keystore keystore/release.keystore \\"
    echo "    -keyalg RSA -keysize 2048 -validity 10000 \\"
    echo "    -alias release-key -storetype JKS"
    exit 1
fi

# Create output directory
mkdir -p "$OUTPUT_DIR"

# Clean and build signed release AAB
./gradlew clean bundleRelease

# Copy AAB to output folder
AAB_SOURCE="$SCRIPT_DIR/app/build/outputs/bundle/release/app-release.aab"
if [ -f "$AAB_SOURCE" ]; then
    cp "$AAB_SOURCE" "$OUTPUT_DIR/app-release.aab"
    echo "=== Build Complete ==="
    echo "Output: $OUTPUT_DIR/app-release.aab"
    ls -lh "$OUTPUT_DIR/app-release.aab"
else
    echo "ERROR: AAB not found at $AAB_SOURCE"
    exit 1
fi

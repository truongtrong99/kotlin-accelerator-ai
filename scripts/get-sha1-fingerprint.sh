#!/bin/bash

# ============================================================================
# Get SHA-1 Fingerprint for Google OAuth
# ============================================================================
# Extracts SHA-1 and SHA-256 fingerprints from a keystore for use with
# Google Cloud Platform (GCP) OAuth credentials.
#
# Usage:
#   ./scripts/get-sha1-fingerprint.sh [keystore_type]
#
# Arguments:
#   keystore_type - Optional: 'debug' (default) or 'release'
#
# Examples:
#   ./scripts/get-sha1-fingerprint.sh          # Uses debug keystore
#   ./scripts/get-sha1-fingerprint.sh debug    # Uses debug keystore
#   ./scripts/get-sha1-fingerprint.sh release  # Uses release keystore
#
# For Google Cloud Console:
#   1. Go to APIs & Services > Credentials
#   2. Create OAuth 2.0 Client ID (Android type)
#   3. Enter the SHA-1 fingerprint shown by this script
#   4. Enter your package name: com.creative.aiquiz
# ============================================================================

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# Configuration
PACKAGE_NAME="com.creative.aiquiz"
KEYSTORE_TYPE="${1:-debug}"

# Navigate to project root
cd "$(dirname "$0")/.."
PROJECT_ROOT=$(pwd)

echo -e "${BLUE}============================================${NC}"
echo -e "${BLUE}   SHA-1 Fingerprint Generator${NC}"
echo -e "${BLUE}   For Google OAuth / Firebase${NC}"
echo -e "${BLUE}============================================${NC}"
echo ""

# Check if keytool is available
if ! command -v keytool &> /dev/null; then
    echo -e "${RED}Error: keytool command not found${NC}"
    echo "Please ensure Java JDK is installed and keytool is in your PATH"
    exit 1
fi

# Set keystore parameters based on type
case "$KEYSTORE_TYPE" in
    debug)
        # Use the default Android SDK debug keystore location
        KEYSTORE_FILE="$HOME/.android/debug.keystore"
        KEY_ALIAS="androiddebugkey"
        STORE_PASSWORD="android"
        echo -e "${BLUE}Using DEBUG keystore${NC}"
        ;;
    release)
        KEYSTORE_FILE="${KEYSTORE_PATH:-keystore/release.keystore}"
        KEY_ALIAS="${KEY_ALIAS:-release-key}"
        echo -e "${BLUE}Using RELEASE keystore${NC}"

        if [ -z "$KEYSTORE_PASSWORD" ]; then
            echo -e "${YELLOW}Enter keystore password:${NC}"
            read -s STORE_PASSWORD
            echo ""
        else
            STORE_PASSWORD="$KEYSTORE_PASSWORD"
        fi
        ;;
    *)
        echo -e "${RED}Error: Unknown keystore type '$KEYSTORE_TYPE'${NC}"
        echo "Usage: $0 [debug|release]"
        exit 1
        ;;
esac

# Check if keystore exists
if [ ! -f "$KEYSTORE_FILE" ]; then
    echo -e "${RED}Error: Keystore not found at: $KEYSTORE_FILE${NC}"
    echo ""

    if [ "$KEYSTORE_TYPE" = "debug" ]; then
        echo -e "${YELLOW}The default Android debug keystore was not found.${NC}"
        echo -e "It is usually created automatically when you first build an app with Android Studio."
        echo ""
        echo -e "${YELLOW}To create it manually, run:${NC}"
        echo -e "  keytool -genkey -v -keystore ~/.android/debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname \"CN=Android Debug,O=Android,C=US\""
    else
        echo -e "${YELLOW}For release keystore:${NC}"
        echo "  1. Set KEYSTORE_PATH environment variable, or"
        echo "  2. Place the keystore at keystore/release.keystore"
    fi
    exit 1
fi

echo -e "Keystore: ${CYAN}$KEYSTORE_FILE${NC}"
echo -e "Alias:    ${CYAN}$KEY_ALIAS${NC}"
echo ""

# Extract fingerprints
echo -e "${BLUE}Extracting certificate fingerprints...${NC}"
echo ""

# Get the certificate info
CERT_INFO=$(keytool -list -v -keystore "$KEYSTORE_FILE" -alias "$KEY_ALIAS" -storepass "$STORE_PASSWORD" 2>/dev/null)

# Extract SHA-1
SHA1=$(echo "$CERT_INFO" | grep "SHA1:" | sed 's/.*SHA1: //' | tr -d '[:space:]')
if [ -z "$SHA1" ]; then
    # Try alternate format
    SHA1=$(echo "$CERT_INFO" | grep -A1 "Certificate fingerprints:" | grep "SHA1:" | sed 's/.*SHA1: //' | tr -d '[:space:]')
fi

# Extract SHA-256
SHA256=$(echo "$CERT_INFO" | grep "SHA256:" | sed 's/.*SHA256: //' | tr -d '[:space:]')
if [ -z "$SHA256" ]; then
    # Try alternate format
    SHA256=$(echo "$CERT_INFO" | grep -A2 "Certificate fingerprints:" | grep "SHA256:" | sed 's/.*SHA256: //' | tr -d '[:space:]')
fi

# Display results
echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}   Certificate Fingerprints${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""
echo -e "${YELLOW}SHA-1 Fingerprint (for Google OAuth):${NC}"
echo -e "${CYAN}$SHA1${NC}"
echo ""
echo -e "${YELLOW}SHA-256 Fingerprint (for App Signing):${NC}"
echo -e "${CYAN}$SHA256${NC}"
echo ""

# Google Cloud Console instructions
echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}   Google Cloud Console Setup${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""
echo -e "${BLUE}To configure Google OAuth in GCP:${NC}"
echo ""
echo "1. Go to Google Cloud Console:"
echo -e "   ${CYAN}https://console.cloud.google.com/apis/credentials${NC}"
echo ""
echo "2. Create or select your project"
echo ""
echo "3. Click '+ CREATE CREDENTIALS' > 'OAuth client ID'"
echo ""
echo "4. Select Application type: 'Android'"
echo ""
echo "5. Enter the following details:"
echo -e "   ${YELLOW}Package name:${NC} $PACKAGE_NAME"
echo -e "   ${YELLOW}SHA-1 certificate fingerprint:${NC}"
echo -e "   ${CYAN}$SHA1${NC}"
echo ""
echo "6. Click 'CREATE'"
echo ""

# Firebase instructions
echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}   Firebase Setup (Optional)${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""
echo "If using Firebase Authentication:"
echo ""
echo "1. Go to Firebase Console:"
echo -e "   ${CYAN}https://console.firebase.google.com/${NC}"
echo ""
echo "2. Select your project > Project Settings > Your apps"
echo ""
echo "3. Under 'SHA certificate fingerprints', add:"
echo -e "   ${CYAN}$SHA1${NC}"
echo ""

# Copy to clipboard (macOS)
if command -v pbcopy &> /dev/null; then
    echo "$SHA1" | pbcopy
    echo -e "${GREEN}✓ SHA-1 fingerprint copied to clipboard!${NC}"
    echo ""
fi

# Also output in a format ready for gradle
echo -e "${BLUE}============================================${NC}"
echo -e "${BLUE}   Additional Formats${NC}"
echo -e "${BLUE}============================================${NC}"
echo ""
echo -e "${YELLOW}For local.properties (optional):${NC}"
echo "DEBUG_SHA1=$SHA1"
echo ""

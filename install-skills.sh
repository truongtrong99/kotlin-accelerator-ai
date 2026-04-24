#!/bin/bash
# =============================================================================
# Install Claude Code skills & agents from kotlin-accelerator-ai repo.
# Run from ANY project directory — fetches .claude/skills/ and .claude/agents/
# from GitHub and installs them into your current project.
# =============================================================================
#
# Quick install (run from your project root):
#   curl -fsSL https://raw.githubusercontent.com/dan-tech-academy/kotlin-accelerator-ai/master/install-skills.sh | bash
#
# Or download and run:
#   curl -fsSLO https://raw.githubusercontent.com/dan-tech-academy/kotlin-accelerator-ai/master/install-skills.sh
#   bash install-skills.sh
#
# Options:
#   -y, --yes       Skip confirmation
#   --dry-run       Show what would be installed without installing
#   --branch NAME   Fetch from a specific branch (default: master)
#   --help          Show this help

set -euo pipefail

SKIP_CONFIRM=false
DRY_RUN=false
BRANCH="master"
REPO="dan-tech-academy/kotlin-accelerator-ai"

while [[ "$#" -gt 0 ]]; do
    case $1 in
        -y|--yes) SKIP_CONFIRM=true ;;
        --dry-run) DRY_RUN=true ;;
        --branch) shift; BRANCH="$1" ;;
        -h|--help) sed -n '2,/^$/p' "$0" | sed 's/^# \?//'; exit 0 ;;
        *) echo "Unknown option: $1"; exit 1 ;;
    esac
    shift
done

# Colors
GREEN='\033[0;32m'; YELLOW='\033[1;33m'; BLUE='\033[0;34m'; RED='\033[0;31m'
BOLD='\033[1m'; NC='\033[0m'

PROJECT_ROOT="$(pwd)"
TARGET_DIR="$PROJECT_ROOT/.claude"
ARCHIVE_URL="https://github.com/$REPO/archive/refs/heads/$BRANCH.tar.gz"
TMP_DIR=$(mktemp -d)

cleanup() { rm -rf "$TMP_DIR"; }
trap cleanup EXIT

echo -e "\n${BLUE}${BOLD}=== Claude Code Skills Installer ===${NC}\n"
echo -e "${BLUE}i${NC} Target project: $PROJECT_ROOT"
echo -e "${BLUE}i${NC} Source: github.com/$REPO ($BRANCH branch)\n"

# Download and extract repo archive
echo -e "${BLUE}i${NC} Fetching skills from GitHub..."
if ! curl -fsSL "$ARCHIVE_URL" | tar -xz -C "$TMP_DIR" 2>/dev/null; then
    echo -e "${RED}x${NC} Failed to download from $ARCHIVE_URL"
    echo -e "  Check your internet connection and that the repo/branch exists."
    exit 1
fi

# Find extracted directory (tar extracts as repo-branch/)
EXTRACTED=$(find "$TMP_DIR" -mindepth 1 -maxdepth 1 -type d | head -1)
SOURCE_DIR="$EXTRACTED/.claude"

if [[ ! -d "$SOURCE_DIR/skills" ]] && [[ ! -d "$SOURCE_DIR/agents" ]]; then
    echo -e "${RED}x${NC} No .claude/skills/ or .claude/agents/ found in repo"
    exit 1
fi

# Show what will be installed
echo -e "\nComponents to install:"
for dir in skills agents; do
    if [[ -d "$SOURCE_DIR/$dir" ]]; then
        count=$(find "$SOURCE_DIR/$dir" -mindepth 1 -maxdepth 1 -type d 2>/dev/null | wc -l | tr -d ' ')
        echo -e "  ${GREEN}+${NC} .claude/$dir/ — $count items"

        # List each item
        for item in "$SOURCE_DIR/$dir"/*/; do
            [[ -d "$item" ]] && echo -e "      $(basename "$item")"
        done
        for item in "$SOURCE_DIR/$dir"/*.md; do
            [[ -f "$item" ]] && echo -e "      $(basename "$item")"
        done
    fi
done
echo ""

if [[ "$DRY_RUN" == "true" ]]; then
    echo -e "${BLUE}i${NC} Dry run complete. Nothing changed."
    exit 0
fi

# Check for existing .claude directory
if [[ -d "$TARGET_DIR/skills" ]] || [[ -d "$TARGET_DIR/agents" ]]; then
    echo -e "${YELLOW}!${NC} Existing .claude/skills or .claude/agents found."
    echo -e "  Files will be merged (existing files with same name will be overwritten)."
    echo ""
fi

# Confirm
if [[ "$SKIP_CONFIRM" == "false" ]]; then
    read -p "Install skills & agents into $PROJECT_ROOT/.claude/? (y/N) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        echo -e "${YELLOW}!${NC} Cancelled."
        exit 0
    fi
fi

# Create target directories and copy
mkdir -p "$TARGET_DIR"

for dir in skills agents; do
    if [[ -d "$SOURCE_DIR/$dir" ]]; then
        cp -R "$SOURCE_DIR/$dir" "$TARGET_DIR/"
        echo -e "${GREEN}v${NC} Installed .claude/$dir/"
    fi
done

# Make scripts executable
find "$TARGET_DIR/skills" -name "*.py" -exec chmod +x {} + 2>/dev/null || true
find "$TARGET_DIR/skills" -name "*.sh" -exec chmod +x {} + 2>/dev/null || true
echo -e "${GREEN}v${NC} Made skill scripts executable"

# Summary
echo ""
echo -e "${BOLD}Installed skills:${NC}"
for skill in "$TARGET_DIR/skills"/*/; do
    [[ -d "$skill" ]] && echo "  - $(basename "$skill")"
done

echo ""
echo -e "${BOLD}Installed agents:${NC}"
for agent in "$TARGET_DIR/agents"/*; do
    [[ -e "$agent" ]] && echo "  - $(basename "$agent" .md)"
done

echo ""
echo -e "${GREEN}${BOLD}Done!${NC} Restart Claude Code to pick up skills."
echo -e "Type ${BOLD}/help${NC} in Claude Code to see available skills."

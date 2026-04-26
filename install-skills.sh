#!/bin/bash
# =============================================================================
# Install Claude Code skills & agents from kotlin-accelerator-ai repo.
# Run from ANY project directory — fetches .claude/skills/ and .claude/agents/
# from GitHub and installs them into your current project.
# Repo is PRIVATE — requires GitHub auth (gh CLI or GITHUB_TOKEN).
# Re-run to update; stale skills get removed and a timestamped backup is
# auto-written to .claude/.backup-YYYYMMDD-HHMMSS/. Use --no-prune to keep
# custom skills you added locally.
# =============================================================================
#
# Quick install via gh CLI (run from your project root):
#   gh api repos/dan-tech-academy/kotlin-accelerator-ai/contents/install-skills.sh \
#     -H "Accept: application/vnd.github.raw" | bash
#
# Or with GITHUB_TOKEN env var (CI / automation):
#   curl -fsSL -H "Authorization: Bearer $GITHUB_TOKEN" \
#     -H "Accept: application/vnd.github.raw" \
#     https://api.github.com/repos/dan-tech-academy/kotlin-accelerator-ai/contents/install-skills.sh | bash
#
# Or clone and run locally:
#   gh repo clone dan-tech-academy/kotlin-accelerator-ai && \
#     bash kotlin-accelerator-ai/install-skills.sh
#
# Options:
#   -y, --yes       Skip confirmation (auto-applied when piped)
#   --dry-run       Show what would be installed without installing
#   --no-prune      Keep stale skills/agents (default: remove)
#   --branch NAME   Fetch from a specific branch (default: master)
#   --help          Show this help

set -euo pipefail

SKIP_CONFIRM=false
DRY_RUN=false
NO_PRUNE=false
BRANCH="master"
REPO="dan-tech-academy/kotlin-accelerator-ai"

while [[ "$#" -gt 0 ]]; do
    case $1 in
        -y|--yes) SKIP_CONFIRM=true ;;
        --dry-run) DRY_RUN=true ;;
        --no-prune) NO_PRUNE=true ;;
        --branch) shift; BRANCH="$1" ;;
        -h|--help) sed -n '2,/^$/p' "$0" | sed 's/^# \?//'; exit 0 ;;
        *) echo "Unknown option: $1"; exit 1 ;;
    esac
    shift
done

# Auto-skip confirm when stdin is not a TTY (piped install: gh api ... | bash)
if [[ ! -t 0 ]]; then
    SKIP_CONFIRM=true
fi

# Colors
GREEN='\033[0;32m'; YELLOW='\033[1;33m'; BLUE='\033[0;34m'; RED='\033[0;31m'
BOLD='\033[1m'; NC='\033[0m'

PROJECT_ROOT="$(pwd)"
TARGET_DIR="$PROJECT_ROOT/.claude"
TMP_DIR=$(mktemp -d)
BACKUP_DIR=""

cleanup() { rm -rf "$TMP_DIR"; }
trap cleanup EXIT

# Detect available GitHub auth method.
# Priority: gh CLI (uses OS keychain) > GITHUB_TOKEN env var.
detect_auth_method() {
    if command -v gh >/dev/null 2>&1 && gh auth status >/dev/null 2>&1; then
        echo "gh"
    elif [[ -n "${GITHUB_TOKEN:-}" ]]; then
        echo "token"
    else
        echo "none"
    fi
}

# Stream private-repo tarball to tar via authenticated transport.
fetch_tarball() {
    local method=$1
    case "$method" in
        gh)
            gh api "repos/$REPO/tarball/$BRANCH" | tar -xz -C "$TMP_DIR"
            ;;
        token)
            curl -fsSL -H "Authorization: Bearer $GITHUB_TOKEN" \
                -L "https://api.github.com/repos/$REPO/tarball/$BRANCH" \
                | tar -xz -C "$TMP_DIR"
            ;;
    esac
}

# === Diff helpers ===

# list_names <dir> <mode>  (mode: dirs|files). Stdout: sorted basenames.
list_names() {
    local dir=$1 mode=$2
    [[ ! -d "$dir" ]] && return 0
    case "$mode" in
        dirs)  find "$dir" -mindepth 1 -maxdepth 1 -type d -exec basename {} \; | sort ;;
        files) find "$dir" -mindepth 1 -maxdepth 1 -type f -exec basename {} \; | sort ;;
    esac
}

# compute_diff <src> <tgt> <mode> <prefix>
# Writes ${TMP_DIR}/<prefix>.{added,removed,common}.txt (sorted name lists).
compute_diff() {
    local src=$1 tgt=$2 mode=$3 prefix=$4
    local src_list="$TMP_DIR/${prefix}.src.txt"
    local tgt_list="$TMP_DIR/${prefix}.tgt.txt"
    list_names "$src" "$mode" > "$src_list"
    list_names "$tgt" "$mode" > "$tgt_list"
    comm -23 "$src_list" "$tgt_list" > "$TMP_DIR/${prefix}.added.txt"
    comm -13 "$src_list" "$tgt_list" > "$TMP_DIR/${prefix}.removed.txt"
    comm -12 "$src_list" "$tgt_list" > "$TMP_DIR/${prefix}.common.txt"
}

count_lines() {
    [[ -f "$1" ]] || { echo 0; return; }
    wc -l < "$1" | tr -d ' '
}

# print_list <file> <bullet> <color> <suffix>
print_list() {
    local file=$1 bullet=$2 color=$3 suffix=$4
    [[ -s "$file" ]] || return 0
    while IFS= read -r name; do
        [[ -z "$name" ]] && continue
        echo -e "    ${color}${bullet}${NC} ${name}${suffix}"
    done < "$file"
}

# display_diff <label> <prefix>
display_diff() {
    local label=$1 prefix=$2
    local added removed common
    added=$(count_lines "$TMP_DIR/${prefix}.added.txt")
    removed=$(count_lines "$TMP_DIR/${prefix}.removed.txt")
    common=$(count_lines "$TMP_DIR/${prefix}.common.txt")

    echo -e "\n${BOLD}${label}:${NC}"
    echo -e "  ${GREEN}+ ${added} added${NC}    ${YELLOW}~ ${common} unchanged${NC}    ${RED}- ${removed} removed${NC}"

    print_list "$TMP_DIR/${prefix}.added.txt" "+" "$GREEN" ""
    if [[ "$NO_PRUNE" == "true" ]]; then
        print_list "$TMP_DIR/${prefix}.removed.txt" "-" "$RED" " (skipped: --no-prune)"
    else
        print_list "$TMP_DIR/${prefix}.removed.txt" "-" "$RED" ""
    fi
}

# === Apply helpers ===

is_first_install() {
    [[ ! -d "$TARGET_DIR/skills" ]] && [[ ! -d "$TARGET_DIR/agents" ]]
}

# content_in_sync <src> <tgt>  -- 0 if dirs identical (or both absent).
content_in_sync() {
    local src=$1 tgt=$2
    [[ ! -d "$src" && ! -d "$tgt" ]] && return 0
    [[ -d "$src" && ! -d "$tgt" ]] && return 1
    [[ ! -d "$src" && -d "$tgt" ]] && return 1
    diff -rq "$src" "$tgt" >/dev/null 2>&1
}

create_backup() {
    BACKUP_DIR="$TARGET_DIR/.backup-$(date +%Y%m%d-%H%M%S)"
    mkdir -p "$BACKUP_DIR"
    [[ -d "$TARGET_DIR/skills" ]] && cp -R "$TARGET_DIR/skills" "$BACKUP_DIR/"
    [[ -d "$TARGET_DIR/agents" ]] && cp -R "$TARGET_DIR/agents" "$BACKUP_DIR/"
    echo -e "${BLUE}i${NC} Backup created: $BACKUP_DIR"
}

# prune_removed <subdir> <prefix> <mode>
prune_removed() {
    local subdir=$1 prefix=$2 mode=$3
    local removed_file="$TMP_DIR/${prefix}.removed.txt"
    [[ -s "$removed_file" ]] || return 0
    while IFS= read -r name; do
        [[ -z "$name" ]] && continue
        if [[ "$mode" == "dirs" ]]; then
            rm -rf "$TARGET_DIR/$subdir/$name"
        else
            rm -f "$TARGET_DIR/$subdir/$name"
        fi
    done < "$removed_file"
}

# Recopy upstream skills/agents over target + chmod scripts.
copy_source() {
    mkdir -p "$TARGET_DIR"
    for dir in skills agents; do
        if [[ -d "$SOURCE_DIR/$dir" ]]; then
            cp -R "$SOURCE_DIR/$dir" "$TARGET_DIR/"
        fi
    done
    find "$TARGET_DIR/skills" -name "*.py" -exec chmod +x {} + 2>/dev/null || true
    find "$TARGET_DIR/skills" -name "*.sh" -exec chmod +x {} + 2>/dev/null || true
}

print_install_summary() {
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
}

# === Main flow ===

echo -e "\n${BLUE}${BOLD}=== Claude Code Skills Installer ===${NC}\n"
echo -e "${BLUE}i${NC} Target project: $PROJECT_ROOT"
echo -e "${BLUE}i${NC} Source: github.com/$REPO ($BRANCH branch)\n"

AUTH_METHOD=$(detect_auth_method)
if [[ "$AUTH_METHOD" == "none" ]]; then
    echo -e "${RED}x${NC} Not authenticated to GitHub (repo is private)."
    echo -e "  Pick one:"
    echo -e "    1. ${BOLD}gh auth login${NC}            (recommended for local dev)"
    echo -e "    2. ${BOLD}export GITHUB_TOKEN=...${NC}  (for CI; needs 'repo' scope)"
    echo -e "  Then re-run this script."
    exit 1
fi

echo -e "${BLUE}i${NC} Fetching skills from GitHub (auth: $AUTH_METHOD)..."
if ! fetch_tarball "$AUTH_METHOD" 2>/dev/null; then
    echo -e "${RED}x${NC} Failed to fetch tarball for $REPO@$BRANCH"
    echo -e "  Check your auth, network, and that the branch exists."
    exit 1
fi

# Find extracted directory (tar extracts as repo-{sha}/)
EXTRACTED=$(find "$TMP_DIR" -mindepth 1 -maxdepth 1 -type d | head -1)
SOURCE_DIR="$EXTRACTED/.claude"

if [[ ! -d "$SOURCE_DIR/skills" ]] && [[ ! -d "$SOURCE_DIR/agents" ]]; then
    echo -e "${RED}x${NC} No .claude/skills/ or .claude/agents/ found in repo"
    exit 1
fi

# Branch: first install vs update
if is_first_install; then
    # First install: simple inventory + confirm + copy + summary.
    echo -e "Components to install:"
    for dir in skills agents; do
        if [[ -d "$SOURCE_DIR/$dir" ]]; then
            d_count=$(find "$SOURCE_DIR/$dir" -mindepth 1 -maxdepth 1 -type d 2>/dev/null | wc -l | tr -d ' ')
            f_count=$(find "$SOURCE_DIR/$dir" -mindepth 1 -maxdepth 1 -type f 2>/dev/null | wc -l | tr -d ' ')
            echo -e "  ${GREEN}+${NC} .claude/$dir/ — $((d_count + f_count)) items"
        fi
    done
    echo ""

    if [[ "$DRY_RUN" == "true" ]]; then
        echo -e "${BLUE}i${NC} Dry run complete. Nothing changed."
        exit 0
    fi

    if [[ "$SKIP_CONFIRM" == "false" ]]; then
        read -p "Install skills & agents into $PROJECT_ROOT/.claude/? (y/N) " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            echo -e "${YELLOW}!${NC} Cancelled."
            exit 0
        fi
    fi

    copy_source
    print_install_summary
    exit 0
fi

# Update path: compute name-level diff, content-aware up-to-date check, apply.
compute_diff "$SOURCE_DIR/skills" "$TARGET_DIR/skills" dirs sk
compute_diff "$SOURCE_DIR/agents" "$TARGET_DIR/agents" files ag

display_diff "Skills" sk
display_diff "Agents" ag

# Up-to-date short-circuit. Use diff -rq to catch within-skill content updates
# missed by name-level diff. With --no-prune, target may have extras (removes
# we're skipping) so content_in_sync still reports diff; that's correct — we
# proceed and recopy common files.
if [[ "$NO_PRUNE" == "false" ]] \
&& content_in_sync "$SOURCE_DIR/skills" "$TARGET_DIR/skills" \
&& content_in_sync "$SOURCE_DIR/agents" "$TARGET_DIR/agents"; then
    echo ""
    echo -e "${GREEN}v${NC} Already up to date."
    exit 0
fi

if [[ "$DRY_RUN" == "true" ]]; then
    echo ""
    echo -e "${BLUE}i${NC} Dry run complete. Nothing changed."
    exit 0
fi

if [[ "$SKIP_CONFIRM" == "false" ]]; then
    echo ""
    read -p "Apply changes to $PROJECT_ROOT/.claude/? (Y/n) " -n 1 -r
    echo
    if [[ -n "$REPLY" && ! "$REPLY" =~ ^[Yy]$ ]]; then
        echo -e "${YELLOW}!${NC} Cancelled. No changes made."
        exit 0
    fi
fi

create_backup

if [[ "$NO_PRUNE" == "false" ]]; then
    prune_removed skills sk dirs
    prune_removed agents ag files
fi

copy_source

echo ""
echo -e "${GREEN}v${NC} Update complete."
echo -e "${BLUE}i${NC} Backup: $BACKUP_DIR (delete manually when no longer needed)"

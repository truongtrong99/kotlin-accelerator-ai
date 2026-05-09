#!/bin/bash
# =============================================================================
# Install Claude Code skills, agents, and Codex migration helper from kotlin-accelerator-ai repo.
# Run from ANY project directory — fetches .claude/skills/ and .claude/agents/
# from GitHub and installs them into your current project, plus
# scripts/migrate-claude-to-codex.py for Codex migration.
# ONLY installs items whose name starts with "kta-" (Kotlin/Android toolkit).
# Repo is PRIVATE — requires GitHub auth (gh CLI or GITHUB_TOKEN).
# Re-run to update; stale kta-* items get removed and a timestamped backup is
# auto-written to .claude/.backup-YYYYMMDD-HHMMSS/. Use --no-prune to keep
# any kta-* items you added locally. Non-kta-* items in your project are
# never touched.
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
FILTER_PREFIX="kta-"
MIGRATION_SCRIPT_REL="scripts/migrate-claude-to-codex.py"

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
TARGET_MIGRATION_SCRIPT="$PROJECT_ROOT/$MIGRATION_SCRIPT_REL"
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
# Filters to entries beginning with $FILTER_PREFIX so the installer only
# operates on kta-* items and never disturbs unrelated skills/agents.
list_names() {
    local dir=$1 mode=$2
    [[ ! -d "$dir" ]] && return 0
    case "$mode" in
        dirs)  find "$dir" -mindepth 1 -maxdepth 1 -type d -name "${FILTER_PREFIX}*" -exec basename {} \; | sort ;;
        files) find "$dir" -mindepth 1 -maxdepth 1 -type f -name "${FILTER_PREFIX}*" -exec basename {} \; | sort ;;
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

# First install if no kta-* items exist yet under skills/ or agents/.
# (Non-kta items in those dirs do not count — we install kta-* only.)
is_first_install() {
    local has_any=false
    for dir in skills agents; do
        if [[ -d "$TARGET_DIR/$dir" ]] \
            && find "$TARGET_DIR/$dir" -mindepth 1 -maxdepth 1 -name "${FILTER_PREFIX}*" \
                | grep -q .; then
            has_any=true
            break
        fi
    done
    [[ "$has_any" == "false" ]]
}

# content_in_sync <src> <tgt>  -- 0 if all kta-* entries are identical.
# Compares each kta-* entry individually so unrelated files in target are
# ignored. Missing-on-one-side counts as out-of-sync.
content_in_sync() {
    local src=$1 tgt=$2
    [[ ! -d "$src" && ! -d "$tgt" ]] && return 0
    [[ -d "$src" && ! -d "$tgt" ]] && return 1
    local name src_path tgt_path
    while IFS= read -r name; do
        [[ -z "$name" ]] && continue
        src_path="$src/$name"
        tgt_path="$tgt/$name"
        [[ -e "$tgt_path" ]] || return 1
        diff -rq "$src_path" "$tgt_path" >/dev/null 2>&1 || return 1
    done < <(find "$src" -mindepth 1 -maxdepth 1 -name "${FILTER_PREFIX}*" -exec basename {} \; 2>/dev/null)
    return 0
}

ensure_backup_dir() {
    if [[ -z "$BACKUP_DIR" ]]; then
        BACKUP_DIR="$TARGET_DIR/.backup-$(date +%Y%m%d-%H%M%S)"
        mkdir -p "$BACKUP_DIR"
        echo -e "${BLUE}i${NC} Backup created: $BACKUP_DIR"
    fi
}

create_backup() {
    ensure_backup_dir
    mkdir -p "$BACKUP_DIR"
    [[ -d "$TARGET_DIR/skills" ]] && cp -R "$TARGET_DIR/skills" "$BACKUP_DIR/"
    [[ -d "$TARGET_DIR/agents" ]] && cp -R "$TARGET_DIR/agents" "$BACKUP_DIR/"
}

migration_script_in_sync() {
    [[ -f "$SOURCE_MIGRATION_SCRIPT" ]] \
        && [[ -f "$TARGET_MIGRATION_SCRIPT" ]] \
        && cmp -s "$SOURCE_MIGRATION_SCRIPT" "$TARGET_MIGRATION_SCRIPT"
}

display_migration_script_status() {
    echo -e "\n${BOLD}Codex migration script:${NC}"
    if [[ ! -f "$TARGET_MIGRATION_SCRIPT" ]]; then
        echo -e "  ${GREEN}+${NC} $MIGRATION_SCRIPT_REL"
    elif migration_script_in_sync; then
        echo -e "  ${YELLOW}~${NC} $MIGRATION_SCRIPT_REL unchanged"
    else
        echo -e "  ${YELLOW}~${NC} $MIGRATION_SCRIPT_REL updated"
    fi
}

backup_migration_script_if_needed() {
    if [[ -f "$TARGET_MIGRATION_SCRIPT" ]] && ! migration_script_in_sync; then
        ensure_backup_dir
        mkdir -p "$BACKUP_DIR/scripts"
        cp "$TARGET_MIGRATION_SCRIPT" "$BACKUP_DIR/$MIGRATION_SCRIPT_REL"
    fi
}

copy_migration_script() {
    mkdir -p "$(dirname "$TARGET_MIGRATION_SCRIPT")"
    cp "$SOURCE_MIGRATION_SCRIPT" "$TARGET_MIGRATION_SCRIPT"
    chmod +x "$TARGET_MIGRATION_SCRIPT"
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

# Recopy upstream kta-* skills/agents over target + chmod scripts.
# Only entries matching $FILTER_PREFIX are copied; unrelated items in target
# are left untouched.
copy_source() {
    mkdir -p "$TARGET_DIR"
    for dir in skills agents; do
        local src="$SOURCE_DIR/$dir"
        local dst="$TARGET_DIR/$dir"
        [[ -d "$src" ]] || continue
        mkdir -p "$dst"
        # -R preserves dir trees; null-delim handles edge cases in names.
        find "$src" -mindepth 1 -maxdepth 1 -name "${FILTER_PREFIX}*" -print0 \
            | while IFS= read -r -d '' entry; do
                # Remove pre-existing kta-* entry to avoid stale files lingering
                # inside renamed/restructured skills.
                rm -rf "$dst/$(basename "$entry")"
                cp -R "$entry" "$dst/"
            done
    done
    find "$TARGET_DIR/skills" -name "*.py" -exec chmod +x {} + 2>/dev/null || true
    find "$TARGET_DIR/skills" -name "*.sh" -exec chmod +x {} + 2>/dev/null || true
}

print_install_summary() {
    echo ""
    echo -e "${BOLD}Installed skills (${FILTER_PREFIX}*):${NC}"
    for skill in "$TARGET_DIR/skills/${FILTER_PREFIX}"*/; do
        [[ -d "$skill" ]] && echo "  - $(basename "$skill")"
    done
    echo ""
    echo -e "${BOLD}Installed agents (${FILTER_PREFIX}*):${NC}"
    for agent in "$TARGET_DIR/agents/${FILTER_PREFIX}"*; do
        [[ -e "$agent" ]] && echo "  - $(basename "$agent" .md)"
    done
    echo ""
    echo -e "${BOLD}Installed Codex migration script:${NC}"
    echo "  - $MIGRATION_SCRIPT_REL"
    echo ""
    echo -e "${GREEN}${BOLD}Done!${NC} Restart Claude Code to pick up skills."
    echo -e "Type ${BOLD}/help${NC} in Claude Code to see available skills."
    echo -e "Run ${BOLD}python3 $MIGRATION_SCRIPT_REL${NC} to migrate kta-* skills and agents for Codex."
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
SOURCE_MIGRATION_SCRIPT="$EXTRACTED/$MIGRATION_SCRIPT_REL"

if [[ ! -d "$SOURCE_DIR/skills" ]] && [[ ! -d "$SOURCE_DIR/agents" ]]; then
    echo -e "${RED}x${NC} No .claude/skills/ or .claude/agents/ found in repo"
    exit 1
fi

if [[ ! -f "$SOURCE_MIGRATION_SCRIPT" ]]; then
    echo -e "${RED}x${NC} No $MIGRATION_SCRIPT_REL found in repo"
    exit 1
fi

# Verify upstream actually has kta-* entries; otherwise nothing to do.
upstream_kta_count=0
for dir in skills agents; do
    if [[ -d "$SOURCE_DIR/$dir" ]]; then
        c=$(find "$SOURCE_DIR/$dir" -mindepth 1 -maxdepth 1 -name "${FILTER_PREFIX}*" 2>/dev/null | wc -l | tr -d ' ')
        upstream_kta_count=$((upstream_kta_count + c))
    fi
done
if [[ "$upstream_kta_count" -eq 0 ]]; then
    echo -e "${RED}x${NC} No items matching '${FILTER_PREFIX}*' found in $REPO@$BRANCH"
    exit 1
fi

# Branch: first install vs update
if is_first_install; then
    # First install: simple inventory + confirm + copy + summary.
    echo -e "Components to install (${FILTER_PREFIX}* only):"
    for dir in skills agents; do
        if [[ -d "$SOURCE_DIR/$dir" ]]; then
            d_count=$(find "$SOURCE_DIR/$dir" -mindepth 1 -maxdepth 1 -type d -name "${FILTER_PREFIX}*" 2>/dev/null | wc -l | tr -d ' ')
            f_count=$(find "$SOURCE_DIR/$dir" -mindepth 1 -maxdepth 1 -type f -name "${FILTER_PREFIX}*" 2>/dev/null | wc -l | tr -d ' ')
            echo -e "  ${GREEN}+${NC} .claude/$dir/ — $((d_count + f_count)) items"
        fi
    done
    echo -e "  ${GREEN}+${NC} $MIGRATION_SCRIPT_REL"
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

    backup_migration_script_if_needed
    copy_source
    copy_migration_script
    print_install_summary
    exit 0
fi

# Update path: compute name-level diff, content-aware up-to-date check, apply.
compute_diff "$SOURCE_DIR/skills" "$TARGET_DIR/skills" dirs sk
compute_diff "$SOURCE_DIR/agents" "$TARGET_DIR/agents" files ag

display_diff "Skills" sk
display_diff "Agents" ag
display_migration_script_status

# Up-to-date short-circuit. Use diff -rq to catch within-skill content updates
# missed by name-level diff. With --no-prune, target may have extras (removes
# we're skipping) so content_in_sync still reports diff; that's correct — we
# proceed and recopy common files.
if [[ "$NO_PRUNE" == "false" ]] \
&& [[ "$(count_lines "$TMP_DIR/sk.removed.txt")" -eq 0 ]] \
&& [[ "$(count_lines "$TMP_DIR/ag.removed.txt")" -eq 0 ]] \
&& content_in_sync "$SOURCE_DIR/skills" "$TARGET_DIR/skills" \
&& content_in_sync "$SOURCE_DIR/agents" "$TARGET_DIR/agents" \
&& migration_script_in_sync; then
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
backup_migration_script_if_needed

if [[ "$NO_PRUNE" == "false" ]]; then
    prune_removed skills sk dirs
    prune_removed agents ag files
fi

copy_source
copy_migration_script

echo ""
echo -e "${GREEN}v${NC} Update complete."
echo -e "${BLUE}i${NC} Backup: $BACKUP_DIR (delete manually when no longer needed)"
echo -e "${BLUE}i${NC} Codex migration script: $MIGRATION_SCRIPT_REL"

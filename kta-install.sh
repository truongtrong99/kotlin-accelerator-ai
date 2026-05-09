#!/bin/bash
# Install KTA AI assets from the canonical ai/kta source into Claude, Codex, or both.
set -euo pipefail

PLATFORM="claude"
DRY_RUN=false
NO_PRUNE=false
BRANCH="master"
REPO="dan-tech-academy/kotlin-accelerator-ai"

usage() {
    cat <<'EOF'
Usage: kta-install.sh [options]

Options:
  --platform claude|codex|all  Target AI platform (default: claude)
  --dry-run                    Show planned changes without writing
  --no-prune                   Keep stale kta-* target assets
  --branch NAME                Fetch source from branch (default: master)
  -y, --yes                    Accepted for compatibility; no prompt is shown
  -h, --help                   Show help
EOF
}

while [[ "$#" -gt 0 ]]; do
    case "$1" in
        --platform) shift; PLATFORM="${1:-}" ;;
        --dry-run) DRY_RUN=true ;;
        --no-prune) NO_PRUNE=true ;;
        --branch) shift; BRANCH="${1:-}" ;;
        -y|--yes) ;;
        -h|--help) usage; exit 0 ;;
        *) echo "Unknown option: $1" >&2; usage; exit 1 ;;
    esac
    shift
done

case "$PLATFORM" in
    claude|codex|all) ;;
    *) echo "--platform must be claude, codex, or all" >&2; exit 1 ;;
esac

find_python() {
    if command -v python3 >/dev/null 2>&1; then echo python3; return 0; fi
    if command -v python >/dev/null 2>&1; then echo python; return 0; fi
    echo "python3 or python is required." >&2
    return 1
}

detect_auth() {
    if command -v gh >/dev/null 2>&1 && gh auth status >/dev/null 2>&1; then
        echo gh
    elif [[ -n "${GITHUB_TOKEN:-}" ]]; then
        echo token
    else
        echo none
    fi
}

fetch_tarball() {
    local method=$1
    case "$method" in
        gh) gh api "repos/$REPO/tarball/$BRANCH" | tar -xz -C "$TMP_DIR" ;;
        token)
            curl -fsSL -H "Authorization: Bearer $GITHUB_TOKEN" \
                -L "https://api.github.com/repos/$REPO/tarball/$BRANCH" \
                | tar -xz -C "$TMP_DIR"
            ;;
    esac
}

project_root="$(pwd)"
script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" >/dev/null 2>&1 && pwd)"
tmp_root=""

if [[ -f "$script_dir/ai/kta/manifest.json" && -f "$script_dir/scripts/kta-install-platform.py" ]]; then
    source_root="$script_dir"
else
    TMP_DIR=$(mktemp -d)
    tmp_root="$TMP_DIR"
    trap '[[ -n "$tmp_root" ]] && rm -rf "$tmp_root"' EXIT
    auth_method=$(detect_auth)
    if [[ "$auth_method" == "none" ]]; then
        echo "Not authenticated. Run gh auth login or set GITHUB_TOKEN." >&2
        exit 1
    fi
    echo "Fetching KTA AI assets from github.com/$REPO ($BRANCH)..."
    fetch_tarball "$auth_method"
    source_root="$(find "$TMP_DIR" -mindepth 1 -maxdepth 1 -type d | head -1)"
fi

args=(
    "$source_root/scripts/kta-install-platform.py"
    --source "$source_root/ai/kta"
    --project-root "$project_root"
    --platform "$PLATFORM"
)
[[ "$DRY_RUN" == "true" ]] && args+=(--dry-run)
[[ "$NO_PRUNE" == "true" ]] && args+=(--no-prune)

"$(find_python)" "${args[@]}"

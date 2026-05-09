#!/bin/bash
# Install KTA AI assets from the canonical ai/kta source into Claude, Codex, or both.
set -euo pipefail

PLATFORM="all"
DRY_RUN=false
NO_PRUNE=false
BRANCH="master"
REPO="dan-tech-academy/kotlin-accelerator-ai"
DRE_REPO="dantech0xff/dre-kt"
DRE_BRANCH="master"
DRE_INSTALL_PATH="install-skill.sh"

usage() {
    cat <<'EOF'
Usage: kta-install.sh [options]

Options:
  --platform claude|codex|all  Target AI platform for KTA assets (default: all)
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

fetch_dre_installer() {
    local api_path="repos/$DRE_REPO/contents/$DRE_INSTALL_PATH?ref=$DRE_BRANCH"

    if ! command -v gh >/dev/null 2>&1; then
        echo "GitHub CLI (gh) is required to install dre-integrate." >&2
        return 1
    fi

    if [[ -z "${GH_TOKEN:-}" && -n "${GITHUB_TOKEN:-}" ]]; then
        GH_TOKEN="$GITHUB_TOKEN" gh api -H "Accept: application/vnd.github.raw" "$api_path"
    else
        gh api -H "Accept: application/vnd.github.raw" "$api_path"
    fi
}

install_dre_integrate_skill() {
    echo "Installing dre-integrate skill to Claude and Codex..."
    fetch_dre_installer \
        | env CLAUDE_HOME="$project_root/.claude" CODEX_HOME="$project_root/.codex" bash -s -- --all
}

project_root="$(pwd)"
script_source="${BASH_SOURCE[0]:-}"
if [[ -n "$script_source" && -f "$script_source" ]]; then
    script_dir="$(cd "$(dirname "$script_source")" >/dev/null 2>&1 && pwd)"
else
    script_dir=""
fi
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

if [[ "$DRY_RUN" == "true" ]]; then
    echo "Would install dre-integrate skill to $project_root/.claude and $project_root/.codex"
else
    install_dre_integrate_skill
fi

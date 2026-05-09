#!/usr/bin/env python3
"""CLI entrypoint for installing KTA AI assets into platform directories."""
import argparse
import sys
from pathlib import Path

from kta_installer_core import install_platforms


def parse_args():
    parser = argparse.ArgumentParser(description="Install KTA AI skills/agents from ai/kta.")
    parser.add_argument("--source", default="ai/kta", help="Canonical KTA AI source directory.")
    parser.add_argument("--project-root", default=".", help="Project root containing target AI platform dirs.")
    parser.add_argument("--platform", choices=("claude", "codex", "all"), default="claude")
    parser.add_argument("--dry-run", action="store_true", help="Print planned changes without writing.")
    parser.add_argument("--no-prune", action="store_true", help="Keep stale kta-* target assets.")
    return parser.parse_args()


def main():
    args = parse_args()
    source = Path(args.source).expanduser().resolve()
    project_root = Path(args.project_root).expanduser().resolve()
    if not (source / "manifest.json").exists():
        print(f"KTA source not found: {source}", file=sys.stderr)
        return 2
    install_platforms(source, project_root, args.platform, args.dry_run, args.no_prune)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

#!/usr/bin/env python3
"""Compatibility wrapper: generate Codex KTA assets from the ai/kta source."""
import argparse
import shutil
import sys
import tempfile
from pathlib import Path

from kta_installer_core import install_platforms


def parse_args():
    parser = argparse.ArgumentParser(description="Generate Codex KTA skills from ai/kta source.")
    parser.add_argument("--source", default="ai/kta", help="Canonical KTA AI source directory.")
    parser.add_argument("--dry-run", action="store_true", help="Preview Codex writes without writing.")
    parser.add_argument("--output", help="Write generated .codex tree here for inspection.")
    parser.add_argument("--project-root", default=".", help="Project root for .codex output.")
    group = parser.add_mutually_exclusive_group()
    group.add_argument("--overwrite", dest="overwrite", action="store_true", help="Replace output path if needed.")
    group.add_argument("--no-overwrite", dest="overwrite", action="store_false", help="Fail if output path exists.")
    parser.set_defaults(overwrite=True)
    return parser.parse_args()


def generate_to_output(source, output, overwrite):
    output = output.expanduser().resolve()
    if output.exists() and not overwrite:
        print(f"Output already exists: {output}", file=sys.stderr)
        return 1
    with tempfile.TemporaryDirectory() as tmp:
        tmp_root = Path(tmp)
        install_platforms(source, tmp_root, "codex", dry_run=False, no_prune=False)
        merge_codex_output(tmp_root / ".codex", output)
    print(f"Codex migration wrote {output}")
    return 0


def merge_codex_output(generated, output):
    output.mkdir(parents=True, exist_ok=True)
    for subdir, pattern in (("skills", "kta-*"), ("agents", "kta_*.toml")):
        target_dir = output / subdir
        target_dir.mkdir(parents=True, exist_ok=True)
        for stale in target_dir.glob(pattern):
            shutil.rmtree(stale) if stale.is_dir() else stale.unlink()
        for src in (generated / subdir).glob(pattern):
            dest = target_dir / src.name
            if src.is_dir():
                shutil.copytree(src, dest)
            else:
                shutil.copy2(src, dest)


def main():
    args = parse_args()
    source = Path(args.source).expanduser().resolve()
    if not (source / "manifest.json").exists():
        print(f"KTA source not found: {source}", file=sys.stderr)
        return 2
    if args.output and args.dry_run:
        print("Use either --output or --dry-run, not both.", file=sys.stderr)
        return 2
    if args.output:
        return generate_to_output(source, Path(args.output), args.overwrite)
    project_root = Path(args.project_root).expanduser().resolve()
    install_platforms(source, project_root, "codex", dry_run=args.dry_run, no_prune=False)
    print("Restart Codex to load generated KTA skills and agents." if not args.dry_run else "Dry run only.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

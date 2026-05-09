#!/usr/bin/env python3
"""Migrate repo-local kta-* Claude skills and agents into Codex-compatible copies."""
import argparse, json, re, shutil, sys
from pathlib import Path
SKIP_FILES = {".DS_Store"}; FILTER_PREFIX = "kta-"
MARKERS = ("AskUserQuestion", "subagent_type", "CLAUDE.md", ".claude", "Task tool", "Agent tool", "Skill tool")
MODEL_MAP = {"opus": "gpt-5.5", "sonnet": "gpt-5.4", "haiku": "gpt-5.4-mini"}
def parse_args():
    parser = argparse.ArgumentParser(description="Install project-local Codex skills from kta-* .claude sources.")
    parser.add_argument("--source", default=".claude", help="Claude source directory.")
    parser.add_argument("--dry-run", action="store_true", help="Validate migration without writing files.")
    parser.add_argument("--output", help="Write migrated .codex tree here for inspection.")
    parser.add_argument("--project-root", default=".", help="Project root for .codex and .codex-plugin output.")
    group = parser.add_mutually_exclusive_group()
    group.add_argument("--overwrite", dest="overwrite", action="store_true", help="Replace existing destination files (default).")
    group.add_argument("--no-overwrite", dest="overwrite", action="store_false", help="Fail if migrated files already exist.")
    parser.set_defaults(overwrite=True)
    return parser.parse_args()
def split_frontmatter(text):
    if not text.startswith("---\n"):
        return {}, None, text
    end = text.find("\n---", 4)
    if end == -1:
        return {}, None, text
    raw = text[4:end]
    meta = {}
    for line in raw.splitlines():
        match = re.match(r"^([A-Za-z0-9_-]+):\s*(.*)$", line)
        if match:
            meta[match.group(1)] = match.group(2).strip().strip("\"'")
    return meta, raw, text[end + 4 :].lstrip("\n")
def first_sentence(body, fallback):
    for line in body.splitlines():
        if line.lstrip().startswith("#"):
            continue
        clean = line.strip(" #`")
        if clean and not clean.startswith(("-", "|", "---")):
            return clean[:180]
    return fallback
q = lambda value: json.dumps(value, ensure_ascii=True); agent_id = lambda name: re.sub(r"[^a-z0-9_]+", "_", name.lower().replace("-", "_")).strip("_")
title = lambda name: " ".join(part.upper() if part == "kta" else part.capitalize() for part in name.split("-"))
toml = lambda value: "'''\n" + value.rstrip() + "\n'''" if "'''" not in value else q(value)
def rewrite(text, skill_name=None, agent_names=None):
    if skill_name:
        text = text.replace(f".claude/skills/{skill_name}/", "")
        text = text.replace(f"~/.claude/skills/{skill_name}/", "")
    replacements = {
        "~/.claude/skills/.venv/bin/python3": "python3",
        "$HOME/.claude/agents": ".codex/agents",
        "$HOME/.claude/skills": ".codex/skills",
        "~/.claude/agents": ".codex/agents",
        "~/.claude/skills": ".codex/skills",
        ".claude/agents/": ".codex/agents/",
        ".claude/skills": ".codex/skills",
        "CLAUDE.md": "AGENTS.md",
        "AskUserQuestion": "request_user_input when available; otherwise ask a concise question",
        "subagent_type": "agent_type",
        "Task tool": "spawn_agent tool",
        "Agent tool": "spawn_agent tool",
        "Skill tool": "Codex skill invocation",
        ".claude": ".codex",
    }
    for before, after in replacements.items():
        text = text.replace(before, after)
    for before, after in (agent_names or {}).items():
        text = text.replace(before, after)
    return text
def frontmatter(raw, name, description, skill_name, agent_names):
    if raw is None:
        return f"---\nname: {name}\ndescription: {q(description)}\n---\n\n"
    lines = raw.splitlines()
    keys = {line.split(":", 1)[0].strip() for line in lines if ":" in line}
    if "name" not in keys:
        lines.insert(0, f"name: {name}")
    if "description" not in keys:
        lines.insert(1 if "name" in keys else 0, f"description: {q(description)}")
    return "---\n" + rewrite("\n".join(lines), skill_name, agent_names).rstrip() + "\n---\n\n"
def openai_yaml(name, description):
    short = description[:61].rstrip() + ("..." if len(description) > 64 else "")
    prompt = f"Use ${name} to {description[:90].rstrip('.').lower()}."
    return "\n".join(("interface:", f"  display_name: {q(title(name))}", f"  short_description: {q(short)}",
        f"  default_prompt: {q(prompt)}", "policy:", "  allow_implicit_invocation: true", ""))
def copy_tree(src, dest, overwrite):
    if dest.exists():
        if not overwrite:
            raise FileExistsError(dest)
        shutil.rmtree(dest)
    def ignore(_dir, names):
        return {n for n in names if n in SKIP_FILES or n == "__pycache__" or n.endswith(".pyc")}
    shutil.copytree(src, dest, ignore=ignore)
def rewrite_files(root, skill_name, agent_names):
    binary_suffixes = {".png", ".jpg", ".jpeg", ".gif"}
    for path in root.rglob("*"):
        if not path.is_file() or path.name in SKIP_FILES or path.suffix in binary_suffixes:
            continue
        original = path.read_text(errors="ignore")
        migrated = rewrite(original, skill_name, agent_names)
        if migrated != original:
            path.write_text(migrated)
def warning_lines(label, texts):
    joined = "\n".join(texts)
    return [f"{label}: retained marker `{marker}`" for marker in MARKERS if marker in joined]
def safe_texts(root, skill_name, agent_names):
    texts = []
    for path in root.rglob("*"):
        if path.is_file() and path.name not in SKIP_FILES:
            texts.append(rewrite(path.read_text(errors="ignore"), skill_name, agent_names))
    return texts
def migrate_skill(src, target, overwrite, agent_names):
    name = src.name
    meta, raw, body = split_frontmatter((src / "SKILL.md").read_text())
    desc = rewrite(meta.get("description") or first_sentence(body, f"Migrated Claude skill: {name}."))
    migrated = frontmatter(raw, name, desc, name, agent_names) + rewrite(body, name, agent_names).rstrip() + "\n"
    if target is None:
        return warning_lines(name, [migrated] + safe_texts(src, name, agent_names))
    dest = target / "skills" / name
    copy_tree(src, dest, overwrite)
    rewrite_files(dest, name, agent_names)
    (dest / "SKILL.md").write_text(migrated)
    (dest / "agents").mkdir(exist_ok=True)
    (dest / "agents" / "openai.yaml").write_text(openai_yaml(name, desc))
    return warning_lines(name, safe_texts(dest, name, agent_names))
def migrate_agent(src, target, overwrite, agent_names):
    meta, _raw, body = split_frontmatter(src.read_text())
    original = meta.get("name") or src.stem
    name = agent_names.get(original, agent_id(original))
    desc = rewrite(meta.get("description", f"Migrated Claude agent: {original}."), None, agent_names)
    body = f"Migrated from Claude agent `{original}`.\nDescription: {desc}\n\n" + rewrite(body, None, agent_names)
    if target is None:
        return warning_lines(name, [body])
    dest = target / "agents" / f"{name}.toml"
    dest.parent.mkdir(parents=True, exist_ok=True)
    model = MODEL_MAP.get(meta.get("model", "").lower(), "gpt-5.5")
    dest.write_text(f"name = {q(name)}\ndescription = {q(desc)}\nmodel = {q(model)}\n\ndeveloper_instructions = {toml(body)}\n")
    return warning_lines(name, [dest.read_text()])
def skill_dirs(source):
    root = source / "skills"
    return sorted(p for p in root.iterdir() if p.name.startswith(FILTER_PREFIX) and (p / "SKILL.md").is_file()) if root.exists() else []
def agent_files(source):
    root = source / "agents"; return sorted(root.glob(f"{FILTER_PREFIX}*.md")) if root.exists() else []
def write_project_plugin(root):
    name = agent_id(root.name).replace("_", "-")
    data = {"name": name, "version": "0.1.0", "description": f"Project-local Codex skills for {root.name}.",
        "author": {"name": "Local Project"}, "license": "UNLICENSED", "keywords": ["codex", "skills", "project"],
        "skills": "./.codex/skills/", "interface": {"displayName": title(name),
        "shortDescription": "Project-local Codex skills",
        "longDescription": f"Migrated project-local Codex skills generated from {root.name} Claude skills.",
        "developerName": "Local Project", "category": "Productivity", "capabilities": ["Read", "Write"],
        "defaultPrompt": ["Use the project-local skills for this repository."]}}
    path = root / ".codex-plugin" / "plugin.json"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")
def main():
    args = parse_args()
    if args.output and args.dry_run:
        print("Use either --output or --dry-run, not both.", file=sys.stderr)
        return 2
    source = Path(args.source).expanduser().resolve()
    if not source.exists():
        print(f"Source not found: {source}", file=sys.stderr)
        return 2
    project_root = Path(args.project_root).expanduser().resolve()
    target = None if args.dry_run else (Path(args.output).expanduser().resolve() if args.output else project_root / ".codex")
    if target:
        (target / "skills").mkdir(parents=True, exist_ok=True); (target / "agents").mkdir(parents=True, exist_ok=True)
    agents = agent_files(source)
    agent_names = {}
    agent_targets = []
    for path in agents:
        meta, _raw, _body = split_frontmatter(path.read_text())
        original = meta.get("name") or path.stem
        agent_names[original] = agent_id(original)
        if target: agent_targets.append(target / "agents" / f"{agent_names[original]}.toml")
    skills = skill_dirs(source)
    if target and not args.overwrite:
        conflicts = [target / "skills" / p.name for p in skills if (target / "skills" / p.name).exists()]
        conflicts += [path for path in agent_targets if path.exists()]
        plugin_path = None if args.output else project_root / ".codex-plugin" / "plugin.json"
        conflicts += [plugin_path] if plugin_path and plugin_path.exists() else []
        if conflicts:
            print("Destination already contains migrated files. Re-run with --overwrite:", file=sys.stderr)
            print("\n".join(str(path) for path in conflicts), file=sys.stderr)
            return 1
    warnings = []
    for path in skills:
        warnings.extend(migrate_skill(path, target, args.overwrite, agent_names))
    for path in agents:
        warnings.extend(migrate_agent(path, target, args.overwrite, agent_names))
    if target and not args.output:
        write_project_plugin(project_root)
    mode = "dry-run" if target is None else f"wrote {target}"
    print(f"Codex migration {mode}: {len(skills)} {FILTER_PREFIX}* skill(s), {len(agents)} {FILTER_PREFIX}* agent(s).")
    if warnings:
        print("Warnings:")
        print("\n".join(f"- {warning}" for warning in warnings))
    print("Restart Codex to load migrated skills and agents." if target else "Dry run only; no files written.")
    return 0
if __name__ == "__main__":
    raise SystemExit(main())

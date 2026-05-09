"""Rendering helpers for KTA AI platform targets."""
import json
import re
import shutil

FILTER_PREFIX = "kta-"
SKIP_NAMES = {".DS_Store", "__pycache__"}
TEXT_SUFFIXES = {".md", ".py", ".sh", ".kts", ".kt", ".json", ".yaml", ".yml", ".toml", ".txt"}
MODEL_MAP = {"opus": "gpt-5.5", "sonnet": "gpt-5.4", "haiku": "gpt-5.4-mini"}


def load_json(path):
    return json.loads(path.read_text())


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
        clean = line.strip(" #`")
        if clean and not clean.startswith(("-", "|", "---")):
            return clean[:180]
    return fallback


def q(value):
    return json.dumps(value, ensure_ascii=True)


def agent_id(name):
    return re.sub(r"[^a-z0-9_]+", "_", name.lower().replace("-", "_")).strip("_")


def title(name):
    return " ".join(part.upper() if part == "kta" else part.capitalize() for part in name.split("-"))


def toml(value):
    value = value.rstrip()
    return "'''\n" + value + "\n'''" if "'''" not in value else q(value)


def source_items(source):
    manifest = load_json(source / "manifest.json")
    skills = [source / "skills" / name for name in manifest["skills"] if name.startswith(FILTER_PREFIX)]
    agents = [source / "agents" / name for name in manifest["agents"] if name.startswith(FILTER_PREFIX)]
    missing = [str(path) for path in skills + agents if not path.exists()]
    if missing:
        raise FileNotFoundError("Missing manifest assets:\n" + "\n".join(missing))
    return skills, agents


def load_tool_map(source, platform):
    return load_json(source / "platforms" / platform / "tool-map.json")


def add_tooling(text, tool_map):
    if "## Platform Tooling" in text:
        return text
    _meta, raw, body = split_frontmatter(text)
    prefix = f"---\n{raw}\n---\n\n" if raw is not None else ""
    bullets = "\n".join(f"- {line}" for line in tool_map["tooling"])
    return f"{prefix}## Platform Tooling\n\n{bullets}\n\n{body}"


def render_text(text, tool_map, inject_tooling=False):
    if inject_tooling:
        text = add_tooling(text, tool_map)
    for token, value in tool_map["tokens"].items():
        text = text.replace("{{" + token + "}}", value)
    return text


def copy_render_tree(src, dest, tool_map, inject_skill_tooling):
    if dest.exists():
        shutil.rmtree(dest)

    def ignore(_dir, names):
        return {name for name in names if name in SKIP_NAMES or name.endswith(".pyc")}

    shutil.copytree(src, dest, ignore=ignore)
    for path in dest.rglob("*"):
        if not path.is_file() or path.name in SKIP_NAMES or path.suffix not in TEXT_SUFFIXES:
            continue
        inject = inject_skill_tooling and path.name == "SKILL.md"
        path.write_text(render_text(path.read_text(errors="ignore"), tool_map, inject))
    for path in dest.rglob("*"):
        if path.suffix in {".py", ".sh"}:
            path.chmod(path.stat().st_mode | 0o111)


def openai_yaml(name, description):
    short = description[:61].rstrip() + ("..." if len(description) > 64 else "")
    prompt = f"Use ${name} to {description[:90].rstrip('.').lower()}."
    return "\n".join((
        "interface:",
        f"  display_name: {q(title(name))}",
        f"  short_description: {q(short)}",
        f"  default_prompt: {q(prompt)}",
        "policy:",
        "  allow_implicit_invocation: true",
        "",
    ))


def write_codex_plugin(project_root):
    path = project_root / ".codex-plugin" / "plugin.json"
    if path.exists():
        return
    name = agent_id(project_root.name).replace("_", "-")
    data = {
        "name": name,
        "version": "0.1.0",
        "description": f"KTA Codex skills for {project_root.name}.",
        "author": {"name": "Local Project"},
        "license": "UNLICENSED",
        "keywords": ["codex", "skills", "kta"],
        "skills": "./.codex/skills/",
        "interface": {
            "displayName": title(name),
            "shortDescription": "KTA Codex skills",
            "longDescription": "Generated KTA Codex skills from ai/kta source.",
            "developerName": "Local Project",
            "category": "Productivity",
            "capabilities": ["Read", "Write"],
            "defaultPrompt": ["Use the KTA skills for this repository."],
        },
    }
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")

"""Install KTA AI assets into supported AI platform directories."""
import shutil
import time

from kta_platform_render import (
    FILTER_PREFIX,
    MODEL_MAP,
    add_tooling,
    agent_id,
    copy_render_tree,
    first_sentence,
    load_tool_map,
    openai_yaml,
    q,
    render_text,
    source_items,
    split_frontmatter,
    toml,
    write_codex_plugin,
)


def backup_existing(root, paths):
    existing = [path for path in paths if path.exists()]
    if not existing:
        return None
    backup = root / f".backup-{time.strftime('%Y%m%d-%H%M%S')}"
    for path in existing:
        rel = path.relative_to(root)
        dest = backup / rel
        dest.parent.mkdir(parents=True, exist_ok=True)
        if path.is_dir():
            shutil.copytree(path, dest, dirs_exist_ok=True)
        else:
            shutil.copy2(path, dest)
    return backup


def stale_paths(target_dir, subdir, pattern, keep_names):
    root = target_dir / subdir
    if not root.exists():
        return []
    return [path for path in root.glob(pattern) if path.name not in keep_names]


def print_plan(platform, writes, removes, dry_run):
    verb = "Would update" if dry_run else "Updating"
    print(f"{verb} {platform}: {len(writes)} write(s), {len(removes)} removal(s)")
    for path in removes:
        print(f"  - remove {path}")
    for path in writes:
        print(f"  - write {path}")


def install_claude(source, project_root, dry_run, no_prune):
    skills, agents = source_items(source)
    tool_map = load_tool_map(source, "claude")
    target = project_root / ".claude"
    keep_skills = {path.name for path in skills}
    keep_agents = {path.name for path in agents}
    writes = [target / "skills" / path.name for path in skills]
    writes += [target / "agents" / path.name for path in agents]
    removes = [] if no_prune else stale_paths(target, "skills", f"{FILTER_PREFIX}*", keep_skills)
    removes += [] if no_prune else stale_paths(target, "agents", f"{FILTER_PREFIX}*", keep_agents)
    print_plan("claude", writes, removes, dry_run)
    if dry_run:
        return
    backup = backup_existing(target, writes + removes)
    for path in removes:
        shutil.rmtree(path) if path.is_dir() else path.unlink()
    for skill in skills:
        copy_render_tree(skill, target / "skills" / skill.name, tool_map, True)
    (target / "agents").mkdir(parents=True, exist_ok=True)
    for agent in agents:
        text = render_text(add_tooling(agent.read_text(), tool_map), tool_map)
        (target / "agents" / agent.name).write_text(text)
    if backup:
        print(f"Backup: {backup}")


def install_codex(source, project_root, dry_run, no_prune):
    skills, agents = source_items(source)
    tool_map = load_tool_map(source, "codex")
    target = project_root / ".codex"
    keep_skills = {path.name for path in skills}
    keep_agents = {agent_id(path.stem) + ".toml" for path in agents}
    writes = [target / "skills" / path.name for path in skills]
    writes += [target / "agents" / name for name in keep_agents]
    removes = [] if no_prune else stale_paths(target, "skills", f"{FILTER_PREFIX}*", keep_skills)
    removes += [] if no_prune else stale_paths(target, "agents", "kta_*.toml", keep_agents)
    print_plan("codex", writes, removes, dry_run)
    if dry_run:
        return
    backup = backup_existing(target, writes + removes)
    for path in removes:
        shutil.rmtree(path) if path.is_dir() else path.unlink()
    for skill in skills:
        write_codex_skill(skill, target, tool_map)
    (target / "agents").mkdir(parents=True, exist_ok=True)
    for agent in agents:
        write_codex_agent(agent, target, tool_map)
    write_codex_plugin(project_root)
    if backup:
        print(f"Backup: {backup}")


def write_codex_skill(skill, target, tool_map):
    dest = target / "skills" / skill.name
    meta, _raw, body = split_frontmatter((skill / "SKILL.md").read_text())
    fallback = f"KTA skill: {skill.name}."
    desc = render_text(meta.get("description") or first_sentence(body, fallback), tool_map)
    copy_render_tree(skill, dest, tool_map, True)
    (dest / "agents").mkdir(exist_ok=True)
    (dest / "agents" / "openai.yaml").write_text(openai_yaml(skill.name, desc))


def write_codex_agent(agent, target, tool_map):
    meta, _raw, body = split_frontmatter(agent.read_text())
    original = meta.get("name") or agent.stem
    name = agent_id(original)
    desc = render_text(meta.get("description", f"KTA agent: {original}."), tool_map)
    rendered = render_text(add_tooling(body, tool_map), tool_map)
    model = MODEL_MAP.get(meta.get("model", "").lower(), "gpt-5.5")
    (target / "agents" / f"{name}.toml").write_text(
        f"name = {q(name)}\ndescription = {q(desc)}\nmodel = {q(model)}\n\n"
        f"developer_instructions = {toml(rendered)}\n"
    )


def install_platforms(source, project_root, platform, dry_run=False, no_prune=False):
    platforms = ("claude", "codex") if platform == "all" else (platform,)
    for current in platforms:
        if current == "claude":
            install_claude(source, project_root, dry_run, no_prune)
        else:
            install_codex(source, project_root, dry_run, no_prune)

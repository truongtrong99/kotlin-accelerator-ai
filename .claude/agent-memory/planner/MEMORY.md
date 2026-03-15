# Planner Agent Memory

## Project: kotlin-accelerator-ai
- **Stack**: Kotlin 2.3.0, Compose BOM 2025.12.01, Koin 4.1.1
- **Prefix**: `Qzds` (Quiz Design System)
- **Namespace**: `com.creative.aiquiz`
- **Module structure**: Multi-module with `:theme`, `:ui-components`, `:core`, `:data`, `:domain`, `:feature:*`
- **Token architecture**: Three-layer (Primitive -> Semantic -> Component), lives in `:theme` module

## Skill Design Patterns
- Skills live at project-level (`.claude/skills/`) or global (`~/.claude/skills/`)
- Project-level takes precedence over global
- SKILL.md should stay under 200 lines; detail goes in `references/*.md`
- Scripts run via `~/.claude/skills/.venv/bin/python3` (never global pip)
- Templates use `{Prefix}` placeholder system, `com.example.theme` as generic package

## Discovery/Brainstorm Phase Design
- 8-10 questions optimal for skill discovery phases
- Progressive disclosure: conditional follow-ups based on earlier answers
- Ground questions in concrete choices (tight/balanced/spacious), not abstract philosophy
- 4 stages: Context -> Scope -> Grounding -> Validation
- Output = structured context block that drives downstream reference/template loading

## Plan Structure Conventions
- Plan dir naming from hook: `plans/{date}-{slug}/`
- Always run `node $HOME/.claude/scripts/set-active-plan.cjs {plan-dir}` after creating plan
- Phase files: `phase-XX-descriptive-name.md`
- Reports: `plans/reports/{role}-{date}-{slug}.md`
- YAGNI aggressively: defer M2 support, config schemas, generation scripts unless explicitly needed

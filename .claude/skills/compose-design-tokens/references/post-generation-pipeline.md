# Post-Generation Pipeline

MANDATORY 4-phase pipeline after token file generation.

## Phase 1: Create Token-Backed Components

Load `references/component-implementation-requirements.md` for full specs.

**P0 components (always created):**
- `{Prefix}Surface` — token-backed Surface wrapper
- `{Prefix}Background` — fullscreen background with token color
- `{Prefix}Text` — Text with token typography + color defaults
- `{Prefix}Label` — small text variant for labels/captions

**P1 components (created when matching component tokens exist):**
- `{Prefix}FilledButton`, `{Prefix}OutlinedButton`, `{Prefix}TextButton`
- `{Prefix}Card`, `{Prefix}OutlinedCard`
- `{Prefix}TextField`
- `{Prefix}Dialog`

**P2 components (comprehensive scope only):**
- `{Prefix}BottomSheet`, `{Prefix}Snackbar`, `{Prefix}TopBar`
- `{Prefix}Badge`, `{Prefix}Chip`, `{Prefix}Divider`, `{Prefix}SkeletonRow`

**Rules:**
- Every component reads tokens via `{Prefix}Theme.*` — zero hardcoded values
- Every component file includes at least one `@Preview`
- Components go in UI module, NOT theme module

## Phase 2: Recreate Source Screens (when source exists)

When tokens originate from a visual source (screenshot/PNG, Figma frame, or Stitch screen), MUST recreate the **actual screen(s)** as production-ready Compose code. Load `references/source-screen-recreation.md` for full protocol.

| Source | What to Recreate |
|--------|-----------------|
| **Screenshot/PNG** | Analyze layout, hierarchy, components → build matching Compose screen |
| **Figma** | Fetch frames/pages via MCP → recreate each as Compose screen |
| **Stitch** | Fetch screen code/image via MCP → translate to Compose |
| **Creative/Direct** | Skip — no source screen |

**Multi-screen sources:** Use `references/screen-selection-workflow.md` for screen picker. Recreate each selected screen as `{Prefix}{ScreenName}Recreation.kt`.

**Recreation rules:**
- Each screen = standalone `@Composable` (no ViewModel — pure UI)
- Use ONLY token-backed components + `{Prefix}Theme.*` accessors
- Match source layout: column/row arrangement, spacing, hierarchy
- Include `@Preview` with light + dark theme variants
- For advanced layout mapping: load `references/figma-advanced-layout-mapping.md` or `references/stitch-advanced-css-mapping.md`
- For image/icon handling: load `references/asset-icon-pipeline.md`

## Phase 3: Token Showcase Screen

Load `references/token-showcase-screen.md` for full template. Displays ALL created components:
- Color palette swatches (all semantic colors)
- Typography scale (representative styles)
- Spacing & shape samples
- All component variants (enabled + disabled states)
- Light/dark theme `@Preview` functions

## Phase 4: Delegate to @compose-developer

Spawn via `Agent` tool with `subagent_type: "compose-developer"`:
```
prompt: "Implement token-backed components, recreate source screens, and build showcase.
  Token files: {list .kt paths}
  Token classes: {Prefix}PrimitiveColors, {Prefix}ColorTokens, etc.
  Components to create: {list from Phase 1}
  Screens to recreate: {list screen names + descriptions from Phase 2}
  Source type: {screenshot|figma|stitch|creative|direct}
  Source reference: {file path, Figma URL, or Stitch screenId}
  Showcase screen: {Prefix}TokenShowcaseScreen
  Task: {see scenarios below}
  Work context: {project_root} | Module: {target_module}"
```

**Delegation scenarios:**
- **Screenshot → tokens** → "Recreate screenshot UI as Compose screen, create P0+P1 components, build showcase"
- **Figma → tokens** → "Recreate selected Figma screens as Compose, create components, build showcase"
- **Stitch → tokens** → "Recreate selected Stitch screens as Compose, create components, build showcase"
- **New token system** → "Create all P0+P1 components, showcase screen, update ThemeProvider"
- **Component tokens** → "Create/update `{Component}` using `{ComponentTokens}`, add to showcase"
- **Audit found hardcoded** → "Replace hardcoded values in `{file_list}` with design tokens"

The agent will: discover conventions → scout → implement → compile-check → validate.

**Skip delegation when:** user says "just generate tokens" / "tokens only", or audit `--fix-suggestions` only.

# Google Stitch MCP Integration

Extract Design DNA (colors, typography, spacing, layouts) from Google Stitch screens and convert to Kotlin Compose tokens.

## What is Stitch?

Google Stitch (stitch.withgoogle.com) generates UI designs + HTML/CSS from text prompts, powered by Gemini. Stitch MCP exposes these designs to AI coding agents.

## Detection

Check for Stitch MCP tools matching `mcp__stitch__*` pattern.

**If available**: Use live mode below.
**If not**: Guide user to setup (see Setup section).

## Setup

### Quick Setup (Recommended)
```bash
npx @_davideast/stitch-mcp init
```
Wizard handles gcloud auth, OAuth, and MCP client config.

### Manual MCP Config

Add to project `.mcp.json`:
```json
{
  "mcpServers": {
    "stitch": {
      "command": "npx",
      "args": ["@_davideast/stitch-mcp", "proxy"]
    }
  }
}
```

With system gcloud:
```json
{
  "mcpServers": {
    "stitch": {
      "command": "npx",
      "args": ["@_davideast/stitch-mcp", "proxy"],
      "env": {
        "STITCH_USE_SYSTEM_GCLOUD": "1"
      }
    }
  }
}
```

### Auth Options
- **OAuth (default)**: `npx @_davideast/stitch-mcp init` handles it
- **API key**: `STITCH_API_KEY=<key>` in env
- **gcloud**: `gcloud auth application-default login`

## Available MCP Tools

| Tool | Purpose |
|------|---------|
| `extract_design_context` | Extract Design DNA: fonts, colors, layouts from a screen |
| `generate_screen_from_text` | Generate new screen from text prompt + optional design context |
| `fetch_screen_code` | Download raw HTML/CSS code of a screen |
| `fetch_screen_image` | Download high-res screenshot (base64) |
| `list_projects` | List all Stitch projects |
| `list_screens` | List screens in a project |
| `get_project` | Get project details |
| `get_screen` | Get screen metadata |
| `create_project` | Create new project |

## Workflow: Stitch → Kotlin Compose Tokens

### Step 1: Find the Screen

```
mcp__stitch__list_projects → pick project
mcp__stitch__list_screens(projectId) → pick screen
```

### Step 2: Extract Design DNA

```
mcp__stitch__extract_design_context(screenId)
```

Returns structured design data:
- **Colors**: Primary, secondary, accent, background, surface, text colors
- **Typography**: Font families, sizes, weights, line heights
- **Spacing/Layout**: Padding, margins, gaps, grid patterns
- **Shapes**: Corner radii, border styles

### Step 3: Get Visual Reference (Optional)

```
mcp__stitch__fetch_screen_image(screenId)
```

Use the screenshot for additional visual analysis (see `screenshot-analysis-workflow.md`).

### Step 4: Map Design DNA → Token Architecture

| Stitch Design DNA | Token Layer | Kotlin Pattern |
|-------------------|-------------|----------------|
| Colors (raw hex values) | Primitive | `object {Prefix}PrimitiveColors` |
| Font sizes, weights | Primitive | `object {Prefix}PrimitiveTypography` |
| Spacing values | Primitive | `object {Prefix}PrimitiveSpacing` |
| Corner radii | Primitive | `object {Prefix}PrimitiveShape` |
| Color roles (primary, bg, surface) | Semantic | `data class {Prefix}ColorTokens` |
| Type roles (headline, body, label) | Semantic | `data class {Prefix}TypographyTokens` |
| Layout roles (screenPadding, gap) | Semantic | `data class {Prefix}SpacingTokens` |
| Component-specific styles | Component | `data class {Prefix}{Component}Tokens` |

### Step 5: Build Token Config

From extracted Design DNA, construct JSON config:

```json
{
  "prefix": "Qzds",
  "package": "com.creative.aiquiz.theme",
  "source": "stitch",
  "tokens": [
    {
      "layer": "primitive",
      "name": "Colors",
      "type": "color",
      "values": [
        {"name": "Primary500", "value": "#<extracted-hex>"},
        {"name": "Background", "value": "#<extracted-hex>"}
      ]
    }
  ]
}
```

### Step 6: Generate Kotlin Files

```bash
python3 scripts/generate-kotlin-tokens.py --config stitch-tokens.json --output ./generated/
```

## Advanced: Multi-Screen Consistency

Extract Design DNA from multiple screens, merge common values:

1. `extract_design_context(screen1)` → DNA1
2. `extract_design_context(screen2)` → DNA2
3. Merge: shared colors → primitives, shared typography → type tokens
4. Screen-specific overrides → component tokens

## Advanced: Generate + Extract Loop

1. Describe desired UI: `generate_screen_from_text("dark fintech dashboard with charts")`
2. Extract DNA from generated screen: `extract_design_context(newScreenId)`
3. Map DNA → Kotlin tokens
4. Use tokens in your Compose app

This lets you use Stitch as a **visual design tool** that feeds directly into your token system.

## Combining with Other Modes

- **Stitch + Screenshot**: Extract DNA via MCP, supplement with `extract-colors-from-image.py` for precise hex matching
- **Stitch + Mood**: Use Creative mode to describe mood, generate Stitch screen from it, then extract DNA for refinement
- **Stitch + Figma**: Extract from both sources, merge into unified token set

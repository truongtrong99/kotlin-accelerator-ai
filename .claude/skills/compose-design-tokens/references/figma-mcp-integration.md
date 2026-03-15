# Figma MCP Integration

Connect to Figma via MCP for live token extraction, or fall back to JSON import.

## Detection

Check if Figma MCP is available by looking for tools matching `mcp__figma__*` pattern.

**If available**: Use live mode (Step 1-4 below).
**If not available**: Guide user to either:
- Add Figma MCP server to `.mcp.json` (see Setup below)
- Export tokens as JSON and use `scripts/parse-figma-tokens.py` instead

## Setup (If Not Configured)

User needs to add Figma MCP to project `.mcp.json`:

```json
{
  "mcpServers": {
    "figma": {
      "command": "npx",
      "args": ["-y", "@anthropic-ai/figma-mcp-server"],
      "env": {
        "FIGMA_ACCESS_TOKEN": "<personal-access-token>"
      }
    }
  }
}
```

Or the Cursor/Framelink Figma MCP variant:
```json
{
  "mcpServers": {
    "figma": {
      "command": "npx",
      "args": ["-y", "figma-developer-mcp", "--figma-api-key=<key>"]
    }
  }
}
```

Personal access token: Figma → Settings → Personal access tokens → Generate.

## Live Mode Workflow

### Step 1: Get File Reference

Ask user for Figma file URL. Extract file key from URL:
`https://www.figma.com/design/<FILE_KEY>/...`

### Step 2: Fetch Design Data

Use available Figma MCP tools to:
1. **Get file styles** — colors, text styles, effects
2. **Get local variables** — design tokens if using Figma Variables
3. **Get component details** — for component-level tokens

Common MCP tool patterns:
- `mcp__figma__get_file` — full file data
- `mcp__figma__get_file_styles` — published styles
- `mcp__figma__get_local_variables` — Figma Variables (tokens)
- `mcp__figma__get_file_components` — component list

### Step 3: Map to Token Architecture

| Figma Concept | Token Layer | Kotlin Pattern |
|--------------|-------------|----------------|
| Color variables/styles | Primitive | `object {Prefix}PrimitiveColors` |
| Spacing variables | Primitive | `object {Prefix}PrimitiveSpacing` |
| Border radius variables | Primitive | `object {Prefix}PrimitiveShape` |
| Color aliases (semantic names) | Semantic | `data class {Prefix}ColorTokens` |
| Typography styles | Semantic | `data class {Prefix}TypographyTokens` |
| Component-specific styles | Component | `data class {Prefix}{Component}Tokens` |

### Step 4: Generate Kotlin Files

Build a config JSON from mapped data:
```json
{
  "prefix": "Qzds",
  "package": "com.creative.aiquiz.theme",
  "tokens": [...]
}
```

Feed to: `scripts/generate-kotlin-tokens.py --config <json> --output ./generated/`

## Figma Variable Mapping

### Color Variables
```
Figma: primitives/blue/500 = #3B82F6
  → Kotlin: QzdsPrimitiveColors.Blue500 = Color(0xFF3B82F6)

Figma: semantic/primary = {primitives.blue.500}
  → Kotlin: QzdsColorTokens.primary = QzdsPrimitiveColors.Blue500
```

### Spacing Variables
```
Figma: spacing/sm = 8
  → Kotlin: QzdsPrimitiveSpacing.Sm = 8.dp
```

### Mode Mapping (Light/Dark)
```
Figma mode "Light": semantic/background = {primitives.white}
Figma mode "Dark": semantic/background = {primitives.gray.900}
  → Kotlin: lightQzdsColors.background / darkQzdsColors.background
```

## JSON Fallback

If no MCP, user exports via:
1. **Tokens Studio plugin**: Export → JSON (W3C DTCG format)
2. **Figma Variables**: Dev mode → Copy variables as JSON
3. **Manual**: Copy hex values from Figma inspect panel

Then use:
```bash
python3 scripts/parse-figma-tokens.py --input exported.json \
  --output ./generated/ --prefix Qzds --format dtcg
```

See `references/input-sources.md` for format details.

# Screen Selection Workflow

When Figma/Stitch projects contain multiple screens, guide user through selection before building.

## Step 1: List Available Screens

### From Figma
Use `get_metadata` with the file key to get frame/page tree:
```
mcp__figma__get_metadata(fileKey) → parse top-level frames
```
Each top-level frame = one screen candidate. Extract: frame name, frame ID, dimensions.

### From Stitch
```
mcp__stitch__list_screens(projectId) → screen list with IDs and names
```

### From Screenshot
Single screen — skip selection, proceed directly.

## Step 2: Present Screen List

Format as numbered interactive list:

```
Found {N} screens in "{ProjectName}":

  1. [Login] — 390×844
  2. [Dashboard] — 390×844
  3. [Transaction History] — 390×844
  4. [Profile Settings] — 390×844
  5. [Payment Flow] — 390×844
  6. [Onboarding Step 1] — 390×844
  ...

Which screens to build?
  "all"       → build every screen
  "1,3,5"     → specific screens by number
  "1-5"       → range of screens
  "1-3,7,10"  → mixed range + specific
```

Use `AskUserQuestion` to present this list and collect selection.

## Step 3: Parse Selection

| Input | Interpretation |
|-------|---------------|
| `all` | Every listed screen |
| `1,3,5` | Screens at positions 1, 3, 5 |
| `1-5` | Screens 1 through 5 inclusive |
| `1-3,7,10-12` | Screens 1-3, 7, and 10-12 |
| Single number `3` | Just screen 3 |

Validate: numbers within range, no duplicates. Re-ask if invalid.

## Step 4: Extract Tokens from Selected Screens

### Figma
For each selected screen, call `get_design_context` or `get_variable_defs`:
- Merge common colors across screens → primitive color tokens
- Merge common typography → typography tokens
- Merge spacing patterns → spacing tokens
- Screen-specific overrides → component tokens

### Stitch (extended mode)
```
mcp__stitch__extract_design_context(screenId) per selected screen
```
Merge Design DNA across selections into unified token set.

### Stitch (basic mode — no extract_design_context)
```
mcp__stitch__get_screen_code(screenId) per selected screen
```
Parse HTML/CSS manually to extract colors, fonts, spacing. Load `references/stitch-advanced-css-mapping.md`.

## Step 5: Track Build Status

Maintain status table during build process:

```
| # | Screen | Status |
|---|--------|--------|
| 1 | Login | done |
| 3 | Transaction History | building |
| 5 | Payment Flow | pending |
```

Statuses: `pending` → `building` → `done` | `failed`

Report progress after each screen completes.

## Step 6: Batch Delegation Strategy

Split screens into compose-developer delegations based on count:

| Selected Count | Delegations | Strategy |
|---------------|-------------|----------|
| 1-3 screens | 1 delegation | All screens in single prompt |
| 4-7 screens | 2 delegations | Split evenly (~3-4 each) |
| 8+ screens | 3 delegations max | Split by ~3-4 per batch |

Each delegation includes: token files, component list, screen names + descriptions, source references.

## Step 7: Incremental Addition

When user already has generated tokens and wants to add more screens:

1. Detect existing token files via `scripts/detect-project-config.py`
2. List all screens from source, mark already-built ones:
   ```
   1. [Login] — BUILT
   2. [Dashboard] — BUILT  
   3. [Transaction History] — available
   4. [Profile Settings] — available
   ```
3. User picks from available-only screens
4. Reuse existing tokens + components — only generate new screen files
5. Update showcase screen to include new screens

## Multi-Source Merge

When combining screens from multiple sources (Figma + Stitch):
- Extract tokens from each source separately
- Merge primitives: deduplicate colors within ΔE < 5
- Merge semantics: unify role names (primary, background, surface)
- Flag conflicts for user resolution

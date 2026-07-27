# Hardcoded-Value Migration

Replace hardcoded design values in consuming modules with token references. Runs only when the user opted in (interview question 3 or explicit request).

## Scope

- **Full scan**: all modules with Compose UI code (feature modules, app, ui-components).
- **Limited**: theme + design-system/components module only.
- Never touch generated code, test sources, or build files.

## Detection patterns (Grep)

| Pattern | Target |
|---------|--------|
| `Color(0x` | Hardcoded ARGB colors |
| `Color\.(Red\|Blue\|Green\|Black\|White\|Gray\|...)` outside primitives | Named Compose colors |
| `\b\d+\.dp\b` in padding/size/spacing/corner params | Raw dimensions |
| `\b\d+\.sp\b` | Raw font sizes / line heights |
| `TextStyle(` outside the typography token file | Inline text styles |
| `RoundedCornerShape(\d` | Raw shape radii |
| `tween(\d` / `spring(` with literal params outside motion tokens | Raw animation specs |

## Replacement rules

1. **Exact match** to an existing token value → replace with the token reference (via the theme accessor, e.g. `AppTheme.colors.primary`, `AppTheme.spacing.md`).
2. **Near match** (color ΔE small, dp within ±2 of a scale step) → replace with nearest token; list these in the report as "snapped".
3. **No match** — decide by frequency:
   - Value appears ≥2 times → create a primitive + semantic token for it, then replace.
   - One-off decorative value → leave in place, list in report as "kept (one-off)".
4. Never replace values that are intentionally layout-local (e.g. weights, aspect ratios, offsets tied to a specific animation frame). When in doubt, keep and report.
5. Imports: add the theme accessor import; remove now-unused `Color`/`TextStyle` imports.

## Ordering and safety

- Migrate one module at a time; compile that module before moving to the next.
- Do not change visual output except for "snapped" values — those are the only sanctioned pixel differences.
- Report table: `file : line — old value → token (exact | snapped | new-token | kept)`.

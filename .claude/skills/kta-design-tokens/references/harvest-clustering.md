# Harvest Mode — Synthesize Tokens from Messy Code

For projects whose design values live scattered in call sites (no token system, or a fragmentary one). Derives the token scale FROM the codebase instead of from an interview, then migrates call sites onto it. Runs as: Inventory → Cluster → Canonicalize → Generate → Migrate (tracked) → Verify.

## 1. Inventory sweep

Grep all Compose UI modules (main sources only) and collect every raw value with count + locations:

| Category | Patterns |
|----------|----------|
| Color | `Color(0x[0-9a-fA-F]+)`, `Color\.(Red\|Blue\|Green\|Black\|White\|Gray\|LightGray\|DarkGray\|Yellow\|Cyan\|Magenta)` |
| Dimension | `([0-9]+(\.[0-9]+)?)\.dp` |
| Font size / line height | `([0-9]+(\.[0-9]+)?)\.sp` |
| Text style | `TextStyle(` blocks — capture fontFamily/weight/size/lineHeight |
| Radius | `RoundedCornerShape\(` args |
| Duration | `tween\(`, `keyframes.*durationMillis`, `delayMillis` literals |
| Elevation/alpha | `elevation = [0-9]`, `\.copy\(alpha = 0?\.[0-9]+\)`, `alpha = 0?\.[0-9]+` |

Write the raw inventory to the tracking dir (see §5) as `harvest-inventory.md`: one table per category, columns `value | count | files (top 3)`. This file is the audit trail — never skip it.

## 2. Cluster

Per category, merge near-duplicates:

- **Colors**: group by perceptual proximity (ΔE ≈ <5, or: same hue ±8°, lightness within ±4%). Each group becomes one canonical color. Then bucket canonical colors into families (brand hues, neutrals, semantic red/green/amber/blue) and assign ramp steps by relative luminance (lightest → 50, darkest → 900; interpolate steps only where a real value exists — do NOT invent unused ramp steps in Harvest mode).
- **Dp**: snap to the project's dominant grid (detect: if >60% of values are multiples of 4 → 4dp grid; else 2dp). Values within ±2dp of a grid step merge into it. Values used ≥3 times that sit off-grid are kept as intentional (e.g. 10dp) — the scale serves the code, not the other way around.
- **Sp / TextStyle**: dedupe by (fontFamily, weight, fontSize, lineHeight). Styles differing only in color/textAlign are ONE token (color/align stay at call site). Rank by count; top styles become the type scale (h1…caption), long-tail one-offs stay call-site `copy(...)` overrides.
- **Radii**: cluster like dp. `CircleShape` and `RoundedCornerShape(percent)` are excluded — they're semantic already.
- **Durations**: cluster to nearest 50ms. `tween(0)` and infinite-loop ambient durations (>2000ms) are excluded as intentional.

## 3. Canonicalize

- Canonical value per cluster = the most frequent member (ties → the grid-aligned one).
- Name by scale position using the project's discovered naming (or `Xs/Sm/Md/Lg/Xl` + numeric color steps when starting fresh).
- Record every merge in `harvest-inventory.md`: `cluster → canonical (members merged, total call sites)`. Merged-away values are pixel changes — this list IS the visual-risk register.
- Present the derived scale (color families + ramps, spacing scale, type scale, radii, durations) to the user in ONE compact summary before generating. This is the only checkpoint in Harvest mode; proceed after showing it unless the user objects — do not block on confirmation when running autonomously.

## 4. Generate

Standard generation per `generation-rules.md`: primitives carry the canonical values, semantic tokens map roles onto them (infer roles from usage context: value used on `background` params → surface/background roles; on `Text` color → content roles; most-frequent brand hue → primary). Wire provider + accessor.

## 5. Tracked migration (resume-safe)

Messy projects have hundreds of call sites; migration MUST survive interruption.

1. Create `plans/{date}-token-harvest/` containing `harvest-inventory.md` and `migration-todo.md`.
2. `migration-todo.md`: one row per module — `module | call sites | status (pending/in_progress/done/failed)`, ordered: design-system module first, then leaf feature modules, app last.
3. Loop: pick lowest `pending` → mark `in_progress` → migrate that module per `hardcoded-migration.md` (replace with tokens; cluster-merged values are `snapped`) → compile the module → mark `done` and record replacement count → next.
4. On failure: mark `failed` with the error, stop, report. On re-invocation: read `migration-todo.md`, resume from lowest `pending` — never redo `done` modules, never re-run inventory if `harvest-inventory.md` exists (delete the dir to force a fresh harvest).

## 6. Verify (extends Phase 4)

- Compile every migrated module (already done incrementally in §5); finish with the full `assembleDebug` if the project builds without private config, else the widest compile target available.
- Visual safety: every `snapped` replacement changes pixels. If the project has screenshot tests or previews with a render pipeline, run them; otherwise emit the snap register (from §3) in the final report and state plainly that snapped values need a manual visual pass.

# Generation Rules

## Shared rules (Init and Update)

- Match discovered conventions exactly: prefix, package, file naming, `@Immutable`, `staticCompositionLocalOf`, light/dark val pairs, M3 bridge style.
- Token data classes are `@Immutable data class`; primitive value holders are `object` with `val` constants.
- Every semantic token must resolve to a primitive (3-layer projects). No raw hex/dp literals inside semantic or component files.
- Public API stability: adding fields to a token data class is allowed; removing/renaming existing fields is NOT unless the user's request explicitly covers it (call-site breakage → widened compile scope in Verify).
- Wire new token classes into the theme provider: add the `staticCompositionLocalOf`, provide it in the theme composable's `CompositionLocalProvider`, and expose the accessor property alongside existing ones.
- KDoc only where existing files have it; match comment density.

## Init mode

Scaffold in dependency order:

1. **Primitives** — one file per category. Color: full ramps (50–900) for each palette family chosen in the interview + neutrals + semantic families (green/red/amber/blue). Spacing: 4dp-based scale. Shape: radius scale. Typography: type scale with font families. Elevation, opacity, border, icon-size, motion (durations + easings) as needed.
2. **Semantic tokens** — role-named classes (primary/onPrimary/surface/… , spacing roles, text styles) referencing primitives only. Light + dark instances for color.
3. **Theme provider** — composable wiring `CompositionLocalProvider` + `MaterialTheme` bridge (map semantic colors → `ColorScheme`, text tokens → `Typography`).
4. **Accessor object** — single entry point (e.g. `AppTheme.colors`, `.spacing`, `.typography`) reading the CompositionLocals.

Style direction from interview maps to primitive values: palette family → color ramps; mood: playful → larger radii + springy motion durations, premium → muted palette + tighter type scale + subtle elevation, neutral → M3 defaults.

## Update mode

1. Diff the coverage map against a complete category set; queue `absent` and `partial` items.
2. For each gap: extend the existing file for that category; create a new file only when the category has no file at all.
3. Inconsistency fixes (same value duplicated across primitives, semantic token bypassing primitives, missing dark variant) — fix silently when unambiguous, report in the final summary.
4. Restyle requests (user asked to change look): change primitive VALUES, keep names and structure; semantic mappings change only if the request demands it.

## Component tokens

Create per-component token files (`{Prefix}{Component}Tokens.kt`) only when (a) the project already has that pattern, or (b) the user's request names a component. Component tokens reference semantic tokens only.

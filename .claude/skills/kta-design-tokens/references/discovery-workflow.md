# Discovery Workflow

Goal: build a complete picture of the project's theming setup with zero hardcoded assumptions. Every downstream decision (file placement, naming, layer structure, compile command) derives from this phase.

## 1. Locate the theme module

Search order (stop at first hit):

1. `Glob` for `**/*Theme.kt`, `**/*Tokens.kt`, `**/*ColorScheme*.kt` in `src/main`.
2. `Grep` for `MaterialTheme(` and `staticCompositionLocalOf` — the module owning the theme provider wins.
3. `settings.gradle(.kts)` module list — candidates named `theme`, `design`, `designsystem`, `ui-theme`, `core-ui`.

Record:
- Gradle path (e.g. `:theme`, `:core:designsystem`)
- Root package (from any token file's `package` line)
- Whether a separate components module consumes the tokens (e.g. `:ui-components`)

If NO theme module exists → Mode is forced to **Init**; propose creating token files in the most UI-central existing module, or a new module via `kta-module` if the user's request implies one.

## 2. Extract conventions

From existing token files, record:

| Convention | How to detect |
|------------|---------------|
| Class prefix | Common prefix of token classes (`QzdsColorTokens` → `Qzds`) |
| File naming | One file per category? Prefix + category + `Tokens.kt`? |
| Stability annotations | `@Immutable` on token data classes, `@Stable` elsewhere |
| CompositionLocal pattern | `staticCompositionLocalOf` vs `compositionLocalOf`; accessor object/property names |
| Variant strategy | `light*`/`dark*` val pairs, `isSystemInDarkTheme()` switch |
| M3 bridge | Extension mapping tokens → `ColorScheme`/`Typography` |
| Primitive naming | e.g. `Purple500`, `SpaceMd` — scale steps and casing |

Generated code MUST be indistinguishable in style from existing files.

## 3. Detect layer architecture

- **3-layer**: separate `*Primitive*` files (raw values) + semantic token classes referencing primitives + optional per-component token files → follow strictly: new raw values go into primitives, semantic tokens only reference primitives, component tokens only reference semantic.
- **Flat**: single file(s) with direct values → follow flat; do NOT impose 3-layer during Update unless the request asks for restructuring.
- **None** (Init): default to 3-layer (Primitive → Semantic → Component), state this in the discovery summary.

## 4. Versions and toolchain

Read `gradle/libs.versions.toml` (or module build files):
- Kotlin version, Compose BOM, compileSdk/minSdk, JVM target.
- Note APIs gated by these (e.g. newer Material3 token APIs) — generate only code that compiles against the discovered versions.

## 5. Coverage map

Table of categories × status:

`color | typography | spacing | shape | elevation | opacity | border | icon-size | motion | component tokens (list which components)`

Status: `present` / `partial (missing X)` / `absent`. This map drives which categories Init scaffolds and Update fills — the user is never asked to pick categories.

## 6. Discovery summary (emit to user)

3–6 lines: module + package, prefix, architecture, categories present/missing, compile command to be used in Verify.

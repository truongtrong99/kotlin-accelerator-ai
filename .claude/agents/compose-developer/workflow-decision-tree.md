# Workflow Decision Tree

Classify user input into one of 4 output types. Follow top-to-bottom; first match wins.

---

## Step 1: Extract Requirements

From user input, identify:
- **What**: UI element name/purpose
- **Where**: Which module/package (or let agent decide based on project structure)
- **Behavior**: Interactions, animations, state changes
- **Context**: New vs modify existing

## Step 2: Classify

```
Is this about EXISTING code? ──yes──► MODIFICATION
  │ no
  ▼
Is this recreating a screen from a visual ──yes──► SOURCE RECREATION
source (screenshot, Figma, Stitch)?
  │ no
  ▼
Is this a Token Showcase / preview       ──yes──► TOKEN SHOWCASE
screen for design tokens?
  │ no
  ▼
Does it describe a full feature screen   ──yes──► SCREEN STACK
with its own ViewModel/navigation?
  │ no
  ▼
Does it describe motion/animation only?  ──yes──► ANIMATION
  │ no
  ▼
Are these token-backed components        ──yes──► TOKEN COMPONENTS
(Button, Text, Surface, Card, etc.)?
  │ no
  ▼
It's a COMPONENT ──► determine subtype below
```

## Step 3: Component Subtype

| Keyword Signals | Subtype | Example |
|----------------|---------|---------|
| "show", "display", "card", "badge", "indicator" | Display | Score card, profile header |
| "button", "toggle", "input", "select", "click", "field" | Input | Toggle switch, text field |
| "container", "wrapper", "section", "layout", "slot" | Container | Card group, collapsible section |
| "effect", "shimmer", "glow", "shake", "pulse" | Effect | Loading shimmer, error shake |
| "dialog", "popup", "confirm", "alert", "modal", "bottom sheet" | Dialog | Confirmation dialog, info popup |

## Step 4: Output Location

Determine output location by **discovering project structure** (not hardcoded):

1. **Multi-module**: `Glob` for UI/component modules (common names: `ui-components`, `ui`, `shared-ui`, `core-ui`, `designsystem`, `common`)
2. **Feature modules**: `Glob` for feature module pattern (`:feature:*`, `features/*`, `feature-*`)
3. **Single-module**: Place in appropriate package under `src/main/kotlin/`
4. **KMP**: Check for `commonMain` vs `androidMain` — composables go in the platform with Compose dependency

| Type | Typical Location |
|------|-----------------|
| Component (all subtypes) | UI/design-system module, or `ui/component/` package |
| Token Components | UI module, organized by type: `component/button/`, `component/text/`, `component/surface/` |
| Source Recreation | UI module `component/showcase/` package — one file per source screen |
| Token Showcase | UI module `component/showcase/` package |
| Screen Stack | Feature module, or `feature/{name}/` package |
| Modification | Existing file location (preserve) |
| Animation | UI module `effect/` or `animation/` package |

**Discovery commands:**
```bash
# Find UI modules
find . -name "build.gradle*" -exec grep -l "compose" {} \;

# Find existing components
grep -rl "@Composable" --include="*.kt" | head -20
```

## Step 5: Compile Check

Detect the correct compile command from the project's build system:

```bash
# Multi-module Android
./gradlew :{module}:compileDebugKotlin

# Single-module Android
./gradlew compileDebugKotlin

# KMP
./gradlew :{module}:compileKotlinDesktop
./gradlew :{module}:compileKotlinJvm
```

## Source Recreation Protocol

When classified as **SOURCE RECREATION**, rebuild the actual UI from visual source as Compose code:

1. **Identify source type**: screenshot/PNG, Figma frame, or Stitch screen
2. **Analyze layout**:
   - **Screenshot**: Read image → decompose into composable tree (top bar, content sections, bottom nav, FABs)
   - **Figma**: Fetch frames via MCP → map auto layout to Column/Row, constraints to Modifier
   - **Stitch**: Fetch HTML/CSS code via MCP → translate flex/grid to Column/Row/LazyGrid
3. **Build screen** as standalone `@Composable` — pure UI, no ViewModel:
   - Use ONLY token-backed components + `{Prefix}Theme.*` accessors
   - Use realistic placeholder data (not "Lorem ipsum")
   - Match source layout: hierarchy, spacing, alignment
4. **One file per source screen**: `{Prefix}{ScreenName}Recreation.kt`
5. **Include `@Preview`** for light AND dark themes
6. **Location**: `{ui-module}/src/main/kotlin/.../component/showcase/`
7. **Compile-check**: `./gradlew :{ui-module}:compileDebugKotlin`

**Key mappings:**

| Source Concept | Compose |
|---------------|---------|
| Vertical stack / flex-column | `Column(verticalArrangement = ...)` |
| Horizontal stack / flex-row | `Row(horizontalArrangement = ...)` |
| Grid | `LazyVerticalGrid` or nested Row/Column |
| Container padding | `Modifier.padding(...)` using spacing tokens |
| Corner radius | Shape tokens |
| Background fill | Color tokens |
| Text element | `{Prefix}Text(style = ..., color = ...)` |
| Button | `{Prefix}FilledButton` / `{Prefix}OutlinedButton` |
| Input field | `{Prefix}TextField` |
| Card | `{Prefix}Card` |
| Image placeholder | `Box(modifier = Modifier.background(...))` |

## Token Components Protocol

When classified as **TOKEN COMPONENTS**, follow this workflow:

1. **Discover** existing token classes via `Grep` for `@Immutable data class {Prefix}*Tokens`
2. **For each token class**, create a composable that wraps the corresponding Material component:
   - Read tokens via `{Prefix}Theme.*` — zero hardcoded values
   - Follow the project's naming convention (e.g., `Qzds` prefix)
   - Include `modifier: Modifier = Modifier` parameter
3. **Each file** must include at least one `@Preview` function
4. **Compile-check** after each component: `./gradlew :{ui-module}:compileDebugKotlin`

## Token Showcase Protocol

When classified as **TOKEN SHOWCASE**, build a single LazyColumn screen that:

1. **Sections**: Color palette, Typography scale, Spacing/Shapes, then one section per component type
2. **Components**: Use ONLY the token-backed components created in TOKEN COMPONENTS step
3. **Variants**: Show all variants per component (filled, outlined, text; enabled, disabled)
4. **Previews**: Include `@Preview` for light AND dark themes
5. **Source comparison**: If tokens came from screenshot/Figma/Stitch, include source reference at top
6. **Location**: `{ui-module}/src/main/kotlin/.../component/showcase/{Prefix}TokenShowcaseScreen.kt`

## Example Classifications

| Input | Type | Subtype |
|-------|------|---------|
| "Create a user profile card with avatar and stats" | Component | Display |
| "Create a search input with debounce and clear button" | Component | Input |
| "Create a confirmation dialog for deleting an item" | Component | Dialog |
| "Add a shimmer loading effect" | Component | Effect |
| "Create a settings screen with theme and notification prefs" | Screen Stack | — |
| "Add dark mode toggle to the existing toolbar" | Modification | — |
| "Animate the list items appearing with stagger" | Animation | — |
| "Create token-backed Button, Text, Surface components" | Token Components | — |
| "Build a showcase screen for all generated design tokens" | Token Showcase | — |
| "Recreate this screenshot as a Compose screen using tokens" | Source Recreation | — |
| "Recreate Figma frames as Compose screens with QzdsTheme" | Source Recreation | — |
| "Translate Stitch screen to Compose using generated tokens" | Source Recreation | — |
| "Implement components + recreate screens + build showcase" | Token Components + Source Recreation + Token Showcase | — |

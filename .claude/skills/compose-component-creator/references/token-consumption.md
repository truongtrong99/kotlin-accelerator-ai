# Token Consumption Patterns

How to access design tokens inside composable components.

## Token Discovery (Step 2 prerequisite)

Before using tokens, scan the theme module to discover actual token object names:
```
Grep: "^object {P}Primitive" in **/theme/**/*.kt   → finds primitive token objects
Grep: "^object {P}Theme" in **/theme/**/*.kt        → finds theme accessor
Grep: "val {p}.*: .*Tokens" in **/theme/**/*.kt      → finds semantic token accessors
```
Where `{P}` is the prefix detected in Step 2. Store discovered names for use below.

---

## Two Token Layers

| Layer | Access Pattern | When to Use |
|-------|---------------|-------------|
| **Primitive** | `{P}PrimitiveColors.Blue500` (static object) | Direct, brand-specific values; gradients; exact palette references |
| **Semantic** | `{P}Theme.colors.primary` (`@Composable` getter) | Theme-switchable values (light/dark); surface/background/outline |

Both layers are used in production code — choose based on whether the value needs to react to dark/light theme switching.

---

## Color Tokens

### Primitive Colors — `{P}PrimitiveColors`
```kotlin
// Usage (no @Composable needed — static object)
color = {P}PrimitiveColors.White
color = {P}PrimitiveColors.Black600
color = {P}PrimitiveColors.Purple600

// Alpha variants
color = {P}PrimitiveColors.White.copy(alpha = 0.3f)

// Gradients
Brush.verticalGradient(listOf({P}PrimitiveColors.Blue900, {P}PrimitiveColors.Purple900))
```

### Semantic Colors — `{P}Theme.colors`
```kotlin
// Usage (inside @Composable only)
color = {P}Theme.colors.primary
color = {P}Theme.colors.onPrimary
color = {P}Theme.colors.secondary
color = {P}Theme.colors.background
color = {P}Theme.colors.surface
color = {P}Theme.colors.onSurface
color = {P}Theme.colors.error
// Discover full list: Grep "val .*: Color" in {P}ColorTokens.kt
```

### Domain-Specific Colors — `{P}Theme.gameColors` (if exists)
```kotlin
// Discover: Grep "val .*Colors" in {P}Theme accessor object
color = {P}Theme.gameColors.correctAnswer
```

---

## Spacing Tokens

### Primitive Spacing — `{P}PrimitiveSpacing`
```kotlin
{P}PrimitiveSpacing.Xxxs      // 1.dp  — border width
{P}PrimitiveSpacing.Xxs       // 2.dp  — tight border
{P}PrimitiveSpacing.Xs        // 4.dp  — inline gap, badge padding
{P}PrimitiveSpacing.Xs2       // 6.dp  — small-medium gap
{P}PrimitiveSpacing.Sm2       // 8.dp  — tight padding
{P}PrimitiveSpacing.Sm        // 10.dp — component padding
{P}PrimitiveSpacing.Md2       // 12.dp — medium-small padding
{P}PrimitiveSpacing.Md        // 16.dp — standard padding, screen margin
{P}PrimitiveSpacing.Lg        // 24.dp — section padding
{P}PrimitiveSpacing.Xl        // 32.dp — large gap
{P}PrimitiveSpacing.Xxl       // 40.dp — header height, tall rows
{P}PrimitiveSpacing.Xxxl      // 48.dp — MINIMUM touch target
{P}PrimitiveSpacing.Huge      // 64.dp
{P}PrimitiveSpacing.HugePlus  // 72.dp
{P}PrimitiveSpacing.Giant     // 80.dp
{P}PrimitiveSpacing.Enormous  // 100.dp
{P}PrimitiveSpacing.Massive   // 120.dp
{P}PrimitiveSpacing.MassivePlus // 140.dp
// Discover full list: read {P}PrimitiveSpacing.kt
```

### Semantic Spacing — `{P}Theme.spacing`
```kotlin
{P}Theme.spacing.componentPadding
{P}Theme.spacing.componentGap
{P}Theme.spacing.sectionPadding
{P}Theme.spacing.screenPadding
{P}Theme.spacing.touchTargetMin    // enforce on all interactive elements
// Discover full list: read {P}SpacingTokens.kt
```

---

## Typography Tokens — `{P}Theme.typography`

```kotlin
style = {P}Theme.typography.h1
style = {P}Theme.typography.subtitle1
style = {P}Theme.typography.body1
style = {P}Theme.typography.caption1
style = {P}Theme.typography.buttonLarge
// Discover full list: read {P}TypographyTokens.kt
```

---

## Motion Tokens

### Primitive Motion — `{P}PrimitiveMotion`
```kotlin
{P}PrimitiveMotion.SHORT      // 100ms
{P}PrimitiveMotion.MEDIUM     // 200ms
{P}PrimitiveMotion.LONG       // 300ms
{P}PrimitiveMotion.EMPHASIS   // 400ms
{P}PrimitiveMotion.SLOW       // 500ms
{P}PrimitiveMotion.VERY_SLOW  // 1200ms

{P}PrimitiveMotion.EaseStandard   // LinearEasing
{P}PrimitiveMotion.EaseDecelerate // LinearOutSlowIn
{P}PrimitiveMotion.EaseAccelerate // FastOutLinearIn
```

### Semantic Motion — `{P}Theme.motion`
```kotlin
{P}Theme.motion.durationShort
{P}Theme.motion.durationMedium
{P}Theme.motion.easeStandard
// Discover full list: read {P}MotionTokens.kt
```

### Semantic Opacity — `{P}Theme.opacity`
```kotlin
{P}Theme.opacity.disabled
{P}Theme.opacity.scrim
{P}Theme.opacity.hover
{P}Theme.opacity.pressed
```

### Semantic Border — `{P}Theme.border`
```kotlin
{P}Theme.border.none
{P}Theme.border.hairline
{P}Theme.border.thin
{P}Theme.border.medium
{P}Theme.border.thick
```

### Semantic Elevation — `{P}Theme.elevation`
```kotlin
{P}Theme.elevation.none
{P}Theme.elevation.low
{P}Theme.elevation.medium
{P}Theme.elevation.high
{P}Theme.elevation.highest
```

---

## Shape + Icon Size Tokens

```kotlin
// Shapes
{P}PrimitiveShape.Full  // RoundedCornerShape(50%) — pills, circles
{P}PrimitiveShape.Xl    // large rounded rect
{P}PrimitiveShape.Lg    // standard card corner
{P}PrimitiveShape.Md    // medium corner
{P}PrimitiveShape.Sm    // small corner

// Icon sizes
{P}PrimitiveIconSize.Sm
{P}PrimitiveIconSize.Md      // standard icon inside button
{P}PrimitiveIconSize.Lg
{P}PrimitiveIconSize.Xl      // action button size
{P}PrimitiveIconSize.Xxl     // button height
```

---

## Component-Level Tokens — `{P}Theme.*`

Use for component-specific styling. Discover available component tokens:
```
Grep: "val .*: .*Tokens" in {P}Theme accessor object
```

Common component tokens (if project defines them):
```kotlin
{P}Theme.dialog.*        // containerShape, headerShape, containerColor, contentPadding
{P}Theme.card.*          // containerShape, containerColor, borderWidth, borderColor
{P}Theme.bottomSheet.*   // containerShape, containerColor, contentPadding
{P}Theme.snackbar.*
{P}Theme.tooltip.*       // containerShape, containerColor, contentColor
{P}Theme.iconSize.*
```

---

## Absolute Rules

- **Never** hardcode `Color(0xFF...)` — use `{P}PrimitiveColors.*` or `{P}Theme.colors.*`
- **Never** hardcode `.dp` literals — use `{P}PrimitiveSpacing.*` or `{P}Theme.spacing.*`
- **Never** hardcode duration `Int` in animations — use `{P}PrimitiveMotion.*` or `{P}Theme.motion.*`
- **Never** hardcode `TextStyle(fontSize = X.sp)` — use `{P}Theme.typography.*`
- Collection parameters: use `ImmutableList<T>` not `List<T>` for Compose stability
  ```kotlin
  import kotlinx.collections.immutable.ImmutableList
  import kotlinx.collections.immutable.persistentListOf
  ```

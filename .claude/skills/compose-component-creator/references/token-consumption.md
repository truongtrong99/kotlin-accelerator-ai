# Token Consumption Patterns

How to access design tokens inside `ui-components` composables.
All token objects live in `:theme` module (`com.creative.aiquiz.theme`).

---

## Two Token Layers

| Layer | Access Pattern | When to Use |
|-------|---------------|-------------|
| **Primitive** | `QzdsPrimitiveColors.Blue500` (static object) | Direct, brand-specific values; gradients; exact palette references |
| **Semantic** | `QzdsTheme.colors.primary` (`@Composable` getter) | Theme-switchable values (light/dark); surface/background/outline |

Both layers are used in production code — choose based on whether the value needs to react to dark/light theme switching.

---

## Color Tokens

### Primitive Colors — `QzdsPrimitiveColors`
```kotlin
import com.creative.aiquiz.theme.QzdsPrimitiveColors

// Usage (no @Composable needed — static object)
color = QzdsPrimitiveColors.White
color = QzdsPrimitiveColors.Black600
color = QzdsPrimitiveColors.Purple600
color = QzdsPrimitiveColors.Blue500
color = QzdsPrimitiveColors.Mint500
color = QzdsPrimitiveColors.Yellow500
color = QzdsPrimitiveColors.Green500
color = QzdsPrimitiveColors.Red500
color = QzdsPrimitiveColors.Transparent

// Alpha variants
color = QzdsPrimitiveColors.White.copy(alpha = 0.3f)
color = QzdsPrimitiveColors.Black.copy(alpha = 0.5f)

// Gradients
Brush.verticalGradient(listOf(QzdsPrimitiveColors.Blue900, QzdsPrimitiveColors.Purple900))
Brush.linearGradient(listOf(QzdsPrimitiveColors.White.copy(0.6f), QzdsPrimitiveColors.White.copy(0.1f)))
Brush.horizontalGradient(listOf(QzdsPrimitiveColors.Blue500, QzdsPrimitiveColors.Mint500))
```

### Semantic Colors — `QzdsTheme.colors`
```kotlin
import com.creative.aiquiz.theme.QzdsTheme

// Usage (inside @Composable only)
color = QzdsTheme.colors.primary          // Purple500 dark / Purple600 light
color = QzdsTheme.colors.onPrimary        // White
color = QzdsTheme.colors.secondary        // Blue500 dark / Blue600 light
color = QzdsTheme.colors.tertiary         // Mint500 dark / Mint700 light
color = QzdsTheme.colors.success          // Green500 / Green600
color = QzdsTheme.colors.error            // Red500 / Red600
color = QzdsTheme.colors.warning          // Yellow500 / Yellow600
color = QzdsTheme.colors.background       // Black / Grey50
color = QzdsTheme.colors.surface          // Black900 / White
color = QzdsTheme.colors.onSurface        // White / Grey900
color = QzdsTheme.colors.surfaceVariant   // Black800 / Grey100
color = QzdsTheme.colors.outline          // Grey600 / Grey500
color = QzdsTheme.colors.disabled         // Grey800 / Grey200
color = QzdsTheme.colors.onDisabled       // Grey600 / Grey500
```

### Game Colors — `QzdsTheme.gameColors`
```kotlin
// Use only for game-specific semantic meaning (correct/incorrect/milestone)
color = QzdsTheme.gameColors.correctAnswer
color = QzdsTheme.gameColors.wrongAnswer
color = QzdsTheme.gameColors.milestone
```

---

## Spacing Tokens

### Primitive Spacing — `QzdsPrimitiveSpacing` (preferred in components)
```kotlin
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing

QzdsPrimitiveSpacing.Xxxs  // 1.dp  — border width
QzdsPrimitiveSpacing.Xxs   // 2.dp  — tight border
QzdsPrimitiveSpacing.Xs    // 4.dp  — inline gap, badge padding
QzdsPrimitiveSpacing.Sm    // 10.dp — component padding (project convention: NOT 8.dp)
QzdsPrimitiveSpacing.Md    // 16.dp — standard padding, screen margin
QzdsPrimitiveSpacing.Lg    // 24.dp — section padding
QzdsPrimitiveSpacing.Xl    // 32.dp — large gap
QzdsPrimitiveSpacing.Xxl   // 40.dp — header height, tall rows
QzdsPrimitiveSpacing.Xxxl  // 48.dp — MINIMUM touch target
QzdsPrimitiveSpacing.Huge  // 64.dp
QzdsPrimitiveSpacing.Giant // 80.dp
```

### Semantic Spacing — `QzdsTheme.spacing`
```kotlin
import com.creative.aiquiz.theme.QzdsTheme

QzdsTheme.spacing.componentPadding  // = Sm (10.dp)
QzdsTheme.spacing.componentGap      // = Xs (4.dp)
QzdsTheme.spacing.sectionPadding    // = Md (16.dp)
QzdsTheme.spacing.sectionGap        // = Sm (10.dp)
QzdsTheme.spacing.screenPadding     // = Md (16.dp)
QzdsTheme.spacing.inlineGap         // = Xs (4.dp)
QzdsTheme.spacing.stackGap          // = Sm (10.dp)
QzdsTheme.spacing.touchTargetMin    // = Xxxl (48.dp) — enforce on all interactive elements
```

---

## Typography Tokens — `QzdsTheme.typography`

```kotlin
import com.creative.aiquiz.theme.QzdsTheme

style = QzdsTheme.typography.h1          // 48sp Bold
style = QzdsTheme.typography.h2          // 40sp Bold
style = QzdsTheme.typography.h3          // 32sp Bold
style = QzdsTheme.typography.h4          // 28sp SemiBold
style = QzdsTheme.typography.h5          // 24sp SemiBold
style = QzdsTheme.typography.subtitle1   // 18sp Bold  — primary labels
style = QzdsTheme.typography.subtitle2   // 16sp Bold  — secondary labels
style = QzdsTheme.typography.body1       // 16sp Normal
style = QzdsTheme.typography.body1Bold   // 16sp SemiBold
style = QzdsTheme.typography.body2       // 14sp Normal
style = QzdsTheme.typography.body2Bold   // 14sp SemiBold
style = QzdsTheme.typography.caption1    // 12sp Medium
style = QzdsTheme.typography.label       // 12sp SemiBold
style = QzdsTheme.typography.buttonLarge // 16sp SemiBold
style = QzdsTheme.typography.buttonMedium // 14sp SemiBold
```

---

## Motion Tokens

### Primitive Motion — `QzdsPrimitiveMotion` (use in effect configs)
```kotlin
import com.creative.aiquiz.theme.QzdsPrimitiveMotion

QzdsPrimitiveMotion.Short     // 100ms
QzdsPrimitiveMotion.Medium    // 200ms
QzdsPrimitiveMotion.Long      // 300ms
QzdsPrimitiveMotion.Emphasis  // 400ms
QzdsPrimitiveMotion.Slow      // 500ms

QzdsPrimitiveMotion.EaseStandard   // FastOutSlowIn
QzdsPrimitiveMotion.EaseDecelerate // LinearOutSlowIn
QzdsPrimitiveMotion.EaseAccelerate // FastOutLinearIn
QzdsPrimitiveMotion.EaseLinear     // LinearEasing
```

### Semantic Motion — `QzdsTheme.motion` (use in composable body)
```kotlin
import com.creative.aiquiz.theme.QzdsTheme

QzdsTheme.motion.durationShort    // 100
QzdsTheme.motion.durationMedium   // 200
QzdsTheme.motion.durationLong     // 300
QzdsTheme.motion.durationEmphasis // 400
QzdsTheme.motion.easeStandard
QzdsTheme.motion.easeDecelerate
QzdsTheme.motion.easeAccelerate
```

---

## Shape + Icon Size Tokens

```kotlin
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize

// Shapes
QzdsPrimitiveShape.Full  // RoundedCornerShape(50%) — pills, circles
QzdsPrimitiveShape.Xl    // large rounded rect
QzdsPrimitiveShape.Lg    // standard card corner
QzdsPrimitiveShape.Md    // medium corner
QzdsPrimitiveShape.Sm    // small corner

// Icon sizes
QzdsPrimitiveIconSize.Sm      // small icon
QzdsPrimitiveIconSize.SmPlus  // medium-small
QzdsPrimitiveIconSize.Md      // standard icon inside button
QzdsPrimitiveIconSize.Lg      // large icon
QzdsPrimitiveIconSize.Xl      // action button size
QzdsPrimitiveIconSize.Xxl     // button height
```

---

## Absolute Rules

- **Never** hardcode `Color(0xFF...)` — use `QzdsPrimitiveColors.*` or `QzdsTheme.colors.*`
- **Never** hardcode `.dp` literals — use `QzdsPrimitiveSpacing.*` or `QzdsTheme.spacing.*`
- **Never** hardcode duration `Int` in animations — use `QzdsPrimitiveMotion.*` or `QzdsTheme.motion.*`
- **Never** hardcode `TextStyle(fontSize = X.sp)` — use `QzdsTheme.typography.*`
- Collection parameters: use `ImmutableList<T>` not `List<T>` for Compose stability
  ```kotlin
  import kotlinx.collections.immutable.ImmutableList
  import kotlinx.collections.immutable.persistentListOf
  ```

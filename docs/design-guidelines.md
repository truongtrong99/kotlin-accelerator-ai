# Design Guidelines & Component Library

## Design System Foundation

**Kotlin Accelerator** uses Material 3 design system with custom **Qzds (Quiz Design System)** tokens and 69 reusable Compose components. All UI is 100% Jetpack Compose with smooth animations.

### Design Principles

1. **Clarity** — Quiz questions and answers must be instantly scannable
2. **Hierarchy** — Money ladder, difficulty, and progress always visible
3. **Delight** — Animations on every interaction (button press, state change, overlay)
4. **Accessibility** — Minimum 48dp touch targets, high contrast, TalkBack labels
5. **Performance** — No jank during animations (60 FPS target, avoid nested scrolls)

---

## Color System (QzdsColorTokens)

### Light Mode

| Token | Hex | Usage |
|-------|-----|-------|
| primary | #006B5A | Buttons, active states, CTA |
| onPrimary | #FFFFFF | Text on primary background |
| primaryContainer | #7EF8DC | Secondary actions, enabled toggles |
| onPrimaryContainer | #00201A | Text on primary container |
| secondary | #4A635E | Secondary buttons, filters |
| secondaryContainer | #CCE8E2 | Inactive tabs, disabled states |
| tertiary | #476285 | Links, highlights, accents |
| tertiaryContainer | #CCDFF8 | Info badges, hints |
| surface | #FFFBFE | Backgrounds, cards |
| onSurface | #1A1A1A | Primary text color |
| error | #B3261E | Error messages, wrong answers |
| errorContainer | #F9DEDC | Error backgrounds, alerts |
| outline | #79747E | Borders, dividers |
| scrim | #000000 | Modal overlays (with 32% opacity) |

### Dark Mode

- All tones inverted for OLED optimization
- Surface: #121212 (pure black)
- OnSurface: #FFFBFE (almost white)
- Primary: lighter shade for contrast

### Game-Specific Colors (QzdsGameColorTokens)

| Token | Hex | Usage |
|-------|-----|-------|
| correctGreen | #4CAF50 | Correct answer highlight |
| wrongRed | #F44336 | Wrong answer, error states |
| neutralGray | #9E9E9E | Neutral info, disabled states |
| questionBlue | #2196F3 | Question background, headers |
| moneyGold | #FFD700 | Money ladder, premium indicators |
| lifelineOrange | #FF9800 | Lifeline buttons, 50/50 state |

---

## Typography (QzdsTypographyTokens)

All typography uses Google Fonts (Roboto for English, customizable per language).

### Text Styles

| Style | Size | Weight | Line Height | Usage |
|-------|------|--------|-------------|-------|
| **Display** | 57sp | 400 (regular) | 64sp | Game over screen, winner display |
| **Headline Large** | 32sp | 400 | 40sp | Question text (game screen) |
| **Headline Medium** | 28sp | 500 (medium) | 36sp | Screen titles, menu headers |
| **Headline Small** | 24sp | 500 | 32sp | Dialog titles, section headers |
| **Title Large** | 22sp | 500 | 28sp | Card titles, level names |
| **Title Medium** | 16sp | 500 | 24sp | Button text, answer options |
| **Title Small** | 14sp | 500 | 20sp | Tags, badges, small labels |
| **Body Large** | 16sp | 400 | 24sp | Leaderboard entries, profile text |
| **Body Medium** | 14sp | 400 | 20sp | Explanation text, descriptions |
| **Body Small** | 12sp | 400 | 16sp | Helper text, timestamps |
| **Label Large** | 14sp | 500 | 20sp | Button labels, tab labels |
| **Label Medium** | 12sp | 500 | 16sp | Small buttons, chips |
| **Label Small** | 11sp | 500 | 16sp | Tags, micro labels |

### Font Constraints

- Minimum readable size: 16sp (questions, answers)
- Body text minimum: 14sp
- Labels minimum: 12sp
- Never smaller than 11sp (accessibility)
- On compact screens, `QzdsTheme` applies an effective font scale of 0.92x at 320dp, 0.95x at 360dp, and 0.98x at 400dp; wider screens stay at 1.0x.
- The theme derives this from `LocalConfiguration.fontScale`, keeps `density` unchanged, preserves user-reduced font scale, and never lowers user-enlarged font scale below 1.0x.

---

## Spacing System (QzdsSpacingTokens)

Spacing follows 4dp baseline grid:

| Token | Value | Usage |
|-------|-------|-------|
| xs | 4dp | Micro spacing (icon padding) |
| sm | 8dp | Small gaps, input padding |
| md | 12dp | Medium spacing (between elements) |
| lg | 16dp | Large gaps, section margins |
| xl | 20dp | Extra large section spacing |
| xxl | 24dp | Card padding, screen margins |
| xxxl | 32dp | Large section breaks |
| huge | 40dp | Top-level spacing |
| giant | 48dp | Full-screen padding |
| mega | 56dp | Large component spacing |
| ultra | 64dp | Screen offset, major breaks |

**Rule:** All spacing must be a multiple of 4dp (8, 12, 16, 20, 24, 32, etc.)

---

## Shape System (QzdsShapeTokens)

| Token | Radius | Usage |
|-------|--------|-------|
| small | 4dp | Buttons, small components |
| medium | 8dp | Cards, input fields, dialogs |
| large | 16dp | Large cards, bottom sheets |
| extraLarge | 28dp | Full-screen modals |

**Button Shapes:**
- Filled buttons: medium (8dp) corner radius
- Outlined buttons: medium (8dp) corner radius
- Icon buttons: small (4dp) corner radius

**Card Shapes:**
- Regular cards: medium (8dp)
- Feature cards: large (16dp)
- Money ladder: medium (8dp)

---

## Elevation System (QzdsElevationTokens)

Material 3 elevation with shadow tokens:

| Level | Elevation | Usage |
|-------|-----------|-------|
| 0 | 0dp (none) | Flat surfaces, backgrounds |
| 1 | 1dp | Subtle depth (dividers) |
| 2 | 3dp | Disabled buttons, inactive tabs |
| 3 | 6dp | Cards, input fields |
| 4 | 8dp | Floating action buttons, modals |
| 5 | 12dp | Top-level floating items, menus |

**Rule:** Never exceed elevation 5 (12dp max shadow).

---

## Border System (QzdsBorderTokens)

| Token | Width | Color | Usage |
|-------|-------|-------|-------|
| thin | 1dp | outline | Input focus, borders |
| medium | 2dp | primary | Active states |
| thick | 3dp | error | Error states |

**Apply to:**
- Input fields: 1dp outline (focus: 2dp primary)
- Cards: 1dp outline (light mode), none (dark mode)
- Dialogs: 1dp outline (optional)

---

## Icon System (QzdsIconSizeTokens)

| Size | Dimension | Usage |
|------|-----------|-------|
| small | 16dp | Inline icons in text, badges |
| medium | 24dp | Standard icons, buttons, toolbar |
| large | 32dp | Feature icons, cards |
| xlarge | 48dp | Large buttons, splash screen |

**Icon Sources:**
- Material Icons (Google) — default source
- Custom SVG icons in drawable/
- Coil 3 for network image loading (avatars)

---

## Motion & Animation (QzdsMotionTokens)

### Animation Presets

| Preset | Duration | Easing | Usage |
|--------|----------|--------|-------|
| fastEnter | 150ms | easeOut | Quick component reveal |
| slowExit | 250ms | easeIn | Component disappear |
| standard | 300ms | easeInOutQuad | Standard transitions |
| springInteractive | 500ms | spring(dampingRatio=0.8) | Interactive, playful |
| springDamped | 500ms | spring(dampingRatio=0.6) | Smooth, less bouncy |

### Mandatory Animation Rules

**NEVER snap state changes.** All visual updates must animate:

```kotlin
// WRONG — no animation
Column(modifier = Modifier.background(if (selected) Color.Green else Color.Red))

// RIGHT — animated color change
val backgroundColor by animateColorAsState(
    targetValue = if (selected) Color.Green else Color.Red,
    animationSpec = tween(durationMillis = 200)
)
Column(modifier = Modifier.background(backgroundColor))
```

### Animation Categories

#### Visibility Animations
- **Enter:** slideInHorizontally + fadeIn (300ms)
- **Exit:** slideOutHorizontally + fadeOut (250ms)
- Use for: Overlays, dialogs, bottom sheets

```kotlin
AnimatedVisibility(
    visible = showMoneyLadder,
    enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
    exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
) {
    MoneyLadderContent()
}
```

#### Content Animations
- **Crossfade:** 300ms fade between content
- Use for: State-dependent content replacement

```kotlin
Crossfade(targetState = gameState.phase, label = "phase") { phase ->
    when (phase) {
        is Playing -> PlayingContent()
        is Answered -> AnsweredContent()
        is GameOver -> GameOverContent()
    }
}
```

#### Size Animations
- **animateContentSize:** Auto-animates height/width changes (300ms)
- Use for: Expandable cards, growing text

```kotlin
Column(modifier = Modifier.animateContentSize()) {
    Text(question)
    if (expanded) Text(fullExplanation)
}
```

#### Property Animations (Individual)
- **animateColorAsState:** 200ms
- **animateDpAsState:** 200ms for position, 150ms for size
- **animateFloatAsState:** 200ms for alpha/scale

```kotlin
val offsetX by animateDpAsState(
    targetValue = if (answered) 0.dp else 100.dp,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
)
val alpha by animateFloatAsState(
    targetValue = if (disabled) 0.5f else 1f,
    animationSpec = tween(150)
)
```

#### Navigation Transitions
- **Fade + Slide:** 300ms combined
- Use for: Screen-to-screen navigation

```kotlin
// In NavTransitions.kt
enterTransition = { fadeIn() + slideInHorizontally() }
exitTransition = { fadeOut() + slideOutHorizontally() }
```

#### Special Effects
- **Shimmer Loading:** 1000ms loop (QzdsShimmer)
- **Confetti:** 1000ms particle explosion (QzdsConfetti)
- **Particle Effects:** 500-1000ms (QzdsParticleEffect)
- **Glow Effect:** 600ms pulsing (QzdsGlowEffect)

### Easing Functions

| Easing | Usage |
|--------|-------|
| `EaseOut` | Quick start, slow finish (entering) |
| `EaseIn` | Slow start, quick finish (exiting) |
| `EaseInOutQuad` | Smooth start and end (standard) |
| `CubicBezier(0.4f, 0f, 0.2f, 1f)` | Material 3 standard |
| `Spring(dampingRatio, stiffness)` | Physical, interactive feel |

---

## Component Library (69 Qzds* Components)

### Authentication Components (10+)

| Component | Purpose |
|-----------|---------|
| QzdsTextInput | Email, username input |
| QzdsPasswordInput | Password field with show/hide |
| QzdsEmailInput | Email-specific with validation |
| QzdsOtpInput | One-time password entry (6 digits) |
| QzdsGoogleSignInButton | Google OAuth button (Material design) |
| QzdsEmailAuthButton | Email signup/signin button |
| QzdsLoadingButton | Button with progress indicator |
| QzdsCheckbox | Checkbox (T&C acceptance) |
| QzdsSwitch | Toggle switch (notifications, sound) |
| QzdsChip | Selectable chip (filters, tags) |

### Button Components (2)

| Component | Purpose |
|-----------|---------|
| QzdsButton | Filled, outlined, text button variants |
| QzdsIconButton | Icon-only button (24dp default) |

### Dialog Components (3)

| Component | Purpose |
|-----------|---------|
| QzdsDialog | General dialog container |
| QzdsAlertDialog | Confirmation dialog with CTA |
| QzdsBottomSheet | Bottom sheet modal |

### Avatar Components (3)

| Component | Purpose |
|-----------|---------|
| QzdsAvatar | Single user profile picture |
| QzdsAvatarStack | Stacked multiple avatars |
| QzdsAvatarGroup | Avatar group with counter |

### Text Components (4)

| Component | Purpose |
|-----------|---------|
| QzdsText | Body text with Qzds typography |
| QzdsHeadline | Headline text (all sizes) |
| QzdsBodyText | Body paragraph with wrapping |
| QzdsLabel | Label text with custom styling |

### Radio Components (2)

| Component | Purpose |
|-----------|---------|
| QzdsRadio | Single radio button |
| QzdsRadioGroup | Group of radio options |

### Menu Components (4)

| Component | Purpose |
|-----------|---------|
| QzdsMenu | Dropdown menu container |
| QzdsMenuItem | Individual menu item |
| QzdsDropdown | Dropdown selector |
| QzdsDropdownItem | Dropdown item with selection |

### Leaderboard Components (3)

| Component | Purpose |
|-----------|---------|
| QzdsLeaderboardRow | Single leaderboard entry |
| QzdsLeaderboardList | Scrollable leaderboard list |
| QzdsLeaderboardHeader | Header with rank/score columns |

### Game Components (6)

| Component | Purpose |
|-----------|---------|
| QzdsAnswerOption | Single answer choice (A/B/C/D) |
| QzdsQuestion | Question text display |
| QzdsCountdown | Timer circle with seconds |
| QzdsMoneyLadder | Money amounts with highlight |
| QzdsLifeline | Lifeline button (audience, 50/50, phone) |
| QzdsWinnerDialog | Victory/game-over dialog |

### Effect Components (5)

| Component | Purpose |
|-----------|---------|
| QzdsShimmer | Loading placeholder animation |
| QzdsParticleEffect | Particle burst effect |
| QzdsConfetti | Confetti cannon (victory) |
| QzdsGlowEffect | Pulsing glow border |
| QzdsBlurBehind | Frosted glass effect (Haze) |

#### Blur Fallback Policy

- Haze source/effect modifiers must route through `HazeUtils` wrappers.
- Android SDK `< 33` must skip real Haze blur and render a dimmed fallback.
- Android SDK `>= 33` keeps the standard Haze effect.
- Do not enable RenderScript blur for older Android devices; it is slower and can lag behind animated content.

### Sync & Status (1)

| Component | Purpose |
|-----------|---------|
| QzdsOfflineBanner | Offline status indicator |

### Utility Components (6)

| Component | Purpose |
|-----------|---------|
| QzdsLinearProgress | Horizontal progress bar |
| dpUtils | Convert dp to pixels |
| progressBorder | Animated border progress |
| HazeUtils | Blur backdrop utilities |
| UniversalBackground | Adaptive light/dark background |
| DialogScaffold | Dialog container wrapper |

---

## Component Usage Patterns

### Input Fields

```kotlin
QzdsTextInput(
    value = email,
    onValueChange = { email = it },
    label = "Email",
    isError = !isValidEmail(email),
    errorMessage = if (!isValidEmail(email)) "Invalid email" else ""
)
```

### Buttons

```kotlin
// Filled CTA
QzdsButton(
    text = "Play Game",
    onClick = onPlay,
    modifier = Modifier.fillMaxWidth(),
    isLoading = isLoading
)

// Outlined secondary
QzdsButton(
    text = "Cancel",
    onClick = onCancel,
    variant = ButtonVariant.Outlined
)
```

### Dialogs

```kotlin
QzdsAlertDialog(
    title = "Walk Away?",
    message = "Are you sure you want to stop playing?",
    confirmText = "Walk Away",
    dismissText = "Keep Playing",
    onConfirm = { viewModel.walkAway() },
    onDismiss = { closeDialog() }
)
```

### Game Answers

```kotlin
repeat(4) { index ->
    QzdsAnswerOption(
        text = question.options[index],
        isSelected = state.selectedAnswer == index,
        isCorrect = state.isCorrect && state.selectedAnswer == index,
        isWrong = !state.isCorrect && state.selectedAnswer == index,
        isRevealed = state.phase is Answered,
        onClick = { onSelectAnswer(index) }
    )
}
```

---

## Responsive Design

### Screen Sizes

| Class | Width | Device | Layout |
|-------|-------|--------|--------|
| Compact | < 600dp | Phone portrait | Single column, stacked |
| Medium | 600-839dp | Foldable, tablet portrait | Two columns possible |
| Expanded | >= 840dp | Tablet landscape | Full layout, sidebars |

**Current Focus:** Compact (mobile phone) — tablet support planned.

### Safe Areas & Insets

```kotlin
// Always respect system insets
Scaffold(
    modifier = Modifier.safeDrawingPadding()
) {
    Content()
}

// Edge-to-edge apps
Window.setDecorFitsSystemWindows(false)
// Content insets handled in Compose
```

---

## Dark Mode Support

### Automatic Detection

```kotlin
val isDarkMode = isSystemInDarkMode()

QzdsTheme(isDarkMode = isDarkMode) {
    AppContent()
}
```

### Manual Toggle (Settings)

```kotlin
// In SettingViewModel
var themeMode = StateFlow(ThemeMode.SYSTEM)  // SYSTEM, LIGHT, DARK

// Apply in QzdsTheme
val isDark = when (themeMode) {
    ThemeMode.SYSTEM -> isSystemInDarkMode()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}
```

---

## Accessibility Standards

### Touch Targets

- **Minimum:** 48dp x 48dp (buttons, interactive elements)
- **Padding:** Add padding to reach 48dp if icon < 24dp

```kotlin
QzdsButton(
    modifier = Modifier.size(48.dp)  // Meets minimum
)
```

### High Contrast

- **Text contrast:** WCAG AA (4.5:1) for body text
- **Icons contrast:** 3:1 minimum
- **Dark mode:** Lighter text for visibility

### Semantics & Labels

```kotlin
QzdsButton(
    text = "Play",
    modifier = Modifier.semantics {
        contentDescription = "Start new game quiz"
    }
)

Image(
    painter = painterResource(R.drawable.ic_lifeline),
    contentDescription = "50/50 lifeline"
)
```

### Text Size Options

- Settings: Allow 100%, 125%, 150% text scaling (sp-based)
- Never hardcode px; use sp for text, dp for UI

---

## Theming Pattern (Complete Example)

```kotlin
@Composable
fun QzdsTheme(
    isDarkMode: Boolean = isSystemInDarkMode(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (isDarkMode) {
        darkColorScheme(
            primary = Color(0xFF7EF8DC),
            surface = Color(0xFF121212),
            onSurface = Color(0xFFFFFBFE)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF006B5A),
            surface = Color(0xFFFFFBFE),
            onSurface = Color(0xFF1A1A1A)
        )
    }
    
    CompositionLocalProvider(
        LocalQzdsColors provides colorScheme,
        LocalQzdsSpacing provides QzdsSpacingTokens,
        LocalQzdsTypography provides AppTypography,
        LocalQzdsShapes provides QzdsShapeTokens,
        LocalQzdsElevation provides QzdsElevationTokens
    ) {
        Surface(color = colorScheme.surface) {
            content()
        }
    }
}
```

---

## Design Checkpoints

Before committing any UI changes:

- [ ] All animations applied (no snapping states)
- [ ] Colors match token system (no hardcoded #HEX)
- [ ] Typography follows scale (no random sizes)
- [ ] Spacing multiples of 4dp (8, 12, 16, 20, etc.)
- [ ] Touch targets >= 48dp
- [ ] Text contrast >= WCAG AA (4.5:1)
- [ ] Dark mode toggle tested
- [ ] Responsive on phones, tablets if applicable
- [ ] Semantics labels on images/icons
- [ ] No jank (60 FPS target)

---

## Resources

- **Material 3 Spec:** https://m3.material.io
- **Compose Animation Guide:** https://developer.android.com/jetpack/compose/animation
- **Accessibility Guidelines:** https://developer.android.com/guide/topics/ui/accessibility
- **Haze Library:** https://chrisbanes.dev/haze/ (blur effects)

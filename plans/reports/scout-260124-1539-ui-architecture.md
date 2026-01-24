# UI Architecture Scout Report: UI-Components & Theme Modules

**Report Date**: 2026-01-24  
**Modules Scanned**: `ui-components/` (47 files, 4846 LOC) + `theme/` (5 files, 373 LOC)

---

## Executive Summary

The AI-Quiz UI framework implements a cohesive **Quiz Design System (Qzds)** with 40+ reusable Compose components organized by function. The architecture follows Material3 foundation with custom theming, animation effects, and glassmorphic design patterns. All components use the `Qzds` prefix convention for discoverability.

**Key Strengths**:
- Unified design system with extensive color palette (10+ color families)
- Advanced animation & effect patterns (glitch, progress borders, animated counters)
- Modular component structure by category (buttons, avatars, dialogs, game, text)
- Haze glass effect integration for depth & hierarchy
- Comprehensive typography hierarchy with semantic naming

---

## 1. Theme Module Architecture (5 Files)

### 1.1 Color System (`Colors.kt`)
**Purpose**: Centralized color palette with semantic naming and tonal variants

**Color Families** (137 total color values):
- **Grayscale**: Black (900-50), White (900-50), Grey (900-50) - Material-aligned shades
- **Primary**: Purple (900-50) - Brand primary, 10 variants
- **Secondary**: Blue (900-50), Mint (900-50) - Supporting colors
- **Status**: Green, Red, Yellow - Feedback & state indication
- **Premium Tiers**: MilestoneOrange, MilestoneGold, Silver - Achievement levels
- **Material3 Legacy**: Purple80, PurpleGrey80, Pink80 - M3 fallback

**Pattern**: Consistent naming convention enables:
```kotlin
val Blue500 = Color(0xFF0036F9)       // Primary
val Blue400 = Color(0xFF325DFA)       // Lighter
val Blue100 = Color(0xFFAEBFFD)       // Lighter
```

### 1.2 Typography (`Typography.kt` + `TextTypos.kt`)

**Font Family**: Be Vietnam Pro (Google Fonts) - single family across all styles

**Material3 Integration** (`Typography.kt`):
- Base Material typography with BeVietnamPro override
- 15 Material styles: displayLarge/Medium/Small, headline*, title*, body*, label*

**Custom Semantic Hierarchy** (`TextTypos.kt` - 20 composable style getters):

| Category | Styles | Use Case |
|----------|--------|----------|
| **Headings** | H1-H5 | typographyH1 (48sp Bold), H5 (24sp SemiBold) |
| **Subtitles** | Subtitle1-2 | Subtitle1 (18sp Bold), Dialog headers |
| **Captions** | Caption1-2, Caption*Bold | Small text, labels, metadata |
| **Buttons** | Giant/Large/Medium/Small/Tiny | Button typography, font sizes 10-18sp |
| **Body** | Body1, Body1Bold, Body2, Body2Bold | Content text, 14-16sp |
| **Label** | Label | Semantic label, 12sp SemiBold |

### 1.3 Dimensions (`Dimens.kt`)

**Spacing Scale** (14 values):
```kotlin
SpaceXXXS = 1.dp     // Micro spacing
SpaceXXS = 2.dp      // Fine control
SpaceXS = 4.dp       // Compact
SpaceSmall = 10.dp   // Small gap
SpaceMedium = 16.dp  // Standard (most used)
...
SpaceMassive = 120.dp  // Large sections
```

**Radius Scale** (7 values, inclusive design):
```kotlin
RadiusXS = 2.dp      // Subtle
RadiusMedium = 8.dp  // Default
RadiusFull = 999.dp  // Fully rounded
```

**Icon Sizes** (13 values):
```kotlin
IconSizeXXS = 8.dp
IconSizeMedium = 24.dp  // Default
IconSizeXL = 40.dp
IconSizeEnormous = 120.dp
```

### 1.4 Theme Composition (`Theme.kt`)

**Composition Pattern**:
```kotlin
private val DarkColorScheme = darkColorScheme(
    primary = Purple80, secondary = PurpleGrey80, tertiary = Pink80
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColorScheme, typography = AppTypography, ...)
}
```

**Exported Entry Points**:
- `AppTheme()` - Full app theme
- `UiComponentsTheme()` - Wrapper for preview/component library

---

## 2. Component Catalog (40+ Qzds* Components)

### 2.1 Button Components (3 files)

#### `QzdsGameButton` (143 lines)
**State Model**: `QzdsGameButtonUiState(text, iconUrl?, iconRes?, color, textGlow, isEnable)`

**Visual Features**:
- Multi-layer shadow system (drop shadow + inner shadow + gradient border)
- Radial gradient fill overlay (white shimmer effect from center)
- Optional text glow (shadow effect for emphasis)
- Icon support (URL or resource)
- Text styling with conditional glow shadow

**Usage Pattern**:
```kotlin
QzdsGameButton(
    modifier = Modifier.width(300.dp).height(45.dp),
    uiState = QzdsGameButtonUiState(
        text = "CHƠI NGAY",
        color = Purple700,
        textGlow = true
    ),
    onClick = { /* action */ }
)
```

**Design Insights**:
- Circular fully-rounded shape (`RadiusFull`)
- Radial shader brush for center highlight
- Alpha-based borders for subtle separation
- Disabled state support via `clickable(enable)`

#### `QzdsActionButton` (59 lines)
**Usage**: Floating action buttons for secondary actions

**Features**:
- 40dp fixed size (`IconSizeXL`)
- Linear gradient background (white 60% → 10% alpha)
- Circular icon inside
- Minimal border (1px white at 10% alpha)

#### Reusable State Classes
- `QzdsGameButtonUiState` - Primary button configuration
- `QzdsActionButtonUiState` - Implicit (passed via parameters)

---

### 2.2 Avatar Components (4 files)

#### `QzdsAvatar` (135 lines)
**Advanced Features**:
- **Dynamic sizing** via `onGloballyPositioned()` - calculates border thickness based on container
- **Tier-based color gradients**:
  - MY_PROFILE: Mint500 → Blue500
  - GOLD: Yellow600 → Yellow200 → Yellow900
  - SILVER: Grey200 → White300
  - BRONZE: Custom orange gradient
  - NORMAL: Subtle white gradient
- **Animated progress border** using custom `progressBorder()` modifier
- **500ms animation** on percentile change via `Animatable`

**Composition Chain**:
1. Outer gradient border (unfilled track)
2. `progressBorder()` animated overlay (filled portion)
3. Inner background (purple gradient base)
4. AsyncImage overlay (user avatar or default icon)

**State Model**: `UserProfileUiState(avatarUrl?, name, level, tier, percentile, totalMoney)`

#### `QzdsAvatarLevel` (79 lines)
**Usage**: Display level badge with icon

**Layout**: Row with level icon + text  
**Styling**: Linear gradient background + border

---

### 2.3 Dialog & Popup Components (5 files)

#### `DialogScaffold` (62 lines - Generic Framework)
**Generic Type**: `<T : Any>`

**Features**:
- Reusable dialog container with fade animations
- Haze effect integration for backdrop blur
- Manages content lifecycle (preserves `lastContent` during exit animation)
- Supports custom enter/exit transitions

**Animation Spec**:
```kotlin
enter: EnterTransition = fadeIn(tween(easing = LinearEasing))
exit: ExitTransition = fadeOut(tween(easing = LinearEasing))
```

**Backdrop Behavior**:
- Clickable backdrop triggers `onBackdropClick`
- Haze effect applied to full screen
- Content centered in viewport

#### `QzdsInfoDialog` (259 lines)
**Usage**: Information/confirmation dialogs

**Layout Structure**:
```
Outer Box (padding)
  ├─ Purple gradient container (rounded, bordered)
  │   ├─ Inner white content box
  │   │   ├─ Yellow header strip (top)
  │   │   │   └─ Title + Icon with glow shadow
  │   │   └─ Content column (below header)
  │   │       ├─ Message text (centered)
  │   │       └─ Action button
```

**State Model**: `QzdsInfoDialogContent(title, message, buttonText, buttonColor, iconRes)`

**Visual Effects**:
- Yellow header with inner shadow + radial gradient overlay
- Nested gradient borders (purple outer, white inner)
- Glow shadow on title text

#### `QzdsAuth` (286 lines)
**Purpose**: Google Sign-In flow UI

**State Model**: `QzdsAuthUiState(title, message, signInButtonText, dismissButtonText, isAuthenticating, errorMessage?)`

**Conditional Rendering**:
- Loading state: `CircularProgressIndicator` (Purple500)
- Default state: Two action buttons
- Error state: Red error message display

#### `QzdsSignOutConfirm` (similar structure)
**Usage**: Confirm sign-out dialog

---

### 2.4 Game Components (8 files)

#### `AnswerOption` (254 lines - Complex)
**Composition**: Pill-shaped answer choice with dynamic state feedback

**State Model**: `AnswerOptionUiState(answerLabel, answerText, state, percentile?)`

**Answer State Enum**: `AnswerState(IDLE, SELECTED, CORRECT, INCORRECT)`
- Color mapping: Correct=Green, Incorrect=Red, Selected=Blue, Idle=White

**Advanced Features**:
1. **Blinking animation on CORRECT state** (10 cycles, 100ms each)
   ```kotlin
   for (i in 0..10) {
       backgroundColor = if (i % 2 == 0) correctColor else idleColor
       delay(100L)
   }
   ```

2. **Glitch effect on text** via `qzdsGlitchEffect` modifier
   - Config: 10 slices, 500ms, 5px translation, 0.15 scale
   - Triggered on answerText change

3. **Percentile badge** (top-right)
   - Gradient background (Blue500 → Mint500)
   - Animated text counter with `QzDsAnimatedText`
   - Separate glitch trigger

4. **Haze integration** for glass effect

#### `GameCountDownTimer` (101 lines)
**Usage**: Countdown timer display with progress indicator

**State Model**: `GameCountDownTimerUiState(totalTime, remainingTime, formattedTime)`

**Features**:
- Pill shape with `progressBorder()` gradient indicator
- Animated content size
- Haze glass effect
- White gradient progress colors (0.1 → 1.0 → 0.5 alpha)

#### `GameMoneyAmount`, `QuestionPanel`, `GameFeatureButton`
**Specialized game UI elements with state-driven rendering**

---

### 2.5 Text & Animation Components (4 files)

#### `QzDsAnimatedText` (147 lines - Advanced Animation)
**Concept**: Character-rolling text animation (like slot machine)

**Algorithm**:
1. Calculate per-character roll count (random: 5-10 rolls)
2. Animate each character through random alphabet sequence
3. Reveal correct character when roll count exhausted
4. Staggered animation via `AnimatedContent` per character

**Features**:
- Configurable roll duration (default 50ms)
- Custom allowed character set
- Composable render callback (child renders each character)
- Vertical slide transition per character

**Usage**:
```kotlin
QzDsAnimatedText(text = "100%", rollDurationMillis = 30L) { char ->
    Text(char.toString(), style = typographySubtitle1)
}
```

#### `QzDsAnimatedMoneyCounter`, `QzDsAnimatedTextCounter`, `QzDigit`
**Specialized counters for game scores and rewards**

---

### 2.6 Text Display Components (3 files)

#### `MenuUserPanel`, `MenuTopCompose`, `LeaderBoardProfile`
**Menu-specific UI patterns**

---

### 2.7 Effect Components (2 files)

#### `QzdsGlitchEffect` (257 lines - Signature Effect)
**Config Model**: `QzdsGlitchConfig(slices, durationMillis, glitchColors, maxTranslation, maxScale)`

**Algorithm**:
1. Split content into N slices (horizontal)
2. Animate intensity 10 → 0 (chaos → calm) using `EaseInOutBounce`
3. Per-slice mutations:
   - Random X-axis translation (±20px by default)
   - Random X-axis scale (0-30% variation)
   - Random color overlay (cyan, magenta, yellow, red, green, blue)
4. Graphics layer for efficient rendering

**Technical Details**:
- Uses `rememberGraphicsLayer()` for content caching
- `drawWithContent` for mutation tracking
- `BlendMode.SrcAtop` for color overlay blending
- Step-based intensity calculation: `intensity = step / 10f`

**Visual Presets**:
- Default: 20 slices, 500ms, 20px max translation
- Intense: 40 slices, 800ms, 30px translation, 0.5 scale
- Cyberpunk: Custom color palette with cyan/magenta

---

### 2.8 Progress & Utility Components (3 files)

#### `QzdsLinearProgress`
**Purpose**: Linear progress bar

#### `progressBorder()` Modifier (268 lines - Utility)
**Advanced Path Drawing**:
- Circular progress border with gradient fill
- Handles rounded corners (arc segments)
- Calculates perimeter and progress offset
- Supports partial arc rendering

**Uses `consumeSegment()` helper**: Tracks drawn length vs. total progress length

**Applied In**:
- Avatar progress ring
- Timer countdown border
- Answer option state indicator

#### `QzdsLinearProgress`, `dpUtils.kt`
**Dimension conversion utilities**

---

### 2.9 Accessibility Components (4 files)

#### `QzdsInfoDialog`, `QzdsAuth`, `QzdsSignOutConfirm`
**Patterns**:
- Large touch targets (48dp minimum)
- High contrast text (White on colored backgrounds)
- Clear semantic hierarchy
- Loading state feedback

---

### 2.10 Popup & Launcher Components (3 files)

#### `HazeUtils.kt` (13 lines)
**Configuration**:
```kotlin
val defaultHazeStyle = HazeStyle(
    blurRadius = RadiusLarge,  // 16.dp
    noiseFactor = 0F,
    tints = listOf(HazeTint(color = Color.Black.copy(alpha = 0.1f)))
)
```

#### `UniversalBackground`, `HazeUtils`
**Reusable backdrop patterns**

---

## 3. Component Organization By Category

### Button Hierarchy
```
Button Components (3 files)
├─ QzdsGameButton ─ Primary action, gradient fill, icon support
├─ QzdsActionButton ─ Floating secondary, fixed 40dp
└─ Game-specific buttons
```

### Avatar Hierarchy
```
Avatar Components (4 files)
├─ QzdsAvatar ─ Main profile with animated progress ring + tier colors
├─ QzdsAvatarLevel ─ Level badge display
├─ MenuProfile ─ Menu-specific variant
└─ LeaderBoardProfile ─ Leaderboard variant
```

### Game Components
```
Game UI (8 files)
├─ AnswerOption ─ Answer choice with state feedback + glitch
├─ GameCountDownTimer ─ Countdown with progress
├─ GameMoneyAmount ─ Animated money display
├─ QuestionPanel ─ Question text container
├─ GameFeatureButton ─ Lifeline/feature button
└─ Game state UI models
```

### Text & Animation
```
Text Components (4 files)
├─ QzDsAnimatedText ─ Character rolling animation
├─ QzDsAnimatedMoneyCounter ─ Animated number counter
├─ QzDsAnimatedTextCounter ─ Generic animated counter
└─ QzDigit ─ Individual digit rendering
```

### Dialog & Popups
```
Dialog System (5 files)
├─ DialogScaffold ─ Generic reusable container
├─ QzdsInfoDialog ─ Information/confirmation dialog
├─ QzdsAuth ─ Google Sign-In dialog
├─ QzdsSignOutConfirm ─ Sign-out confirmation
└─ Auth UI state models
```

---

## 4. Design Patterns & Conventions

### 4.1 Naming Convention
**Prefix System**: `Qzds*`
- Indicates custom Quiz Design System component
- Enables IDE autocomplete filtering
- Examples: `QzdsGameButton`, `QzdsAvatar`, `QzdsInfoDialog`

**State Model Suffix**: `*UiState`
- Immutable data classes
- Examples: `QzdsGameButtonUiState`, `QzdsAuthUiState`, `AnswerOptionUiState`

### 4.2 Composition Pattern

**Three-Layer Architecture**:
```kotlin
@Composable
fun Qzds*(modifier: Modifier, uiState: State, callbacks: () -> Unit) {
    // Outer container with shadow/border
    Box(modifier.customModifiers()) {
        // Middle layer with gradient
        Box(Modifier.background(Brush.gradient(...))) {
            // Inner content with text/image
            Content()
        }
    }
}
```

### 4.3 Animation Patterns

**Animatable Pattern** (used in avatars):
```kotlin
val animatedProgress = rememberSaveable(saver = ...) { Animatable(0f) }
LaunchedEffect(uiState.trigger) {
    animatedProgress.animateTo(targetValue = ..., animationSpec = tween(...))
}
```

**Graphics Layer Pattern** (glitch effect):
```kotlin
val graphicsLayer = rememberGraphicsLayer()
return drawWithContent {
    graphicsLayer.record { this@drawWithContent.drawContent() }
    // Apply mutations to recorded layer
}
```

### 4.4 State Management

**Immutable UI State**:
```kotlin
@Immutable
data class QzdsGameButtonUiState(
    val text: String,
    val color: Color,
    val isEnable: Boolean = true
)
```

**Composable Callback Parameters**:
```kotlin
onClick: () -> Unit = {}
onDismiss: () -> Unit = {}
onSignIn: () -> Unit = {}
```

---

## 5. Visual Design System

### 5.1 Color Psychology

| Family | Purpose | Variants |
|--------|---------|----------|
| **Purple** | Primary brand | 900-50 (dark to light) |
| **Blue** | Secondary action | Cold, trust |
| **Mint** | Accent | Fresh, modern |
| **Green** | Success/Correct | Positive feedback |
| **Red** | Error/Incorrect | Negative feedback |
| **Yellow** | Warning/Dialog header | Attention |
| **Gold/Silver** | Achievement tiers | Premium status |

### 5.2 Effect Stack

**Per-Component Effects**:
1. **Drop Shadow** - Elevation
2. **Inner Shadow** - Inset depth
3. **Gradient Fill** - Dimension
4. **Border/Stroke** - Separation
5. **Haze Blur** - Glass morphism

**Example (QzdsGameButton)**:
```
Shadow(24.dp radius, color alpha 0.42)
├─ Background (solid color or gradient)
├─ Inner Shadow (12.dp, purple100 0.64 alpha)
├─ Border (1px white 0.24 alpha)
└─ Radial Gradient Overlay (white center fade)
```

### 5.3 Glassmorphism Implementation

**Haze Integration**:
- `HazeState` manages blur rendering
- `hazeSource()` marks source area
- `hazeEffect()` applies blur to target
- `defaultHazeStyle`: 16dp blur radius, black 0.1 alpha tint

**Components Using Haze**:
- AnswerOption
- GameCountDownTimer
- Dialog backdrops
- UniversalBackground

---

## 6. Animation & Interaction Patterns

### 6.1 Animation Specs Used

| Pattern | Duration | Easing | Use Case |
|---------|----------|--------|----------|
| Glitch Effect | 500ms | EaseInOutBounce | Wrong answer feedback |
| Avatar Progress | 500ms | tween | Level-up animation |
| Character Roll | 50ms per char | LinearEasing | Text reveal |
| Countdown Timer | Continuous | Linear | Time tracking |
| Fade In/Out | Default | LinearEasing | Dialog appearance |
| Blink | 100ms per cycle | None | Correct answer flash |

### 6.2 State-Driven Animation

**Answer Feedback Loop**:
1. User selects → `SELECTED` state (blue highlight)
2. System validates → `CORRECT` or `INCORRECT`
3. Correct state → blink animation (10 cycles)
4. Percentile update → glitch + animated counter

### 6.3 Continuous Effects

**Haze Blur**: Always active on dialogs, computed dynamically  
**Progress Borders**: Smooth animation via `Animatable` + recomposition  
**Glitch Trigger**: Manual trigger increment, cascades effect

---

## 7. Accessibility Considerations

### 7.1 Touch Target Sizing
- Buttons: 45-48dp minimum height
- Avatar: 100+ dp
- Progress rings: Dynamic sizing with `onGloballyPositioned()`

### 7.2 Color Contrast
- Text: White (0xFFFFFFFF) on colored backgrounds
- Borders: White with alpha modulation for depth
- Status colors: Material-aligned (green/red/yellow)

### 7.3 State Communication
- Visual feedback on interaction (color change, glitch)
- Loading indicators (CircularProgressIndicator)
- Error messages in red with clear text
- Disabled state support

### 7.4 Typography Hierarchy
- 20 semantic text styles from `typographyH1` to `typographyCaption2`
- Clear size progression
- Font weight variation (Normal → Bold → SemiBold)

---

## 8. Key Reusable Utilities

### Modifier Extensions

**progressBorder()**
```kotlin
fun Modifier.progressBorder(
    progress: Float,
    colors: List<Color>,
    strokeWidth: Dp = SpaceXS,
    cornerRadius: Dp = RadiusFull
): Modifier
```
- Draws animated circular progress border
- Gradient color support
- Handles partial arc rendering

**qzdsGlitchEffect()**
```kotlin
fun Modifier.qzdsGlitchEffect(
    trigger: Int,
    config: QzdsGlitchConfig = QzdsGlitchConfig()
): Modifier
```
- Applies glitch distortion animation
- Configurable slices, colors, translation

### Helper Functions

**dpUtils.kt**: Density conversion utilities  
**HazeUtils.kt**: Pre-configured haze style constants

---

## 9. Component Lifecycle & State Patterns

### Lifecycle Management
1. **Creation**: State initialized (often empty or default)
2. **Composition**: Rendered with current state
3. **LaunchedEffect**: Animation triggers on state change
4. **Recomposition**: UI updates on state mutation
5. **Cleanup**: Resources released (graphics layers cleaned)

### State Preservation
- `rememberSaveable()` for animation state (survives config changes)
- `mutableStateOf()` for local UI state
- `derivedStateOf()` for computed properties

---

## 10. Integration Points

### With Main App
- All components imported in main app module
- DI via Koin (theme providers)
- Navigation integration (dialogs via NavController)

### External Dependencies
- **Material3**: Base components, colors, typography
- **Coil3**: Image loading (`AsyncImage`)
- **Haze**: Glass morphism effects
- **Jetpack Compose Animation**: Core animation APIs

### Data Flow
```
ViewModel (StateFlow)
    ↓ (emits UiState)
Route/Screen
    ↓ (creates component)
Qzds* Component
    ↓ (receives UiState)
Visual Rendering
```

---

## 11. Performance Considerations

### Efficient Rendering
- **Graphics Layers**: Cache rendered content (glitch effect)
- **Derived State**: Lazy computation of character lists
- **Animatable**: Controlled animation stepping
- **Key Blocks**: Prevent unnecessary recomposition in lists

### Memory Management
- `rememberGraphicsLayer()`: Graphics resources
- Haze blur computation (expensive, but optimized)
- Character animation buffers

### Optimization Patterns
- `animateContentSize()` for smooth size transitions
- `hazeEffect()` applied selectively (not all containers)
- Glitch effect only active during animation window

---

## 12. Unresolved Questions & Recommendations

### Questions
1. **Haze Performance**: Impact on low-end devices (A11-12)? Fallback strategy needed?
2. **Animation Smoothness**: Are 50ms rolls sufficient on mid-range devices?
3. **Color Contrast**: AA compliance verified for all state combinations?

### Recommendations for Enhancement
1. **Component Gallery**: Create Compose Preview catalog for all 40+ components
2. **Accessibility Audit**: WCAG 2.1 AA compliance testing
3. **Dark Mode Variants**: Explicit dark/light theme variants
4. **Animation Presets**: Additional easing curves library
5. **Performance Monitoring**: Track glitch effect FPS on various devices
6. **Documentation**: API reference for each component's state model
7. **Testing**: Add UI tests for state transitions and animations

---

## Appendix: File Inventory

### Theme Module (5 files, 373 LOC)
- `Theme.kt` (26 lines) - Theme composition
- `Colors.kt` (137 lines) - Color palette
- `Typography.kt` (38 lines) - Material3 typography
- `TextTypos.kt` (133 lines) - Semantic text styles
- `Dimens.kt` (44 lines) - Spacing & sizing constants

### UI-Components Module (47 files, 4846 LOC)

**Button Components** (3)
- QzdsGameButton, QzdsActionButton, state models

**Avatar Components** (4)
- QzdsAvatar, QzdsAvatarLevel, menu/leaderboard variants

**Dialog Components** (5)
- DialogScaffold, QzdsInfoDialog, QzdsAuth, QzdsSignOutConfirm, state models

**Game Components** (8)
- AnswerOption, GameCountDownTimer, GameMoneyAmount, QuestionPanel, GameFeatureButton, lifeline states

**Text & Animation** (4)
- QzDsAnimatedText, QzDsAnimatedMoneyCounter, QzDsAnimatedTextCounter, QzDigit

**Menu Components** (3)
- MenuUserPanel, MenuTopCompose, related states

**Effect & Utility** (5)
- QzdsGlitchEffect (config + modifier), progressBorder, HazeUtils, dpUtils

**Additional** (7)
- Leaderboard components, sync indicator, radio selection, background, popup utilities

---

**End of Report**

Report generated for AI-Quiz Android Kotlin project  
Focus: Design system architecture, component patterns, animation effects

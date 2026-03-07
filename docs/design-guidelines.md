# Millionaire AI Quiz - Design Guidelines

**Last Updated**: March 7, 2026
**Design System**: Material Design 3 + Haze Glassmorphism + AI Assistant Dialog + Email Auth Dialogs
**Framework**: Jetpack Compose 2026.01.00 (55+ Qzds components)
**UI Files**: 100+ Compose files (5 screens, 12+ dialogs including email auth dialogs, 55+ components)
**Recent**: Email auth multi-step dialogs (sign-in/sign-up/forgot-password/OTP/reset), Update Password in Menu sign-out dialog, @Stable dialog state, Forgot Password loading state

---

## 1. Design System Overview

### 1.1 Design Philosophy
- **Clarity First**: Clean, readable UI with clear information hierarchy
- **Responsive**: Adaptive layouts for devices from 4" phones to 7" tablets
- **Engaging**: Smooth animations, glassmorphic effects for visual appeal
- **Accessible**: WCAG AA compliance, 48dp minimum touch targets
- **Performance**: 60fps animations, optimized for 55fps minimum

### 1.2 Brand Identity
- **Primary Color**: Quiz Quiz Brand Gold (from Material 3 palette)
- **Secondary Colors**: Emerald Green (success), Ruby Red (error), Sky Blue (info)
- **Surface**: Material 3 Dynamic Color (device theme-aware)
- **Typography**: Google Sans (system default on Android)
- **Glassmorphism**: Haze effect for elevated surfaces (dialogs, cards)

---

## 2. Component Library (Qzds Design System)

### 2.1 Component Naming Convention
**Pattern**: `Qzds` + Feature + Composable Type

Examples:
```kotlin
// Buttons
QzdsGameButton          // Primary game action button
QzdsLifelineButton      // Lifeline action button
QzdsAnswerOption        // Answer selection button

// Cards & Containers
QzdsMoneyLadderLevel    // Single ladder level card
QzdsLeaderboardCard     // User rank card
QzdsGameSessionCard     // Game statistics card

// Text & Display
QzdsAnimatedText        // Animated text transitions
QzdsCountdownTimer      // Timer display with animations
QzdsUserAvatar          // User profile avatar with badge

// Dialogs & Overlays
QzdsMoneyLadderDialog   // Full money ladder visualization
QzdsAIAssistantDialog   // AI hint delivery dialog
QzdsAudiencePollDialog  // Audience vote distribution
QzdsGameResultDialog    // Win/loss result screen
```

### 2.2 Core Components (55+ Total)

#### Input Components
- **QzdsGameButton**: Primary action button with ripple effect
- **QzdsAnswerOption**: Radio-button style answer selection (high contrast)
- **QzdsCustomCheckbox**: Lifeline usage indicator checkbox
- **QzdsSlider**: Settings sliders (difficulty, volume)

#### Display Components
- **QzdsMoneyLadderLevel**: Single ladder entry (level, amount, safe haven indicator)
- **QzdsLeaderboardCard**: User rank with avatar, name, score
- **QzdsCountdownTimer**: Real-time countdown with color transitions (green → yellow → red)
- **QzdsProgressBorder**: Circular progress border for game metrics
- **QzdsAnimatedText**: Typewriter/fade animations for text reveal

#### Container Components
- **QzdsGlassmorphicDialog**: Blurred background with frosted glass dialog
- **QzdsElevatedCard**: Material 3 elevated card with shadow
- **QzdsTopAppBar**: Custom app bar with quiz branding
- **QzdsBottomSheet**: Slide-up sheet for secondary actions

#### Specialized Components
- **QzdsUserAvatar**: Circular avatar with level badge + experience ring
- **QzdsMoneyLadder**: Full 15-level ladder with smooth scrolling
- **QzdsAudiencePollChart**: Bar chart showing vote distribution
- **QzdsGameSessionHeader**: Question counter, difficulty badge, timer

### 2.3 Component Sizing & Spacing

**Touch Targets** (WCAG AA minimum: 48dp)
- Button minimum height: 48dp
- Button minimum width: 48dp
- Interactive element padding: 8dp - 12dp

**Card Spacing**
- Horizontal padding: 16dp (standard), 12dp (compact)
- Vertical padding: 16dp (cards), 12dp (dialogs)
- Between elements: 8dp (tight), 12dp (standard), 16dp (loose)

**Typography Sizes**
- Display Large: 57sp (not used in this app)
- Headline Large: 32sp (game screen titles)
- Headline Medium: 28sp (dialog titles)
- Headline Small: 24sp (section headers)
- Body Large: 16sp (primary content text)
- Body Medium: 14sp (secondary content)
- Label Large: 14sp (button text, labels)

---

## 3. Screen Design Patterns

### 3.1 Splash Screen
**Pattern**: Logo + Loading animation
- Logo centered (animated fade-in)
- Loading spinner below logo
- Background: Gradient (brand colors)
- Purpose: Audio system init, Supabase connection check
- Duration: 1.5 - 3 seconds

### 3.2 Menu Screen
**Pattern**: Vertical stack with accent cards
- User profile header (avatar, name, stats)
- Primary action button (Play Quiz)
- Secondary buttons (Leaderboard, Settings)
- Background: Material surface color
- Animation: Card slide-in on appear

### 3.3 Game Screen
**Pattern**: Layered information architecture
- Top: Money ladder (scrollable, current level highlighted)
- Middle: Question display + answer options (4 radio buttons)
- Bottom: Timer + lifeline buttons
- Overlay dialogs: For lifeline dialogs, confirmations

### 3.4 Leaderboard Screen
**Pattern**: Vertical scrolling list with rankings
- Time filter tabs (Today / Week / All-Time)
- User's rank highlighted with accent color
- Player cards: Rank badge + avatar + name + score
- Pull-to-refresh gesture support

### 3.5 Settings Screen
**Pattern**: Grouped preference sections
- Audio settings (sound toggle, music toggle, volume slider)
- Game settings (difficulty selector, timings)
- Account section (profile view, logout)
- About section (version, credits)

---

## 4. Dialog Overlay Patterns

### 4.1 Money Ladder Dialog
- Full-screen overlay with blurred background (Haze effect)
- 15 levels displayed vertically
- Current level: Gold highlight + animation
- Safe haven levels: Shield icon indicator
- Scroll to current position on appear
- Close button: X in top-right corner

### 4.2 AI Assistant Dialog
- Centered card dialog with glassmorphic effect
- AI icon + "AI Assistant" title
- Hint text (large, readable)
- Explanation section (collapsible)
- Close button or action button

### 4.3 Audience Poll Dialog
- Bar chart visualization (horizontal bars)
- Option A, B, C, D with vote percentages
- Color-coded bars (option color match)
- Percentage labels right-aligned
- Animation: Bars animate from 0 to final percentage

### 4.4 Game Result Dialog
- Center-aligned card with game outcome
- Result message (large, prominent)
- Final score + money earned
- Next/Retry/Home buttons
- Animation: Scale-in + fade

### 4.5 Email Auth Dialog (`QzdsEmailAuthDialog` - Mar 2026)

Multi-step form hosted in a single dialog with animated step transitions:

| Step | Component | Purpose |
|------|-----------|---------|
| **Sign In** | `QzdsSignInFields` | Email + password fields, Forgot Password link |
| **Sign Up** | `QzdsSignUpFields` | Email + password + confirm password |
| **Forgot Password** | `QzdsForgotPasswordFields` | Email field, submit sends OTP |
| **Verify OTP** | `QzdsVerifyOtpFields` | 6-digit OTP code entry |
| **Reset Password** | `QzdsResetPasswordFields` | New password + confirm |

**Loading State Pattern**: Forgot Password submit button dims text (50% alpha) when request in flight to indicate disabled state without using a boolean flag on the button.

**Error Display**: Auth errors shown inline below the relevant field using `AuthErrorMapper` output.

### 4.6 Sign-Out Confirm Dialog (`QzdsSignOutConfirmDialog` - Mar 2026)

Shown when authenticated user taps sign-out in Menu:
- Confirmation prompt text
- "Update Password" option visible only for email-authenticated users (`AuthUser.hasEmailProvider == true`)
- "Sign Out" confirm button
- "Cancel" dismiss button

**Update Password Dialog** (`QzdsUpdatePasswordDialog`): Current password (if applicable) + new password + confirm. Accessed from sign-out confirm dialog for email users.

---

## 5. Typography & Font Pairing

### Primary Font: System Default (Google Sans)
- Weights: Regular (400), Medium (500), Bold (700)
- No custom fonts (reduce APK size)
- Supports Vietnamese characters natively

### Font Scale Application
| Type | Size | Weight | Usage |
|------|------|--------|-------|
| **Display** | 32sp | Bold | Game screen title |
| **Headline** | 28sp | Bold | Dialog titles |
| **Title** | 24sp | Medium | Section headers |
| **Body** | 16sp | Regular | Main content |
| **Label** | 14sp | Medium | Button text, labels |
| **Small** | 12sp | Regular | Hint text, meta info |

---

## 6. Color Palette

### Material 3 Dynamic Colors
- **Primary**: Device theme primary (default: Quiz Brand Gold)
- **Secondary**: Device theme secondary (default: Emerald)
- **Tertiary**: Device theme tertiary (default: Sky Blue)
- **Surface**: Background color (adapts to light/dark mode)
- **On-Surface**: Text color (adapts to light/dark mode)

### Custom Brand Colors
```kotlin
// Quiz Design System Colors
val QuizGold = Color(0xFFFFD700)           // Primary brand
val QuizEmerald = Color(0xFF10B981)        // Success
val QuizRuby = Color(0xFFEF4444)           // Error
val QuizSkyBlue = Color(0xFF3B82F6)        // Info
val QuizCharcoal = Color(0xFF1F2937)       // Dark surface
val QuizLightGray = Color(0xFFF3F4F6)      // Light surface
```

### Usage Guidelines
- **Primary Actions**: Quiz Gold button
- **Success States**: Emerald color + checkmark icon
- **Error States**: Ruby red + alert icon
- **Correct Answer**: Emerald highlight
- **Incorrect Answer**: Ruby red highlight
- **Disabled State**: 50% opacity + gray color

---

## 7. Animation & Transition Patterns

### 7.1 Button Interactions
- **Tap**: Ripple effect (Material 3 standard)
- **Disabled**: 50% opacity, no ripple
- **Loading**: Indeterminate progress indicator inside button

### 7.2 Screen Transitions
- **Enter**: Fade-in (200ms) with slight slide-up (50dp)
- **Exit**: Fade-out (150ms) with slight slide-down
- **Dialog**: Scale-in from center (150ms)

### 7.3 List Animations
- **Item Enter**: Stagger animation (delay = index × 50ms)
- **Item Update**: Cross-fade (100ms)
- **Scroll**: Smooth without janky jumps

### 7.4 State Change Animations
- **Question Change**: Fade-out old → Fade-in new (300ms)
- **Timer Countdown**: Color transition (green → yellow → red)
- **Money Ladder Scroll**: Smooth scroll to current level (400ms)

---

## 8. Accessibility Standards (WCAG AA)

### 8.1 Color Contrast
- **Text on Background**: Minimum 4.5:1 ratio
- **Large Text** (18sp+): Minimum 3:1 ratio
- **Interactive Elements**: Sufficient contrast with adjacent colors
- **Validation**: No color-only information (use icons + text)

### 8.2 Touch Targets
- **Minimum Size**: 48dp × 48dp
- **Padding Between**: At least 8dp
- **Buttons**: Always >= 48dp
- **Links**: Clear, underlined or colored distinctly

### 8.3 Text & Readability
- **Font Scaling**: Support up to 200% system font size
- **Line Height**: >= 1.5 × font size
- **Line Length**: <= 80 characters for optimal reading
- **Spacing**: Adequate paragraph spacing (16dp minimum)

### 8.4 Dark Mode Support
- **Automatic**: Follow system theme setting
- **Surface Colors**: Invert for dark mode (light background → dark)
- **Text Colors**: Invert for dark mode (dark text → light)
- **Testing**: Validate all screens in both light and dark

### 8.5 Content Descriptions
- All images: content description (non-decorative)
- Icon-only buttons: descriptive text (via contentDescription)
- Complex layouts: semantic grouping with semantics modifier

---

## 9. Responsive Design Patterns

### 9.1 Device Categories
| Screen Size | Min | Typical | Max | Behavior |
|------------|-----|---------|-----|----------|
| **Phone Portrait** | 360dp | 412dp | 600dp | Single column, stacked UI |
| **Phone Landscape** | 600dp | 720dp | 800dp | Two columns, side-by-side |
| **Tablet** | 800dp+ | 1080dp+ | ∞ | Multi-column, spacious layout |

### 9.2 Breakpoints
- **Small** (< 600dp): Phone portrait, stacked layout
- **Medium** (600-800dp): Phone landscape, slight adjustments
- **Large** (800+dp): Tablet, expanded layout

### 9.3 Layout Examples
```kotlin
// Phone Portrait (360dp - 600dp)
Column {
    QzdsMoneyLadder(modifier = Modifier.height(200dp))
    QzdsQuestion(modifier = Modifier.weight(1f))
    QzdsAnswerOptions(modifier = Modifier.height(280dp))
}

// Tablet (800+dp)
Row {
    QzdsMoneyLadder(modifier = Modifier.width(300dp))
    Column(modifier = Modifier.weight(1f)) {
        QzdsQuestion()
        QzdsAnswerOptions()
    }
}
```

---

## 10. Glassmorphism Effects (Haze)

### 10.1 Where to Use Haze
- **Dialogs**: Blur background, frosted glass appearance
- **Bottom Sheets**: Elevated with glass effect
- **Floating Action Buttons**: Subtle blur around button
- **Menu Overlays**: Semi-transparent with blur

### 10.2 Haze Implementation
```kotlin
Box(modifier = Modifier.fillMaxSize()) {
    // Background content
    GameScreen()

    // Blurred overlay
    Box(
        modifier = Modifier
            .fillMaxSize()
            .haze(
                state = hazeState,
                style = HazeStyle(
                    backgroundColor = Color.Black.copy(alpha = 0.32f),
                    blurRadius = 10.dp,
                    noiseFactor = 0.15f
                )
            )
    )

    // Dialog on top of blur
    QzdsDialog()
}
```

### 10.3 Blur Radius Guidelines
- **Light blur**: 5-8dp (subtle separation)
- **Medium blur**: 10-15dp (typical dialogs)
- **Heavy blur**: 20+dp (full screen overlays)

---

## 11. Theme Configuration

### 11.1 Dynamic Color Support
- Compose Material 3 dynamicColor = true
- Theme extracts colors from device wallpaper
- Fallback to Brand Gold if dynamic color unavailable
- No manual color override in production

### 11.2 Dark Mode Support
```kotlin
val lightScheme = lightColorScheme(
    primary = Color(0xFFFFD700),
    secondary = Color(0xFF10B981),
    // ... other colors
)

val darkScheme = darkColorScheme(
    primary = Color(0xFFFFD700).copy(alpha = 0.9f),
    secondary = Color(0xFF10B981).copy(alpha = 0.9f),
    // ... other colors adjusted for dark
)

// Auto-detect system theme
val isDarkMode = isSystemInDarkTheme()
val colorScheme = if (isDarkMode) darkScheme else lightScheme
```

---

## 12. Performance Optimization

### 12.1 Compose Best Practices
- **Recomposition**: Minimize unnecessary recompositions (use remember {})
- **Lambdas**: Avoid creating new lambdas in composition (use remember {})
- **State Hoisting**: Hoist state to prevent child recompositions
- **LazyColumn**: Use for long lists (leaderboard, question history)

### 12.2 Animation Performance
- **Animated Values**: Use animateValueAsState for simple animations
- **Transition**: Use updateTransition for complex multi-value changes
- **VectorPainter**: Cache vector drawables with remember {}

### 12.3 Memory Optimization
- **Image Loading**: Coil 3 with automatic memory management
- **Compose Metrics**: Monitor via Android Studio Layout Inspector
- **Baseline Profile**: Implement baseline profiles for faster app startup

---

## 13. QA & Validation Checklist

Before merging UI changes:
- [ ] All screens render without crashes
- [ ] Responsive on API 26 (Android 8.0) device
- [ ] Responsive on API 36 (Android 15) device
- [ ] Landscape orientation works correctly
- [ ] Dark mode renders without issues
- [ ] Font scaling tested at 200%
- [ ] Touch targets >= 48dp minimum
- [ ] Color contrast ratio >= 4.5:1
- [ ] Animations smooth (60fps target, 55fps minimum)
- [ ] No jank during scrolling or transitions
- [ ] Memory usage < 300MB peak
- [ ] All content descriptions present (accessibility)
- [ ] Links/buttons clearly interactive
- [ ] Loading states visible and clear

---

## 14. Designer & Developer Handoff

### Design Files
- **Status**: All components implemented in Compose (100% UI complete)
- **Design System**: Qzds component library (55+ reusable components)
- **Specifications**: Measurements in dp (design pixels)
- **Colors**: Named color tokens via Theme.kt (not hardcoded hex)

### Code References
- **Theme**: `ui/theme/Theme.kt`, `ui/theme/Color.kt`
- **Components**: `ui/component/Qzds*.kt` (55+ files)
- **Screens**: `ui/launcher/{screen_name}/`
- **Navigation**: `ui/navigation/Navigation.kt`

---

## 15. Future Enhancements

Planned design improvements for Phase 2:
- [ ] Avatar customization (outfit/hat options)
- [ ] Animated background effects
- [ ] Particle effects (celebration animations)
- [ ] Advanced transitions (shared element transitions)
- [ ] Custom fonts (if brand requires)
- [ ] Day/night theme toggle (manual override)

---
description: Generate comprehensive @Preview functions for a Kotlin Composable
auto: false
---

Generate @Preview functions for the specified Jetpack Compose composable.

**Target file**: $ARGUMENTS

## Instructions

1. Read and analyze the target Composable file
2. Load skill context:
   - `.claude/skills/kotlin-composable-preview/SKILL.md`
   - `.claude/skills/kotlin-composable-preview/references/preview-patterns.md`
   - `.claude/skills/kotlin-composable-preview/references/analysis-guide.md`
3. Analyze the Composable:
   - Extract function signature and parameters
   - Identify state classes (data class, sealed class, enum)
   - Check for HazeState or Dialog dependencies
   - Note callback parameters
4. Determine preview strategy:
   - Count required previews based on states
   - Choose pattern (single, multi-state, variant column)
5. Generate @Preview functions:
   - Follow naming convention: `{ComponentName}Preview`, `{ComponentName}{State}Preview`
   - Use `private` modifier
   - Add dark background wrapper when needed
   - Configure HazeState if required
   - Use realistic sample data (Vietnamese text where appropriate)
6. Add missing imports if needed
7. Write previews to the file (append after the main Composable function)

## Output

After generating previews, report:
- Number of previews generated
- States covered
- Any special setup required (Haze, Dialog)

## Usage Examples

```bash
# Generate preview for a simple button
/preview-composable app/src/main/java/com/creative/aiquiz/ui/component/button/QzdsActionButton.kt

# Generate previews for a dialog with states
/preview-composable app/src/main/java/com/creative/aiquiz/ui/component/auth/QzdsAuthDialog.kt

# Generate preview for a game component
/preview-composable app/src/main/java/com/creative/aiquiz/ui/component/game/answer/AnswerOption.kt
```

## Quality Checklist

- [ ] All sealed class/enum states covered
- [ ] Required parameters have realistic values
- [ ] Dark backgrounds for dark-themed components
- [ ] HazeState configured when needed
- [ ] Proper imports added
- [ ] Code compiles successfully

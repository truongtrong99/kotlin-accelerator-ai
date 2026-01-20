---
description: Review Kotlin Jetpack Compose code for architectural patterns, naming conventions, and best practices
auto: false
---

Perform strict code review on Kotlin Composable files.

**Target file**: $ARGUMENTS

## Instructions

1. Read and analyze the target Kotlin Composable file
2. Load skill context:
   - `.claude/skills/kotlin-composable-review/SKILL.md`
   - `.claude/skills/kotlin-composable-review/references/review-checklist.md`
   - `.claude/skills/kotlin-composable-review/references/architectural-patterns.md`
   - `.claude/skills/kotlin-composable-review/references/naming-conventions.md`
3. Apply review checklist systematically
4. Check Route/Screen separation patterns
5. Validate naming conventions (Qzds prefix, file naming)
6. Analyze state management (StateFlow, collectAsStateWithLifecycle)
7. Check for performance issues (recomposition, lambda stability)
8. Generate structured review report
9. Ask user if they want to export the review to a markdown file using the `AskUserQuestion` tool:
   - If yes: Save to `plans/reports/code-review-YYMMDD-HHMM-{filename}.md`
   - If no: Display review inline only

## Output Format

```markdown
## [filename] Code Review

### Summary
[1-2 sentence overview]

### Good Practices
- [List what's done well]

### Issues Found
| Severity | Issue | Line | Fix |
|----------|-------|------|-----|
| CRITICAL/MAJOR/MINOR | Description | Line# | Suggestion |

### Suggestions
- [Improvement recommendations]

### Verdict
[PASS/PASS WITH NOTES/NEEDS WORK]
```

## Usage Examples

```bash
# Review a Route file
/review-composable app/src/main/java/com/creative/aiquiz/ui/launcher/menu/MenuRoute.kt

# Review a Screen file
/review-composable app/src/main/java/com/creative/aiquiz/ui/launcher/game/GameScreen.kt

# Review a component
/review-composable app/src/main/java/com/creative/aiquiz/ui/component/QzdsGameButton.kt
```

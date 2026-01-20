---
description: Strict Kotlin code review for architecture, logic, performance, and security issues
auto: false
---

Perform strict code review on Kotlin code.

**Target**: $ARGUMENTS

## Instructions

1. Read and analyze the target Kotlin file(s)
2. Load skill context:
   - `.claude/skills/strict-kotlin-reviewer/SKILL.md`
   - `.claude/skills/strict-kotlin-reviewer/references/security-checks.md`
   - `.claude/skills/strict-kotlin-reviewer/references/architecture-checks.md`
   - `.claude/skills/strict-kotlin-reviewer/references/logic-checks.md`
   - `.claude/skills/strict-kotlin-reviewer/references/performance-checks.md`
3. Run checks in order: Security → Architecture → Logic → Performance
4. Classify findings by severity: Critical, Major, Minor, Suggestion
5. Generate structured review report

## Output Format

```markdown
## Code Review Report

### Critical Issues (X)
1. [SECURITY] Line X: <issue> → <fix>

### Major Issues (X)
1. [ARCHITECTURE] Line X: <issue> → <fix>
2. [LOGIC] Line X: <issue> → <fix>

### Minor Issues (X)
1. [PERFORMANCE] Line X: <issue> → <fix>

### Suggestions (X)
1. [IMPROVEMENT] Line X: <suggestion>

## Summary
- Total issues: X (Critical: X, Major: X, Minor: X)
- Recommendation: BLOCK_MERGE | NEEDS_REVISION | APPROVED
```

## Post-Review Action

After completing the review, ask the user if they want to export the report:

**Export Prompt**: "Would you like to export this review report?"

**If user accepts:**
- Generate filename: `review-{YYMMDD}-{HHMM}-{filename}.md`
  - Use `date +%y%m%d-%H%M` for timestamp
  - Extract filename from target path (e.g., `GameViewModel` from full path)
- Save to: `plans/reports/` directory
- Confirm save location to user

**If user declines:**
- Acknowledge and end review

## Usage Examples

```bash
# Review a ViewModel
/review-kotlin app/src/main/java/com/creative/aiquiz/ui/launcher/game/GameViewModel.kt

# Review a Repository
/review-kotlin app/src/main/java/com/creative/aiquiz/biz/repo/GameRepository.kt

# Review pasted code (no file path)
/review-kotlin
```

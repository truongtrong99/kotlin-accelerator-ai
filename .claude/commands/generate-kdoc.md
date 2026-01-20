---
description: Write concise KDoc for Kotlin files (classes/functions only)
argument-hint: <file-path>
---

Activate the `kdoc` skill and write KDoc documentation for the specified Kotlin file.

**Target File**: `$ARGUMENTS`

## Instructions

1. Read the target Kotlin file completely
2. Follow the `kdoc` skill rules strictly:
   - Short class/interface summaries (one sentence)
   - Concise function docs (one-liner when possible)
   - NO docs for: variables, properties, private members, obvious getters/setters
   - NO metadata: `@author`, `@version`, `@since`
3. Use Edit tool to add KDoc comments
4. Report summary of what was documented

## Output Format

```
Added KDoc to:
- [ClassName]: [brief reason]
- [functionName()]: [brief reason]

Skipped (no doc needed):
- [list of skipped items]
```

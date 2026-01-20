---
description: Add Timber logs to Kotlin Android file
auto: false
---

Add Timber logging statements to the specified Kotlin file.

**Target**: $ARGUMENTS

## Instructions

1. **Validate Input**
   - If `$ARGUMENTS` empty → Ask: "Please provide a Kotlin file path. Usage: `/timber path/to/File.kt`"
   - If NOT `.kt` file → Reject: "Error: Only Kotlin files accepted. Got: [filename]"
   - If file not found → Reject: "Error: File not found: [path]"

2. **Load Skill Context**
   - Read `.claude/skills/kotlin-timber-logger/SKILL.md`

3. **Analyze Target File**
   - Read the Kotlin file
   - Check for existing `import timber.log.Timber`
   - **Extract TAG**: Derive from class name or file name (without `.kt` extension)
     - If file has a class → use class name (e.g., `GameViewModel` → TAG = `"GameViewModel"`)
     - If file has no class (top-level functions) → use file name (e.g., `Utils.kt` → TAG = `"Utils"`)
   - Identify logging points:
     - Function entry/exit
     - Suspend functions
     - Try-catch blocks
     - Conditionals (if/when)
     - StateFlow updates
     - Callbacks

4. **Add Timber Import** (if missing)
   ```kotlin
   import timber.log.Timber
   ```

5. **Add TAG Constant** (inside class or as top-level)
   - For classes:
     ```kotlin
     companion object {
         private const val TAG = "ClassName"
     }
     ```
   - For top-level files:
     ```kotlin
     private const val TAG = "FileName"
     ```
   - If companion object already exists, add TAG inside it

6. **Insert Log Statements with TAG**
   - Use `Timber.tag(TAG).d()` pattern for all logs
   - `Timber.tag(TAG).d()` for function flow, state changes
   - `Timber.tag(TAG).w()` for warnings, edge cases
   - `Timber.tag(TAG).e(exception, "msg")` for caught exceptions

7. **Report Changes**
   ```
   Timber Logging Added: [filename.kt]
   TAG: "[ClassName/FileName]"

   Added [N] logs:
   - [X] Timber.tag(TAG).d()
   - [X] Timber.tag(TAG).w()
   - [X] Timber.tag(TAG).e()

   Instrumented areas:
   - [function names]
   - [try-catch blocks]
   - [state transitions]

   Import added: Yes/No
   TAG constant added: Yes/No (location: companion object / top-level)
   ```

## Log Level Guide

| Scenario | Level |
|----------|-------|
| Function entry/exit | `d` |
| State transitions | `d` |
| Milestones | `i` |
| Edge cases, warnings | `w` |
| Caught exceptions | `e` |

## Tag Pattern Examples

```kotlin
// Class-based TAG (inside companion object)
class GameViewModel : ViewModel() {
    companion object {
        private const val TAG = "GameViewModel"
    }

    fun loadGame() {
        Timber.tag(TAG).d("loadGame() called")
    }
}

// Top-level file TAG
private const val TAG = "NetworkUtils"

fun fetchData() {
    Timber.tag(TAG).d("fetchData() called")
}
```

## Safety

**NEVER log**: passwords, tokens, API keys, PII, large objects

## Usage

```bash
# Add logs to a ViewModel
/timber app/src/main/java/com/creative/aiquiz/ui/viewmodel/GameViewModel.kt

# Add logs to a Worker
/timber app/src/main/java/com/creative/aiquiz/biz/notification/DailyQuizWorker.kt
```

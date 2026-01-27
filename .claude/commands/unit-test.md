---
description: Generate or improve Kotlin unit tests for the specified business logic file
argument-hint: [module|file-path] (e.g., domain, feature/game, path/to/MyClass.kt)
auto: false
---

Use the `unit-test-agent` subagent to write comprehensive Kotlin unit tests.

**Target**: $ARGUMENTS

## Workflow

### Step 1: Determine Scope

**If no argument provided:**
- Use `AskUserQuestion` to ask what to test (file path or module name)

**If argument is a module name** (e.g., `domain`, `feature/game`, `core`, `data`, `app`):
1. Find all Kotlin source files in `{module}/src/main/kotlin/` (exclude interfaces, sealed classes, data classes with no logic)
2. Find all existing test files in `{module}/src/test/kotlin/`
3. Compare and identify **untested files** (source files without corresponding `*Test.kt`)
4. Report to user: "Found [X] testable files, [Y] have tests, [Z] need tests"
5. List untested files and ask user to confirm before generating
6. For each untested file, invoke `unit-test-agent` subagent to generate tests

**If argument is a file path:**
1. Read the source file to understand its structure
2. Invoke `unit-test-agent` subagent to generate tests for that file

### Step 2: Generate Tests

Invoke `unit-test-agent` subagent with Task tool:
```
Task(
  subagent_type="unit-test-agent",
  prompt="Generate comprehensive unit tests for [target file path].

  Context:
  - Project: Android Kotlin with multi-module architecture
  - Test stack: JUnit4, MockK, Turbine, kotlinx-coroutines-test
  - Naming: functionName_whenCondition_thenExpectedResult (backtick style)
  - Coverage: happy path, edge cases, error handling
  - Patterns: AAA (Arrange-Act-Assert), relaxed mocks, turbineScope for flows

  Test file location: {module}/src/test/kotlin/{package}/{ClassName}Test.kt"
)
```

### Step 3: Verify Tests

After generating tests:
1. Run `./gradlew testDebugUnitTest --tests "*.{TestClassName}"` to verify
2. If tests fail, fix and re-run (max 3 iterations)
3. Report summary: "[N] tests generated, [M] passing"

## Valid Modules

| Module | Description | Test Path |
|--------|-------------|-----------|
| `app` | Main application | `app/src/test/kotlin/` |
| `core` | Core utilities | `core/src/test/kotlin/` |
| `data` | Data layer | `data/src/test/kotlin/` |
| `domain` | Domain layer (use cases) | `domain/src/test/kotlin/` |
| `feature/game` | Game feature | `feature/game/src/test/kotlin/` |
| `feature/menu` | Menu feature | `feature/menu/src/test/kotlin/` |
| `feature/settings` | Settings feature | `feature/settings/src/test/kotlin/` |
| `secrets` | Secret management | `secrets/src/test/kotlin/` |

## Usage Examples

```bash
# Generate tests for entire module (scans for untested files)
/unit-test domain
/unit-test feature/game

# Generate tests for specific file
/unit-test domain/src/main/kotlin/com/creative/aiquiz/domain/usecase/MyUseCase.kt
```

## Important

- **Business logic focus**: Managers, Repositories, UseCases, Services, Helpers
- **Skip**: Pure data classes, interfaces, sealed classes without logic, UI components
- **Max 5 files per run**: If more than 5 untested files, ask user to prioritize

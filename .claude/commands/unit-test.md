---
description: Generate or improve Kotlin unit tests for the specified business logic file
auto: false
---

Generate comprehensive Kotlin unit tests for the specified source file.

**Target file**: $ARGUMENTS

## Instructions

1. Read and analyze the source file
2. Identify class dependencies and testable units
3. Check for existing test file at mirror path in `app/src/test/`
4. If exists: add missing tests for untested scenarios
5. If not exists: create new test file with full coverage
6. Follow project test patterns:
   - JUnit 4 annotations (@Test, @Before, @After)
   - MockK for mocking (relaxed = true, coEvery/coVerify)
   - Turbine for Flow testing (.test { awaitItem() })
   - runTest { } for coroutines
   - Backtick descriptive test names
   - AAA pattern (Arrange, Act, Assert)
7. Cover: happy path, edge cases, error handling
8. Run + fix loop (max 3 iterations):
   - Run: `./gradlew test --tests "*{TestClassName}*"`
   - If fails: analyze error, fix test, re-run
   - Repeat until pass or max iterations reached

## Scope

**Business logic only** - Focus on `biz/` layer files:
- Managers, Repositories, Helpers, Services, Utilities

## Test File Location

```
Source: app/src/main/java/com/creative/aiquiz/{path}/{Class}.kt
Test:   app/src/test/java/com/creative/aiquiz/{path}/{Class}Test.kt
```

## Usage Examples

```bash
# Generate tests for a Manager
/unit-test app/src/main/java/com/creative/aiquiz/biz/repo/game/GameManagerImpl.kt

# Generate tests for a Repository
/unit-test app/src/main/java/com/creative/aiquiz/biz/repo/remote/RemoteDataRepositoryImpl.kt

# Generate tests for a Service
/unit-test app/src/main/java/com/creative/aiquiz/biz/service/sync/SyncManagerImpl.kt
```

---
name: gametest-report
description: Run Fabric game tests for the AllayFollowAlways mod and produce a version-to-error mapping table. Use this skill whenever the user wants to run game tests, check test results across Minecraft versions, or asks for a test report. Trigger on phrases like "/gametest-report", "run game tests", "test all versions", "which versions fail", "test report".
---

# Game Test Report

Runs Fabric game tests for each Minecraft version supported by the AllayFollowAlways mod and presents a clean table mapping each version to its test result and any errors.

## Usage

The user may specify versions as arguments:
- `/gametest-report` — run all versions
- `/gametest-report 1.21.11` — run a single version
- `/gametest-report 1.20.1 1.21 1.21.11` — run specific versions

## How to execute

Run the following bash command, substituting the versions as needed. If no versions are specified, use ALL_VERSIONS.

```bash
ALL_VERSIONS="1.19 1.19.1 1.19.2 1.19.3 1.19.4 1.20 1.20.1 1.20.2 1.20.3 1.20.4 1.20.5 1.20.6 1.21 1.21.1 1.21.2 1.21.3 1.21.4 1.21.5 1.21.6 1.21.7 1.21.8 1.21.9 1.21.10 1.21.11 26.1 26.1.1 26.1.2 26.2 26.3"
VERSIONS="${ARGS:-$ALL_VERSIONS}"

for v in $VERSIONS; do
  output=$(powershell.exe -Command "cd C:\dev\projects\AllayFollowAlways; .\gradlew.bat :${v}:runGameTest --console=plain" 2>&1 | sed 's/\x1b\[[0-9;]*m//g')

  if echo "$output" | grep -q "compileGametestJava FAILED\|compileJava FAILED"; then
    error=$(echo "$output" | grep "error:" | head -1 | sed 's/.*error: //')
    echo "BUILD|${v}|-|${error}"
  elif echo "$output" | grep -q "BUILD SUCCESSFUL"; then
    # Gradle only reports success when all game tests passed
    # (do not rely on "GAME TESTS COMPLETE", which is also printed when tests failed)
    echo "PASS|${v}|0|"
  else
    fails=$(echo "$output" | grep -oP '\d+ required tests failed' | grep -oP '^\d+')
    errors=$(echo "$output" | grep "ERROR.*failed" | sed 's/.*! //; s/ on tick.*//' | sort -u | tr '\n' '; ' | sed 's/; $//')
    echo "FAIL|${v}|${fails:-?}|${errors}"
  fi
done
```

Run this as a single bash command (combine into one invocation). Set timeout to 600000ms since each version takes ~15-30 seconds.

## Presenting results

Parse the pipe-delimited output lines and present as a markdown table:

```
| Version | Result | Fails | Errors |
|---------|--------|-------|--------|
```

Sort by version naturally. Use the Result column values: PASS, FAIL, BUILD.

After the table, add a brief summary: how many passed, failed, had build errors.

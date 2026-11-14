---
name: gen-all-sources
description: Generate decompiled Minecraft sources for all 29 supported versions (1.19 through 26.3) into build/mc-sources-all/{version}/. Use this skill when the user wants to generate, decompile, or extract MC sources for all versions, compare APIs across versions, or needs to look up method signatures across multiple Minecraft versions. Trigger on "/gen-all-sources", "generate all sources", "decompile all versions", "get MC sources for all versions".
---

# Generate All MC Sources

Generates decompiled Minecraft sources for all 29 supported versions and extracts them into `build/mc-sources-all/{version}/`.

## How to execute

Before running, check if `build/mc-sources-all/` already has version directories with `.java` files. If some versions already exist, ask the user:
1. Whether to rebuild all versions from scratch, or skip versions that already have sources
2. If skipping, the script will automatically skip versions whose directories already contain `.java` files

Run this bash command with a 600000ms timeout:

```bash
for v in 1.19 1.19.1 1.19.2 1.19.3 1.19.4 1.20 1.20.1 1.20.2 1.20.3 1.20.4 1.20.5 1.20.6 1.21 1.21.1 1.21.2 1.21.3 1.21.4 1.21.5 1.21.6 1.21.7 1.21.8 1.21.9 1.21.10 1.21.11 26.1 26.1.1 26.1.2 26.2 26.3; do
  destdir="/mnt/c/dev/projects/AllayFollowAlways/build/mc-sources-all/$v"

  # Skip if already extracted and SKIP_EXISTING is set
  if [ "${SKIP_EXISTING:-0}" = "1" ] && [ -n "$(find "$destdir" -name '*.java' 2>/dev/null | head -1)" ]; then
    echo "=== $v === SKIPPED (already exists)"
    continue
  fi

  echo "=== $v ==="
  powershell.exe -Command "cd 'C:\dev\projects\AllayFollowAlways'; .\gradlew.bat :${v}:genSources --console=plain" 2>&1 | grep -E "BUILD|FAIL|error" || true

  mkdir -p "$destdir"

  # Sources jars are in .gradle/loom-cache/minecraftMaven, not in versions/$v/build
  # Match the version directory exactly (1.19 must not match 1.19.4) and skip yarn mapped jars:
  # - obfuscated versions (<26.1): <hash>/<version>-loom.mappings.*/
  # - unobfuscated versions (26.1+): <hash>/<version>/
  # If several jars match (different cache hashes), take the newest
  cache="/mnt/c/dev/projects/AllayFollowAlways/.gradle/loom-cache/minecraftMaven/net/minecraft"
  jar=$(ls -t "$cache"/*/"$v"-loom.mappings.*/*-sources.jar "$cache"/*/"$v"/*-sources.jar 2>/dev/null | head -1)
  if [ -z "$jar" ]; then
    jar=$(find "/mnt/c/dev/projects/AllayFollowAlways/versions/$v/build" -name "*sources*.jar" 2>/dev/null | head -1)
  fi

  if [ -n "$jar" ]; then
    python3 -c "import zipfile; zipfile.ZipFile('$jar').extractall('$destdir')"
    count=$(find "$destdir" -name "*.java" 2>/dev/null | wc -l)
    echo "Extracted $count java files to $destdir"
  else
    echo "No sources jar found for $v"
  fi
done
```

## Output

Sources are extracted to `build/mc-sources-all/{version}/` with the standard Java package structure (e.g., `net/minecraft/server/world/ServerWorld.java`).

After generation, you can search across versions with grep:
```bash
grep -r "shouldTick" build/mc-sources-all/*/net/minecraft/server/world/ServerWorld.java
```

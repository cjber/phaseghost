# AGENTS.md

Phase Ghost is a Fabric mod for Minecraft 1.21.1 (Java 21). A wandering ghost passes through blocks and plays harmless mischief driven by four moods.

## Commands

```sh
./gradlew spotlessApply          # format Java sources
./gradlew spotlessCheck build    # fast gate: format, compile with -Xlint:all -Werror, unit tests, jar in build/libs
./gradlew runGametest            # server game tests (headless)
./gradlew runClient              # the game with the mod loaded
```

Run Gradle through `/home/cjber/.cache/agent-scratch/peon-builds/gradle-slot` on the shared build machine.

## Conventions

- Common code (`src/main`) never imports client classes; client-only code lives in `src/client`.
- Mob behaviour lives in small goals under `entity/goal/`, mood rules in `mood/`, harmless pranks in `mischief/`.
- Keep carver and prank logic free of client classes so game tests cover it.
- Every user-facing change adds a bullet under `## [Unreleased]` in CHANGELOG.md.

## Standards

- `repo-standards`: the RS-* requirements every cjber repo meets; its `audit.py` checks this repo.

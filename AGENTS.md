# AGENTS.md

Phase Ghost is a Fabric mod for Minecraft 1.21.1 (Java 21) that adds a ghost mob which passes through blocks and plays harmless pranks driven by four moods. It answers https://peon.gg/requests/30.

## Commands

```sh
./gradlew spotlessApply          # format Java sources
./gradlew spotlessCheck build    # fast gate: format, -Xlint:all -Werror compile, unit tests, jar in build/libs
./gradlew runGametest            # headless server game tests
./gradlew runClient              # the game with the mod loaded
```

Gradle needs a Java 25 or newer runtime for Fabric Loom, while the mod compiles for Java 21. On the shared build machine run Gradle through the `gradle-slot` wrapper.

## Release

Set `version` in `gradle.properties`, move the `## [Unreleased]` notes under a dated `## [x.y.z]` heading in `CHANGELOG.md`, merge, then push a signed tag: `git tag -s vx.y.z -m vx.y.z && git push origin vx.y.z`. `release.yml` checks the tag matches the version, runs the gate, and publishes the GitHub release and CurseForge file with the pinned `mc-publish` action. Before the first release, replace the TODO `curseforge-id` in `.github/workflows/release.yml` with the CurseForge project id and set the `CURSEFORGE_TOKEN` repository secret. The CurseForge description is `docs/curseforge.md`.

## Conventions

- Common code (`src/main`) never imports client classes; client-only code lives in `src/client`.
- Mob behaviour lives in small goals under `entity/goal/`, mood rules in `entity/`, harmless pranks in `mischief/`.
- Keep entity and prank logic free of client classes so game tests cover it.
- Every user-facing change adds a bullet under `## [Unreleased]` in CHANGELOG.md.
- Player-facing text has no em or en dashes.

## Standards

- `repo-standards`: the RS-* requirements every cjber repo meets; its `audit.py` checks this repo.

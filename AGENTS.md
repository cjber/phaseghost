# AGENTS.md

Phase Ghost is a Fabric mod for Minecraft 1.21.1 (Java 21) that adds a ghost mob which passes through blocks and plays harmless pranks driven by four moods. It answers https://peon.gg/requests/30.

## Commands

```sh
./gradlew spotlessApply              # format Java sources
./gradlew spotlessCheck build        # fast gate: format, -Xlint:all -Werror compile, unit tests and jar
./gradlew runGametest                # headless server game tests
./gradlew build runGametest          # full local gate
./gradlew runClient                  # launch the game with the mod
./scripts/capture.sh                 # rebuild docs/screenshots on Xvfb from a fixed-seed world
```

Gradle needs a Java 25 or newer runtime for Fabric Loom, while the mod compiles for Java 21. On the shared build machine run one Gradle command at a time through `nice`.

`scripts/capture.sh` uses Xvfb and a repo-local `run/` directory. It removes `run/saves/phaseghost-demo` first and writes the PNGs into `docs/screenshots/`.

## Release

Set `version` in `gradle.properties`, move the `## [Unreleased]` notes under a dated `## [x.y.z]` heading in `CHANGELOG.md`, merge to `main`, then push a signed tag: `git tag -s vx.y.z -m vx.y.z && git push origin vx.y.z`. `release.yml` checks the tag against `gradle.properties` and `fabric.mod.json`, runs the gate, publishes the GitHub release with the jar and changelog notes, and publishes to CurseForge when `CURSEFORGE_TOKEN` is set. The CurseForge description is `docs/store.md`.

## Conventions

- Common code (`src/main`) never imports client classes; client-only code lives in `src/client`.
- Mob behaviour lives in small goals under `entity/goal/`, mood rules in `entity/`, harmless pranks in `mischief/`.
- Pure rules (`MoodTable`, `GhostEmotion`, config parsing) stay free of loader and game types and have JUnit tests in `src/test`.
- Keep entity and prank logic free of client classes so game tests cover it.
- Every tunable value lives in `config/phaseghost.json` with a default; the mod works with no config file present.
- Every user-facing change adds a bullet under `## [Unreleased]` in CHANGELOG.md.
- Player-facing text has no em or en dashes. In-game text lives in `assets/phaseghost/lang/en_us.json`.

## Standards

- `repo-standards`: the RS-* requirements every cjber repo meets; `audit.py` checks this repo. Settings RS-15 to RS-18 are managed outside the repo.
- `game-mod`: the MOD-* requirements every cjber game mod meets.
- `minecraft-mod`: Fabric commands, tests, capture, CI and release layout.

## Waivers

None.

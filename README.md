# Phase Ghost

[![CI](https://github.com/cjber/phaseghost/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/phaseghost/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/phaseghost)](https://github.com/cjber/phaseghost/releases)

Phase Ghost is a Fabric mod for Minecraft 1.21.1 that adds a floating ghost mob which passes straight through blocks and plays harmless mischief driven by four moods.

![Phase Ghost in game](docs/screenshots/ghost-in-game.png)

## What it does

- **Phases through blocks**: the Ghost ignores block collisions and never suffocates inside walls, floors or closed doors. It also ignores drowning, fire, freezing and other environmental damage.
- **Four moods**: Playful, Curious, Shy and Grumpy each change how it moves and what it does.
- **Harmless mischief**: rings bells, toggles wooden doors, trapdoors and fence gates, snuffs out campfires and candles, and closes open doors and gates. It never damages players, mobs or blocks.
- **Mood changes**: feed it glow berries, sweet berries, cookies or amethyst shards to make it Playful; stare at it to make it Shy; hit it to make it Grumpy. It also changes mood on its own, with nights favoring Playful and Grumpy.
- **Findable in survival**: rare nightly Overworld spawns, a Ghost Spawn Egg in the Spawn Eggs creative tab, and `/summon phaseghost:ghost`.

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.20.1 or newer
- Fabric API 0.116.19+1.21.1 or newer
- Java 21

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft 1.21.1.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the Phase Ghost jar from the releases page into your `mods` folder.
3. Launch the game with the Fabric profile.

## Quick start

Spawn a Ghost with `/summon phaseghost:ghost` or the Ghost Spawn Egg, then try:

- Right-click it with a glow berry, sweet berry, cookie or amethyst shard to cheer it up.
- Watch it drift through a nearby stone wall.
- Stand still and look straight at it to make it shy.
- Hit it once to see its grumpy side.

See [docs/curseforge.md](docs/curseforge.md) for the store description.

## Development

```sh
./gradlew spotlessApply          # format sources
./gradlew spotlessCheck build    # format check, compile with -Xlint:all -Werror, unit tests and jar
./gradlew runGametest            # headless server game tests
./gradlew runClient              # launch the game with the mod
```

Gradle itself needs a Java 25 or newer runtime for Fabric Loom; the mod targets Java 21.

The game tests in `src/gametest` cover block phasing, mood triggers and NBT persistence, playful and grumpy pranks, shy hiding inside walls, curious following through walls, and registration. CI runs the build and `runGametest` on every push and ready pull request.

## Contributing and security

Read [CONTRIBUTING.md](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) and report security issues as described in [SECURITY.md](https://github.com/cjber/.github/blob/main/SECURITY.md).

## License

MIT. See [LICENSE](LICENSE).

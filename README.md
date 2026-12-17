<p align="center"><img src="media/icon-400.png" width="128" height="128" alt="Phase Ghost icon"></p>

# Phase Ghost

[![CI](https://github.com/cjber/phaseghost/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/phaseghost/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/phaseghost)](https://github.com/cjber/phaseghost/releases)

Phase Ghost adds a floating ghost mob to Fabric for Minecraft 1.21.1. It drifts through walls, floors and doors, and it plays harmless pranks that change with its mood.

![A playful Ghost beside a stone wall with hearts above its head](docs/screenshots/ghost-phases-blocks.png)

A playful Ghost beside a stone wall with hearts above its head.

## Install

You need:

- Minecraft 1.21.1
- Fabric Loader 0.20.1 or newer
- Fabric API 0.116.19+1.21.1 or newer
- Java 21

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft 1.21.1.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the Phase Ghost jar from the releases page into your `mods` folder.
3. Launch the game with the Fabric profile.

Install Phase Ghost on both the client and the server. Moods, pranks, spawning and config run on the server, and the client draws the Ghost and its mood particles.

## Quick start

Spawn a Ghost with `/summon phaseghost:ghost` or the Ghost Spawn Egg, then try:

- Right-click it with glow berries, sweet berries, a cookie or an amethyst shard to make it Playful. Do it three times to make it your friend.
- Stand still and look straight at it for a second to make it Shy.
- Hit it once to see its Grumpy side.
- Watch it drift through a nearby stone wall.
- Leave it near a bell, a lever or a wooden door and see what it does.

## What it does

### Phasing and survival

The Ghost ignores block collisions, so it moves through walls, floors and closed doors without breaking them. It never suffocates in a wall and ignores drowning, fire, freezing, lava and other environmental damage. Players can still hit it.

### Four moods

Each mood changes how the Ghost moves and what pranks it plays. Small particles above its head show the current mood.

| Mood | Particles | Movement | Pranks |
|---|---|---|---|
| Playful | Hearts | Orbits nearby players and mobs | Rings bells, plays note blocks, turns items in item frames, toggles wooden doors, trapdoors and fence gates, and flips levers |
| Curious | Sparkles | Follows nearby players, villagers and animals | None |
| Shy | Cloud puffs | Backs away and hides inside a nearby solid block | None |
| Grumpy | Angry marks | Keeps its distance and sulks | Snuffs campfires, soul campfires, candles and candle cakes, and closes open wooden doors, trapdoors and fence gates |

Pranks never damage blocks, players or mobs. Doors, trapdoors, fence gates, levers, item frames and lights can be changed back by hand. Ghosts play no pranks while the `mobGriefing` game rule is off or `pranksEnabled` is `false` in the config.

### Changing its mood

- Feeding it glow berries, sweet berries, a cookie or an amethyst shard makes it Playful for a while.
- Staring at it for a second makes it Shy.
- Hitting it makes it Grumpy.
- Left alone, it changes mood on its own. Days favour Curious and Shy, and nights favour Playful and Grumpy.

### Befriending a Ghost

Feed a Ghost treats three times (the count is configurable) and the action bar tells you it is your friend. A friend:

- follows you across the world and comes to you from up to 64 blocks away;
- only ever feels Playful or Curious, and never hides from you or sulks at you;
- makes hostile mobs within 12 blocks glow, even through walls, so you see them coming;
- cannot be hurt by you, though other players can still hit it, and never despawns.

The bond is saved with the Ghost. Feeding other players' friends only changes their mood.

### Advancements

- A Familiar Spirit: feed a Ghost a treat.
- Ruffled: hit a Ghost and see its Grumpy side.

### Finding a Ghost

Ghosts spawn rarely in the Overworld at night in dark places. They also haunt ancient cities, mineshafts, woodland mansions, strongholds and trial chambers, where they can appear in the dark at any hour. You can also use the Ghost Spawn Egg from the Spawn Eggs creative tab or run `/summon phaseghost:ghost`. A killed Ghost drops a phantom membrane.

### Configure

The mod writes `config/phaseghost.json` on first start and works with the defaults. Edit the file on the server or in your singleplayer world, then restart the game or server.

| Field | Default | Meaning |
|---|---|---|
| `naturalSpawns` | `true` | Whether Ghosts spawn naturally in Overworld biomes |
| `spawnWeight` | `8` | Biome spawn weight from 0 to 100; 0 turns natural spawns off |
| `prankRadius` | `4` | Horizontal radius in blocks searched for prank targets, from 1 to 8 |
| `prankIntervalTicks` | `70` | Ticks between prank attempts, from 10 to 600 |
| `minMoodTicks` | `400` | Shortest mood duration in ticks, from 40 to 24000 |
| `maxMoodTicks` | `800` | Longest mood duration in ticks, from 40 to 24000 |
| `pranksEnabled` | `true` | Set to `false` to stop every prank |
| `hauntedStructures` | `true` | Whether Ghosts can spawn by day inside the haunted structures |
| `treatsToBefriend` | `3` | Treats needed to befriend a Ghost, from 1 to 20 |
| `warnRadius` | `12` | Blocks around a friend in which hostile mobs glow, from 0 to 32; 0 turns warnings off |

Out-of-range values are clamped. If the file cannot be read, the mod logs a warning and uses the defaults.

## Screenshots

![A friendly Ghost with a zombie glowing behind a stone brick wall](docs/screenshots/ghost-friend-warns.png)

A friendly Ghost makes a zombie behind a wall glow, so the player sees it coming.

![A playful Ghost flips a floor lever](docs/screenshots/ghost-playful-lever.png)

A playful Ghost flips a floor lever.

![A grumpy Ghost snuffs a soul campfire and a candle cake](docs/screenshots/ghost-grumpy-lights.png)

A grumpy Ghost snuffs a soul campfire and a candle cake, leaving smoke behind.

![A shy Ghost against a stone wall](docs/screenshots/ghost-shy-hides.png)

A shy Ghost against a stone wall with cloud puffs beside it.

![A curious Ghost follows a villager across the grass](docs/screenshots/ghost-curious-follows.png)

A curious Ghost follows a villager across the grass, with sparkles above its head.

![The A Familiar Spirit advancement toast after feeding a Ghost](docs/screenshots/ghost-advancement.png)

The A Familiar Spirit advancement toast after feeding a Ghost.

## Compatibility

Phase Ghost runs on Minecraft 1.21.1 with Fabric Loader 0.20.1 or newer and Fabric API. Singleplayer and multiplayer servers are supported when the mod is installed on both sides. The mod adds one mob and a spawn egg; removing it leaves worlds loadable, though existing Ghosts are removed.

For modpack makers and other mods, datapack tags control what Ghosts do:

- Block tags `phaseghost:ghost_openables`, `ghost_levers`, `ghost_bells`, `ghost_note_blocks` and `ghost_snuffables` list the blocks Ghosts play with. A block needs its usual `open`, `powered` or `lit` property to take part.
- `phaseghost:ghost_off_limits` lists blocks Ghosts never touch.
- The entity type tag `phaseghost:ghost_ignores` lists mobs Ghosts never follow or warn about.
- The structure tag `phaseghost:haunted` lists the structures Ghosts haunt.

## Development

Gradle needs a Java 25 or newer runtime for Fabric Loom. The mod compiles for Java 21.

```sh
./gradlew spotlessApply          # format sources
./gradlew spotlessCheck build    # format check, compile with -Xlint:all -Werror, unit tests and jar
./gradlew runGametest            # headless server game tests
./gradlew runClient              # launch the game with the mod
./scripts/capture.sh             # rebuild docs/screenshots on Xvfb with a fixed seed
```

The unit tests in `src/test` cover config parsing and clamping, the mood table, the spawn rule and English localisation keys. The game tests in `src/gametest` cover block phasing, environmental damage, every mood, treat feeding, befriending and warnings, stare triggers, mood expiry, natural spawn rules, pranks, tags, the `mobGriefing` rule, the prank radius, loot, advancements and registration. CI runs the build and game tests on every push and ready pull request.

## Contributing and security

Read [CONTRIBUTING.md](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) and report security issues as described in [SECURITY.md](https://github.com/cjber/.github/blob/main/SECURITY.md).

## License

MIT. See [LICENSE](LICENSE).

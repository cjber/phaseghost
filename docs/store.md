# Phase Ghost

Phase Ghost adds a floating ghost mob to Minecraft 1.21.1 on Fabric. It drifts through walls, floors and closed doors, and it plays harmless pranks that change with its mood.

## What it does

The Ghost ignores block collisions. It can pass through solid walls, fly through the ground and slip into a sealed room without breaking anything. It never attacks, never breaks blocks and never hurts players or mobs. It also cannot drown, burn, freeze, suffocate or take lava damage. Players can still hit it.

The Ghost has four moods, and its mood changes what it does:

- Playful: follows players and mobs, circles them, rings bells, plays note blocks, turns items in item frames, toggles wooden doors, trapdoors and fence gates, and flips levers.
- Curious: trails nearby players, villagers and animals, keeping a short distance and bobbing its head as it watches them.
- Shy: backs away from anyone close, then drifts into a nearby solid block to hide inside the wall. It comes out when the coast is clear.
- Grumpy: sulks at a distance, snuffs out campfires, soul campfires, candles and candle cakes, closes open wooden doors, trapdoors and fence gates, and makes low spooky noises.

Small particles above its head show its current mood: hearts for Playful, sparkles for Curious, cloud puffs for Shy and angry marks for Grumpy.

Pranks never damage blocks, players or mobs. Doors, trapdoors, fence gates, levers, item frames and lights can be changed back by hand. Ghosts play no pranks while the `mobGriefing` game rule is off or `pranksEnabled` is `false` in the config.

## Changing its mood

- Right-click the Ghost with a glow berry, sweet berry, cookie or amethyst shard to cheer it up. It becomes Playful for a while.
- Stare straight at the Ghost for a second and it becomes Shy.
- Hit it and it becomes Grumpy.
- Left alone, it switches moods every so often. Days favour Curious and Shy; nights favour Playful and Grumpy.

## Befriending a Ghost

Feed a Ghost treats three times (configurable) and it becomes your friend. A friend follows you across the world, only feels Playful or Curious, never despawns, cannot be hurt by you, and makes hostile mobs within 12 blocks glow, even through walls. Other players can still hit it.

## Advancements and drops

- A Familiar Spirit: feed a Ghost a treat.
- Ruffled: hit a Ghost and see its Grumpy side.
- A killed Ghost drops a phantom membrane.

## Finding a Ghost

Ghosts spawn rarely in the Overworld at night in dark places. They also haunt ancient cities, mineshafts, woodland mansions, strongholds and trial chambers, where they can appear in the dark at any hour. You can also use a Ghost Spawn Egg from the Spawn Eggs creative tab, or run `/summon phaseghost:ghost`.

## Configure

The mod writes `config/phaseghost.json` on first start and works without editing it. Restart the game or server after editing.

- `naturalSpawns`: whether Ghosts spawn naturally in Overworld biomes. Default `true`.
- `spawnWeight`: biome spawn weight from 0 to 100. Default `8`. Zero turns natural spawns off.
- `prankRadius`: horizontal radius in blocks searched for prank targets, from 1 to 8. Default `4`.
- `prankIntervalTicks`: ticks between prank attempts, from 10 to 600. Default `70`.
- `minMoodTicks` and `maxMoodTicks`: mood duration range in ticks, from 40 to 24000. Defaults `400` and `800`.
- `pranksEnabled`: set to `false` to stop every prank. Default `true`.
- `hauntedStructures`: whether Ghosts can spawn by day inside the haunted structures. Default `true`.
- `treatsToBefriend`: treats needed to befriend a Ghost, from 1 to 20. Default `3`.
- `warnRadius`: blocks around a friend in which hostile mobs glow, from 0 to 32. Default `12`. Zero turns warnings off.

Datapacks can edit the tags `phaseghost:ghost_openables`, `ghost_levers`, `ghost_bells`, `ghost_note_blocks`, `ghost_snuffables`, `ghost_off_limits`, `ghost_ignores` and `haunted` to change what Ghosts touch, notice and haunt.

Out-of-range values are clamped. If the file cannot be read, the mod logs a warning and uses the defaults.

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.20.1 or newer
- Fabric API 0.116.19+1.21.1 or newer
- Java 21

Install Phase Ghost on both the client and the server. Singleplayer and multiplayer servers are supported. The mod adds one mob and a spawn egg; removing it leaves worlds loadable, though existing Ghosts are removed.

## Screenshots

![A friendly Ghost with a zombie glowing behind a stone brick wall](screenshots/ghost-friend-warns.png)

A friendly Ghost makes a zombie behind a wall glow, so the player sees it coming.

![A playful Ghost beside a stone wall with hearts above its head](screenshots/ghost-phases-blocks.png)

A playful Ghost beside a stone wall with hearts above its head.

![A playful Ghost flips a floor lever](screenshots/ghost-playful-lever.png)

A playful Ghost flips a floor lever.

![A grumpy Ghost snuffs a soul campfire and a candle cake](screenshots/ghost-grumpy-lights.png)

A grumpy Ghost snuffs a soul campfire and a candle cake, leaving smoke behind.

![A shy Ghost against a stone wall](screenshots/ghost-shy-hides.png)

A shy Ghost against a stone wall with cloud puffs beside it.

![A curious Ghost follows a villager across the grass](screenshots/ghost-curious-follows.png)

A curious Ghost follows a villager across the grass, with sparkles above its head.

![The A Familiar Spirit advancement toast after feeding a Ghost](screenshots/ghost-advancement.png)

The A Familiar Spirit advancement toast after feeding a Ghost.

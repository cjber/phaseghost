# Phase Ghost

Phase Ghost adds a floating ghost mob to Minecraft 1.21.1 on Fabric. It drifts through walls, floors and closed doors, and it plays harmless pranks that change with its mood.

## What it does

The Ghost ignores block collisions. It can pass through solid walls, fly through the ground and slip into a sealed room without breaking anything. It never attacks, never breaks blocks and never hurts players or mobs. It also cannot drown, burn, freeze, suffocate or take lava damage. Players can still hit it.

The Ghost has four moods, and its mood changes what it does:

- Playful: follows players and mobs, circles them, rings bells, toggles wooden doors, trapdoors and fence gates, and flips levers.
- Curious: trails nearby players, villagers and animals, keeping a short distance and bobbing its head as it watches them.
- Shy: backs away from anyone close, then drifts into a nearby solid block to hide inside the wall. It comes out when the coast is clear.
- Grumpy: sulks at a distance, snuffs out campfires, soul campfires, candles and candle cakes, closes open wooden doors, trapdoors and fence gates, and makes low spooky noises.

Small particles above its head show its current mood: hearts for Playful, sparkles for Curious, cloud puffs for Shy and angry marks for Grumpy.

Pranks never damage blocks, players or mobs. Doors, trapdoors, fence gates, levers and lights can be changed back by hand.

## Changing its mood

- Right-click the Ghost with a glow berry, sweet berry, cookie or amethyst shard to cheer it up. It becomes Playful for a while.
- Stare straight at the Ghost for a second and it becomes Shy.
- Hit it and it becomes Grumpy.
- Left alone, it switches moods every so often. Days favour Curious and Shy; nights favour Playful and Grumpy.

## Advancements and drops

- A Familiar Spirit: feed a Ghost a treat.
- Ruffled: hit a Ghost and see its Grumpy side.
- A killed Ghost drops a phantom membrane.

## Finding a Ghost

Ghosts spawn rarely in the Overworld at night in dark places. You can also use a Ghost Spawn Egg from the Spawn Eggs creative tab, or run `/summon phaseghost:ghost`.

## Configure

The mod writes `config/phaseghost.json` on first start and works without editing it. Restart the game or server after editing.

- `naturalSpawns`: whether Ghosts spawn naturally in Overworld biomes. Default `true`.
- `spawnWeight`: biome spawn weight from 0 to 100. Default `8`. Zero turns natural spawns off.
- `prankRadius`: horizontal radius in blocks searched for prank targets, from 1 to 8. Default `4`.
- `prankIntervalTicks`: ticks between prank attempts, from 10 to 600. Default `70`.
- `minMoodTicks` and `maxMoodTicks`: mood duration range in ticks, from 40 to 24000. Defaults `400` and `800`.

Out-of-range values are clamped. If the file cannot be read, the mod logs a warning and uses the defaults.

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.20.1 or newer
- Fabric API 0.116.19+1.21.1 or newer
- Java 21

Install Phase Ghost on both the client and the server. Singleplayer and multiplayer servers are supported. The mod adds one mob and a spawn egg; removing it leaves worlds loadable, though existing Ghosts are removed.

## Screenshots

![A Phase Ghost rises through the grass in front of a stone wall with hearts above its head](screenshots/ghost-phases-blocks.png)

A Phase Ghost rises through the grass in front of a stone wall with hearts above its head.

![A playful Ghost flips a floor lever](screenshots/ghost-playful-lever.png)

A playful Ghost flips a floor lever.

![A grumpy Ghost snuffs a soul campfire and a candle cake](screenshots/ghost-grumpy-lights.png)

A grumpy Ghost snuffs a soul campfire and a candle cake, leaving smoke behind.

![A shy Ghost hides inside a stone wall](screenshots/ghost-shy-hides.png)

A shy Ghost hides inside a stone wall with cloud puffs around it.

![A curious Ghost follows a villager across the grass](screenshots/ghost-curious-follows.png)

A curious Ghost follows a villager across the grass, with sparkles above its head.

![The A Familiar Spirit advancement toast after feeding a Ghost](screenshots/ghost-advancement.png)

The A Familiar Spirit advancement toast after feeding a Ghost.

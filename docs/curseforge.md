# Phase Ghost

A ghost mob for Minecraft 1.21.1 on Fabric. It drifts straight through walls, floors and closed doors, and it plays harmless mischief around you.

## What it does

The Ghost is a pale, floating mob that ignores block collisions. It can pass through solid walls, fly through the ground and slip into a sealed room without breaking anything. It never attacks, never breaks blocks and never hurts players or mobs. It also cannot drown, burn, freeze or suffocate.

The Ghost has four moods, and its mood changes what it does:

- **Playful**: follows players and mobs at a trot, circles them, and looks for a bell or wooden door, trapdoor or fence gate nearby. It rings bells and toggles wooden doors, trapdoors and fence gates.
- **Curious**: trails after nearby players, villagers and animals, keeping a short distance and bobbing its head as it watches them.
- **Shy**: backs away from anyone close, then drifts into a nearby solid block to hide inside the wall. It comes out when the coast is clear.
- **Grumpy**: sulks at a distance, snuffs out lit campfires and candles, closes open wooden doors, trapdoors and fence gates, and makes low spooky noises.

Small colored particles above its head show its current mood: hearts for Playful, sparkles for Curious, cloud puffs for Shy and angry marks for Grumpy.

## Changing its mood

- Right-click the Ghost with a glow berry, sweet berry, cookie or amethyst shard to cheer it up. It becomes Playful for a while.
- Stare straight at the Ghost for a second and it becomes Shy.
- Hit it and it becomes Grumpy.
- Left alone, it switches moods every so often. Days favor Curious and Shy; nights favor Playful and Grumpy.

## Finding a Ghost

Ghosts spawn rarely in the Overworld at night. You can also use a Ghost Spawn Egg from the Spawn Eggs creative tab, or run `/summon phaseghost:ghost`.

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.20.1 or newer
- Fabric API

## Notes

The Ghost does not trample farmland, push mobs, steal items or damage anything. Wooden doors and gate states it changes can be toggled back by hand, and snuffed campfires and candles can be relit.

## Screenshots

![A Phase Ghost drifting through a wall in game](screenshots/ghost-in-game.png)

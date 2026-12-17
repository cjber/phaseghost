# Changelog

What changed in each release, in the words a player would use.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the versions follow
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Feed a Ghost three treats (configurable) to befriend it. A friend follows you anywhere in the world, stays Playful or Curious, never despawns and cannot be hurt by you.
- A friendly Ghost makes hostile mobs within 12 blocks glow, even through walls.
- Playful Ghosts play note blocks and turn items in item frames.
- Ghosts haunt ancient cities, mineshafts, woodland mansions, strongholds and trial chambers, and appear there in the dark at any hour.
- Pranks stop when the `mobGriefing` game rule is off or `pranksEnabled` is false in the config.
- Block tags `phaseghost:ghost_openables`, `ghost_levers`, `ghost_bells`, `ghost_note_blocks`, `ghost_snuffables` and `ghost_off_limits`, an entity tag `phaseghost:ghost_ignores` and a structure tag `phaseghost:haunted` let datapacks and other mods choose what Ghosts touch, notice and haunt.
- New config options `pranksEnabled`, `hauntedStructures`, `treatsToBefriend` and `warnRadius`.

### Fixed

- A door counted as two prank targets, so Ghosts picked doors twice as often as other blocks. Only the lower half counts now.

## [1.1.0] - 2026-12-17

### Added

- `config/phaseghost.json` configures natural spawning, spawn weight, prank radius, prank interval and mood duration. The mod works with the defaults and writes the file on first start.
- Playful Ghosts flip levers.
- Grumpy Ghosts snuff soul campfires and candle cakes.
- Advancements A Familiar Spirit and Ruffled.
- Ghosts drop a phantom membrane when killed.

### Changed

- The README and store description now cover the full feature set, compatibility and config.
- Screenshots show each mood, including the lever, soul campfire and candle cake pranks and the A Familiar Spirit advancement.

## [1.0.0] - 2026-12-16

- Add the Ghost mob, which drifts through walls, floors and doors.
- Give the Ghost four moods (Playful, Curious, Shy and Grumpy) with different movement and mischief.
- Add harmless pranks: ringing bells, toggling wooden doors, trapdoors and fence gates, and snuffing out campfires and candles.
- Ghosts ignore drowning, fire, freezing and other environmental damage.
- Add a Ghost spawn egg and rare nighttime Overworld spawns.

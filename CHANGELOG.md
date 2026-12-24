# Changelog

## [2.1.2]

### Changed
- Nothing changes in game. This release only cleans up the code and updates the build tooling.

## [2.1.1]

### Fixed
- New exit portals are built on the ground instead of on top of trees.
- You no longer step out of a portal into lava or fire.

## [2.1.0]

### Added
- The Haunted dimension. You get there through a Bone Block portal with Carved Pumpkin or Jack o'Lantern corners.
- It's always midnight in the Haunted dimension, and Spiders and Slimes spawn there often.
- Slimes spawn on the Haunted surface every night, whatever the moon phase.

## [2.0.0]

### Changed
- Portal frames need corner blocks to light. Portals you've already lit keep working.
- Beds in a mining dimension no longer explode.
- Nether Mining has less Ancient Debris.
- The Pearl Block is in the Natural Blocks tab.

### Added
- Silk Touch and Fortune work on the Pearl Block.
- A frame with the wrong corners tells you which corner blocks it needs.

### Fixed
- A Wither you build in a mining dimension no longer disappears.
- Portals no longer link to a portal location that holds a different block.

### Removed
- The `/egmd regenerate` command.

## [1.3.0]

### Fixed
- Lighting a portal with a Fire Charge uses up the Fire Charge.
- Spectators can't light portals, and adventure mode's building rules apply to lighting them.
- Frames that include Infested Cobblestone light.
- Fluids can't be placed in portal blocks or flow into them.

### Changed
- A portal only links the Overworld and its own mining dimension, and a frame built in any other dimension doesn't light.
- Beds explode in Overworld Mining, like they do in the other mining dimensions.
- Raids can't start in Overworld Mining.
- A portal built in a mining dimension sits on the dimension's flat surface.
- A portal clears room for itself when there's no open site near its destination, but it never replaces containers, other portals, or unbreakable blocks.
- Anything that comes through a portal lands in front of it, behind it when the front is blocked, or inside it when both sides are blocked.
- `/egmd regenerate` moves players to clear ground at the Overworld spawn and reports how many it moved. It fails and reports a count when it can't move everyone.
- End Mining prismarine veins mix Prismarine, Prismarine Bricks, and Dark Prismarine.

### Added
- Hostile mobs can't enter a mining dimension, and neither can anything carrying one.
- `/egmd regenerate` closes the dimension's portals until the server stops. A portal into a closed dimension tells you it's closed, and if you log in to one, you're moved to the Overworld spawn and get a message.
- If you log in inside solid blocks in a mining dimension, you're moved up to the first space you fit in, or to the Overworld spawn when there's no space above.
- Clicking a fire on the bottom of a frame lights the portal.
- Lighting a portal plays the igniter's sound.
- A portal tells you when it can't find a safe place on the other side.
- Portals have an animated texture.

## [1.2.0]

**Note**: License changed from All Rights Reserved to MIT. I meant to do that before I released it, but I forgot.

### Fixed
- Teleporting now finds existing destination portals even when their chunks are unloaded, instead of building a duplicate portal nearby
- Portal search in the Nether Mining dimension now accounts for its 8x coordinate compression, so portals no longer link to far-away portals
- Stale portal points of interest (where the portal block was removed) no longer crash teleportation
- Arriving through a portal now plays the portal sound and keeps the destination chunk loaded during the transition
- Breaking a single portal block now collapses the whole portal instead of leaving a floating remnant
- Auto-built portals no longer lose their top frame when placed at the build height limit, and no longer place their platform below the world floor
- Pearl Block now appears in the Building Blocks creative tab
- The config screen now shows a proper name and tooltip for the portal search radius

### Changed
- The mod now accepts any NeoForge 21.1.x version instead of requiring the exact build it was compiled against
- Portals now use the vanilla stand-in delay (about 4 seconds in survival, governed by the same game rules as Nether portals) and show the vanilla portal overlay, instead of teleporting instantly
- Portal blocks no longer have inventory items, matching vanilla portals; portal items already in inventories or containers will disappear
- Auto-built X-axis portals are no longer mirrored, and arriving entities now spawn centered in front of the portal instead of beside it
- Portal creation no longer fails when the destination surface is below Y=0
- `/egmd regenerate` now prints the actual dimension folder path instead of assuming the world folder is named `world`

### Added
- Support for Create: Unbreakable series ([Curse](https://www.curseforge.com/minecraft/mc-mods/create-unbreakable-netherite-tools-series))
- Portals now play ambient portal sounds and emit particles tinted to match each portal variant

## [1.1.0]

### Fixed
- Portal teleportation no longer causes server lag spikes
- Fixed portals sometimes activating incorrectly in singleplayer
- Fixed a rare bug where portal placement could go wrong near world borders

### Changed
- Portal search radius is now configurable (default: 128 blocks)
- Rebalanced all Overworld Mining ore generation to approximately 10× vanilla spawn rates
- Overworld Mining ore veins are now appropriately sized and no longer stack with vanilla ore passes
- Diamond veins are significantly smaller and less frequent
- Coal ore in Overworld Mining now generates from Y=-64 to Y=64 (previously Y=0 to Y=64) and spawns more frequently
- Pearl block veins are now smaller

### Added
- Copper and emerald ore now spawn in the Overworld Mining dimension

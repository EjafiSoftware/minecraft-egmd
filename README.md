# Ejafi Games Mining Dimensions (EGMD)

EGMD is a NeoForge mod for Minecraft 1.21.1 that adds three flat, ore-rich mining dimensions, so you can mine as much as you want and leave your main world intact. It also adds the Haunted dimension, a dark forest where it's always midnight and Spiders and Slimes spawn often.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1 or later
- EGMD on both the server and the client

## Player Guide

### Portals

Build a frame the way you would for a Nether portal, with an inside anywhere from 2x3 to 21x21, and put one of the dimension's corner blocks in each of the four corners. To light it, use Flint and Steel or a Fire Charge on the frame, or on a fire burning on the bottom of the frame. A portal only connects the Overworld and its own dimension, and it only lights in those two. If you get the corners wrong in the Overworld, the frame tells you which corner blocks it needs.

You only need the corners to light a portal. I added them because every tunnel in Nether Mining or End Mining is a frame, and without corners you would light portals there by accident. Once a portal is lit, it keeps working even if the corners are gone.

If there's no portal on the other side, the mod builds one and copies the corner blocks from the portal you came through. It uses the dimension's default corner block for any corner that doesn't qualify, and for Sand, Red Sand, or Gravel in a bottom corner. In a mining dimension the portal sits on the flat surface, and anywhere else it sits on the ground. It clears room for itself if it has to, but it never replaces another portal, an unbreakable block, or a block that stores data, such as a chest, sign, or spawner.

If there's no safe spot, you stay where you are and get a message. Otherwise you arrive in front of the portal, behind it if the front is blocked, or inside it if both sides are blocked.

### The Dimensions

| Dimension | Frame | Corners | Default corner | Layers, top to bottom | Surface |
|---|---|---|---|---|---|
| Overworld Mining | Cobblestone | Dirt, Coarse Dirt, Rooted Dirt, Grass Block, Podzol, Mycelium, Gravel, Sand, or Red Sand | Dirt | Grass Block, 2 Dirt, 64 Stone, 64 Deepslate, Bedrock | Y 68 |
| Nether Mining | Netherrack | Cobblestone, Mossy Cobblestone, Cobbled Deepslate, Stone, Andesite, Diorite, Granite, Deepslate, or Tuff | Cobblestone | 128 Netherrack, Bedrock | Y 129 |
| End Mining | End Stone | Netherrack, Obsidian, Crying Obsidian, Prismarine, Prismarine Bricks, or Dark Prismarine | Netherrack | 64 End Stone, Bedrock | Y 65 |
| Haunted | Bone Block | Carved Pumpkin or Jack o'Lantern | Jack o'Lantern | Hills, caves, and oceans, as in the Overworld | Varies |

Infested blocks count as the block they imitate, in both the frame and the corners.

**Overworld Mining** has far more Coal, Iron, Copper, Gold, Redstone, Lapis Lazuli, Diamond, and Emerald ore than the Overworld, in both stone and deepslate. You'll also find Amethyst Geodes and patches of Dirt, Gravel, Granite, Diorite, Andesite, and Tuff. It's always midday there.

**Nether Mining** has Nether Gold Ore, Nether Quartz Ore, Ancient Debris, Magma Blocks, and Soul Sand. It works like the Nether, so one block of travel equals eight in the Overworld, water evaporates, and Respawn Anchors work.

**End Mining** has Prismarine veins mixed with Prismarine Bricks and Dark Prismarine, along with Sea Lanterns and Pearl Blocks. Mine a Pearl Block with a pickaxe and it drops 1 to 4 Ender Pearls, plus up to one more per Fortune level. With Silk Touch it drops itself.

**Haunted** is a dark forest where it's always midnight, though the moon still goes through its phases. The terrain, caves, oceans, and ores are like the Overworld's. It's covered in Dark Oak trees, huge mushrooms, Pumpkins, Carved Pumpkins, Jack o'Lanterns, Cobwebs, and patches of Soul Sand, and it has no villages or other structures.

Spiders and Slimes spawn often there, along with Zombies and Skeletons, and torches keep them away just like in the Overworld. Slimes spawn on the surface between Y 51 and 69 every night, whatever the moon phase, and in slime chunks below Y 40.

### Rules

These rules apply in every dimension the mod adds.

* Beds don't work, but they don't explode either.
* Raids can't start.

These rules apply only in the mining dimensions.

* No mobs spawn, and hostile mobs can't get in. The one exception is a Wither you build there.
* If you log in inside solid blocks, you're moved up to the first open space, or to the Overworld spawn if there isn't one.

## Configuration

`config/egmd-common.toml` has one setting. You can also change it from the mod's config screen.

| Setting | Default | Range | Meaning |
|---|---|---|---|
| `portalSearchRadius` | 128 | 16 to 512 | How far, in blocks, to look for an existing portal before building a new one. Nether Mining divides it by 8, with a minimum of 16. Large values cause a lag spike the first time a portal searches an unexplored area. |

## Support

Report a bug or ask for a feature in the [issue tracker](https://github.com/EjafiSoftware/minecraft-egmd/issues). [CHANGELOG.md](CHANGELOG.md) lists what changed in each version.

## Development

[AGENTS.md](AGENTS.md) covers the build, the tests, and the source layout. EGMD uses Mojang's official mapping names with Parchment parameter names, under the [Mojang License](https://github.com/NeoForged/NeoForm/blob/main/Mojang.md).

## License

EGMD is available under the [MIT License](LICENSE).

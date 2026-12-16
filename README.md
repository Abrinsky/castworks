# Castworks (0.1.0 - Wave 1 MVP)

A grounded, tactile sand foundry and scrap-remelting mod for **NeoForge 1.21.1** (Java 21). Castworks is 100% standalone with zero hard mod dependencies and all recipes craftable in vanilla Minecraft.

## Core Loop: The Sand Foundry

1. **Heat a Brick Crucible (`castworks:brick_crucible`)**
   - Place a Brick Crucible over a heat source: lit Campfire (1.0x), Magma Block or lit Furnace (1.5x), Lava (2.0x), or an optional Blaze Burner (2.5x).
   - Drop or hopper in ingots, raw ores, nuggets, or **junk & mob-farm gear** (damaged armor, tools, rails, minecarts, hoppers, chains, iron bars, copper doors, and more).
   - **Scrap & Mob-Farm Remelting:** Recover **75 to 85% of the original metal** (default 80%), scaled smoothly by remaining durability with a **50% minimum floor** even on nearly broken mob-farm armor.
   - **Molten Units:** `1 ingot = 90 mB`, `1 nugget = 10 mB`, `1 block = 810 mB`.
   - **Automatic Alloying:**
     - **Brass:** Copper + Zinc (1:1) or Copper + Gold (3:1, vanilla-friendly).
     - **Bronze:** Copper + Iron (3:1, standalone foundry bronze).

2. **Scoop with a Casting Ladle (`castworks:casting_ladle`)**
   - Right-click the Brick Crucible with a Casting Ladle to scoop up to `360 mB` (4 ingots) of molten metal.
   - Sneak + right-click a Brick Crucible to pour leftover metal back in.

3. **Pack, Stamp, Pour, Cool, and Shakeout (`castworks:sand_flask`)**
   - Craft **Green Sand** (`castworks:green_sand`) from Sand, Clay, and Coal or Charcoal.
   - Right-click an empty **Sand Flask** with Green Sand to pack it.
   - Right-click with any reusable **Pattern** (`pattern_ingot`, `pattern_pickaxe_head`, `pattern_axe_head`, `pattern_shovel_head`, `pattern_sword_blade`, `pattern_plate`, `pattern_gear`, `pattern_hopper`). Patterns are never consumed and cast parts cost **22 to 26% less metal** than vanilla crafting.
   - Right-click the stamped Flask with a filled **Casting Ladle** to pour molten metal into the cavity.
   - Wait for cooling (~7 seconds in ambient air, or **~2 seconds** next to Water, Ice, Snow, or a fan).
   - Right-click the cooled Flask (or place it on top of a **Shakeout Grate**, `castworks:shakeout_grate`) to pop out the finished casting, an automatic sprue scrap nugget, and ~90% of your Green Sand back.

## Commands & Config

- `/castworks info` inspects the Brick Crucible or Sand Flask at your crosshair (or within 5 blocks).
- Configurable via NeoForge's in-game **Mods -> Castworks -> Config** screen (`scrapRecoveryRate`, `scrapMinDurabilityFloor`, `baseCoolingTicks`, `fastCoolingTicks`, `meltingSpeedMultiplier`, `greenSandReturnChance`).

## Building & Testing

```bash
./gradlew test build
```

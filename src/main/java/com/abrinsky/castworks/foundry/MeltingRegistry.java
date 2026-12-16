package com.abrinsky.castworks.foundry;

import com.abrinsky.castworks.CastworksConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Resolves any ItemStack into a molten MetalType and yield in millibuckets.
 * Handles pure ingots, nuggets, blocks, raw ores, cast parts, modded common tags,
 * and damaged mob-farm gear or scrap metal with 75 to 85 percent recovery.
 */
public final class MeltingRegistry {
    public record MeltResult(MetalType metal, int amountMb, boolean isScrap) {
    }

    private record ScrapSpec(MetalType metal, int baseCostMb) {
    }

    private static final Map<Item, MeltResult> EXACT_MELTS = new HashMap<>();
    private static final Map<Item, ScrapSpec> SCRAP_SPECS = new HashMap<>();
    private static boolean initialized = false;

    private static final TagKey<Item> TAG_ZINC_INGOTS = itemTag("c", "ingots/zinc");
    private static final TagKey<Item> TAG_ZINC_NUGGETS = itemTag("c", "nuggets/zinc");
    private static final TagKey<Item> TAG_ZINC_RAW = itemTag("c", "raw_materials/zinc");
    private static final TagKey<Item> TAG_BRASS_INGOTS = itemTag("c", "ingots/brass");
    private static final TagKey<Item> TAG_BRASS_NUGGETS = itemTag("c", "nuggets/brass");
    private static final TagKey<Item> TAG_BRONZE_INGOTS = itemTag("c", "ingots/bronze");
    private static final TagKey<Item> TAG_BRONZE_NUGGETS = itemTag("c", "nuggets/bronze");
    private static final TagKey<Item> TAG_TIN_INGOTS = itemTag("c", "ingots/tin");
    private static final TagKey<Item> TAG_TIN_RAW = itemTag("c", "raw_materials/tin");
    private static final TagKey<Item> TAG_COPPER_NUGGETS = itemTag("c", "nuggets/copper");

    private MeltingRegistry() {
    }

    private static TagKey<Item> itemTag(String namespace, String path) {
        return TagKey.create(net.minecraft.core.registries.Registries.ITEM, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    private static void ensureInitialized() {
        if (initialized) {
            return;
        }
        initialized = true;

        // Vanilla pure metals (100% yield)
        exact(Items.COPPER_INGOT, MetalType.COPPER, MetalType.INGOT_MB);
        exact(Items.RAW_COPPER, MetalType.COPPER, MetalType.INGOT_MB);
        exact(Items.COPPER_BLOCK, MetalType.COPPER, MetalType.BLOCK_MB);
        exact(Items.RAW_COPPER_BLOCK, MetalType.COPPER, MetalType.BLOCK_MB);

        exact(Items.IRON_INGOT, MetalType.IRON, MetalType.INGOT_MB);
        exact(Items.IRON_NUGGET, MetalType.IRON, MetalType.NUGGET_MB);
        exact(Items.RAW_IRON, MetalType.IRON, MetalType.INGOT_MB);
        exact(Items.IRON_BLOCK, MetalType.IRON, MetalType.BLOCK_MB);
        exact(Items.RAW_IRON_BLOCK, MetalType.IRON, MetalType.BLOCK_MB);

        exact(Items.GOLD_INGOT, MetalType.GOLD, MetalType.INGOT_MB);
        exact(Items.GOLD_NUGGET, MetalType.GOLD, MetalType.NUGGET_MB);
        exact(Items.RAW_GOLD, MetalType.GOLD, MetalType.INGOT_MB);
        exact(Items.GOLD_BLOCK, MetalType.GOLD, MetalType.BLOCK_MB);
        exact(Items.RAW_GOLD_BLOCK, MetalType.GOLD, MetalType.BLOCK_MB);

        // Iron tools & armor (mob-farm gear and damaged tools)
        scrap(Items.IRON_HELMET, MetalType.IRON, 5 * MetalType.INGOT_MB);
        scrap(Items.IRON_CHESTPLATE, MetalType.IRON, 8 * MetalType.INGOT_MB);
        scrap(Items.IRON_LEGGINGS, MetalType.IRON, 7 * MetalType.INGOT_MB);
        scrap(Items.IRON_BOOTS, MetalType.IRON, 4 * MetalType.INGOT_MB);
        scrap(Items.CHAINMAIL_HELMET, MetalType.IRON, 4 * MetalType.INGOT_MB);
        scrap(Items.CHAINMAIL_CHESTPLATE, MetalType.IRON, 6 * MetalType.INGOT_MB);
        scrap(Items.CHAINMAIL_LEGGINGS, MetalType.IRON, 5 * MetalType.INGOT_MB);
        scrap(Items.CHAINMAIL_BOOTS, MetalType.IRON, 3 * MetalType.INGOT_MB);
        scrap(Items.IRON_SWORD, MetalType.IRON, PatternType.SWORD_BLADE.netPartMetalMb());
        scrap(Items.IRON_PICKAXE, MetalType.IRON, PatternType.PICKAXE_HEAD.netPartMetalMb());
        scrap(Items.IRON_AXE, MetalType.IRON, PatternType.AXE_HEAD.netPartMetalMb());
        scrap(Items.IRON_SHOVEL, MetalType.IRON, PatternType.SHOVEL_HEAD.netPartMetalMb());
        scrap(Items.IRON_HOE, MetalType.IRON, 2 * MetalType.INGOT_MB);
        scrap(Items.IRON_HORSE_ARMOR, MetalType.IRON, 6 * MetalType.INGOT_MB);
        scrap(Items.SHEARS, MetalType.IRON, 2 * MetalType.INGOT_MB);
        scrap(Items.SHIELD, MetalType.IRON, 1 * MetalType.INGOT_MB);
        scrap(Items.FLINT_AND_STEEL, MetalType.IRON, 1 * MetalType.INGOT_MB);

        // Iron scrap & junk hardware
        scrap(Items.BUCKET, MetalType.IRON, 3 * MetalType.INGOT_MB);
        scrap(Items.MINECART, MetalType.IRON, 5 * MetalType.INGOT_MB);
        scrap(Items.HOPPER, MetalType.IRON, PatternType.HOPPER.netPartMetalMb());
        scrap(Items.CAULDRON, MetalType.IRON, 7 * MetalType.INGOT_MB);
        scrap(Items.IRON_DOOR, MetalType.IRON, 2 * MetalType.INGOT_MB);
        scrap(Items.IRON_TRAPDOOR, MetalType.IRON, 4 * MetalType.INGOT_MB);
        scrap(Items.HEAVY_WEIGHTED_PRESSURE_PLATE, MetalType.IRON, 2 * MetalType.INGOT_MB);
        scrap(Items.CHAIN, MetalType.IRON, 1 * MetalType.INGOT_MB + 2 * MetalType.NUGGET_MB);
        scrap(Items.IRON_BARS, MetalType.IRON, 3 * MetalType.NUGGET_MB);
        scrap(Items.RAIL, MetalType.IRON, 3 * MetalType.NUGGET_MB);
        scrap(Items.DETECTOR_RAIL, MetalType.IRON, 1 * MetalType.INGOT_MB);
        scrap(Items.ACTIVATOR_RAIL, MetalType.IRON, 1 * MetalType.INGOT_MB);
        scrap(Items.COMPASS, MetalType.IRON, 4 * MetalType.INGOT_MB);
        scrap(Items.BLAST_FURNACE, MetalType.IRON, 5 * MetalType.INGOT_MB);
        scrap(Items.TRIPWIRE_HOOK, MetalType.IRON, 4 * MetalType.NUGGET_MB);
        scrap(Items.LANTERN, MetalType.IRON, 8 * MetalType.NUGGET_MB);
        scrap(Items.SOUL_LANTERN, MetalType.IRON, 8 * MetalType.NUGGET_MB);
        scrap(Items.ANVIL, MetalType.IRON, 31 * MetalType.INGOT_MB);
        scrap(Items.CHIPPED_ANVIL, MetalType.IRON, 22 * MetalType.INGOT_MB);
        scrap(Items.DAMAGED_ANVIL, MetalType.IRON, 14 * MetalType.INGOT_MB);

        // Gold tools, armor, and scrap
        scrap(Items.GOLDEN_HELMET, MetalType.GOLD, 5 * MetalType.INGOT_MB);
        scrap(Items.GOLDEN_CHESTPLATE, MetalType.GOLD, 8 * MetalType.INGOT_MB);
        scrap(Items.GOLDEN_LEGGINGS, MetalType.GOLD, 7 * MetalType.INGOT_MB);
        scrap(Items.GOLDEN_BOOTS, MetalType.GOLD, 4 * MetalType.INGOT_MB);
        scrap(Items.GOLDEN_SWORD, MetalType.GOLD, PatternType.SWORD_BLADE.netPartMetalMb());
        scrap(Items.GOLDEN_PICKAXE, MetalType.GOLD, PatternType.PICKAXE_HEAD.netPartMetalMb());
        scrap(Items.GOLDEN_AXE, MetalType.GOLD, PatternType.AXE_HEAD.netPartMetalMb());
        scrap(Items.GOLDEN_SHOVEL, MetalType.GOLD, PatternType.SHOVEL_HEAD.netPartMetalMb());
        scrap(Items.GOLDEN_HOE, MetalType.GOLD, 2 * MetalType.INGOT_MB);
        scrap(Items.GOLDEN_HORSE_ARMOR, MetalType.GOLD, 6 * MetalType.INGOT_MB);
        scrap(Items.LIGHT_WEIGHTED_PRESSURE_PLATE, MetalType.GOLD, 2 * MetalType.INGOT_MB);
        scrap(Items.POWERED_RAIL, MetalType.GOLD, 1 * MetalType.INGOT_MB);
        scrap(Items.CLOCK, MetalType.GOLD, 4 * MetalType.INGOT_MB);
        scrap(Items.BELL, MetalType.GOLD, 4 * MetalType.INGOT_MB);

        // Copper scrap & hardware
        scrap(Items.LIGHTNING_ROD, MetalType.COPPER, 3 * MetalType.INGOT_MB);
        scrap(Items.SPYGLASS, MetalType.COPPER, 2 * MetalType.INGOT_MB);
        scrap(Items.BRUSH, MetalType.COPPER, 1 * MetalType.INGOT_MB);
        scrap(Items.COPPER_DOOR, MetalType.COPPER, 2 * MetalType.INGOT_MB);
        scrap(Items.COPPER_TRAPDOOR, MetalType.COPPER, 3 * MetalType.INGOT_MB);
        scrap(Items.COPPER_GRATE, MetalType.COPPER, 2 * MetalType.INGOT_MB);
    }

    private static void exact(Item item, MetalType metal, int amountMb) {
        EXACT_MELTS.put(item, new MeltResult(metal, amountMb, false));
    }

    private static void scrap(Item item, MetalType metal, int baseCostMb) {
        SCRAP_SPECS.put(item, new ScrapSpec(metal, baseCostMb));
    }

    public static Optional<MeltResult> resolve(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return Optional.empty();
        }
        ensureInitialized();
        Item item = stack.getItem();

        MeltResult direct = EXACT_MELTS.get(item);
        if (direct != null) {
            return Optional.of(direct);
        }

        ScrapSpec scrapSpec = SCRAP_SPECS.get(item);
        if (scrapSpec != null) {
            int recovered = ScrapRecoveryMath.computeRecoveredMb(
                    scrapSpec.baseCostMb(),
                    stack.isDamageableItem() ? stack.getDamageValue() : 0,
                    stack.isDamageableItem() ? stack.getMaxDamage() : 0,
                    CastworksConfig.getScrapRecoveryRate(),
                    CastworksConfig.getScrapMinDurabilityFloor()
            );
            return Optional.of(new MeltResult(scrapSpec.metal(), recovered, true));
        }

        // Castworks own items resolved by path so we never create static init cycles
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
        if ("castworks".equals(key.getNamespace())) {
            Optional<MeltResult> own = resolveCastworksItem(key.getPath(), stack);
            if (own.isPresent()) {
                return own;
            }
        }

        // Common modded metal tags (optional zero-dependency interop)
        if (stack.is(TAG_ZINC_INGOTS) || stack.is(TAG_ZINC_RAW)) {
            return Optional.of(new MeltResult(MetalType.ZINC, MetalType.INGOT_MB, false));
        }
        if (stack.is(TAG_ZINC_NUGGETS)) {
            return Optional.of(new MeltResult(MetalType.ZINC, MetalType.NUGGET_MB, false));
        }
        if (stack.is(TAG_BRASS_INGOTS)) {
            return Optional.of(new MeltResult(MetalType.BRASS, MetalType.INGOT_MB, false));
        }
        if (stack.is(TAG_BRASS_NUGGETS)) {
            return Optional.of(new MeltResult(MetalType.BRASS, MetalType.NUGGET_MB, false));
        }
        if (stack.is(TAG_BRONZE_INGOTS)) {
            return Optional.of(new MeltResult(MetalType.BRONZE, MetalType.INGOT_MB, false));
        }
        if (stack.is(TAG_BRONZE_NUGGETS)) {
            return Optional.of(new MeltResult(MetalType.BRONZE, MetalType.NUGGET_MB, false));
        }
        if (stack.is(TAG_COPPER_NUGGETS)) {
            return Optional.of(new MeltResult(MetalType.COPPER, MetalType.NUGGET_MB, false));
        }
        if (stack.is(TAG_TIN_INGOTS) || stack.is(TAG_TIN_RAW)) {
            // Optional Tin tag maps cleanly into Bronze alloying via Iron-equivalent slot or direct Bronze
            return Optional.of(new MeltResult(MetalType.BRONZE, MetalType.INGOT_MB, false));
        }

        return Optional.empty();
    }

    private static Optional<MeltResult> resolveCastworksItem(String path, ItemStack stack) {
        for (MetalType metal : MetalType.values()) {
            String prefix = metal.id() + "_";
            if (!path.startsWith(prefix)) {
                continue;
            }
            String suffix = path.substring(prefix.length());
            return switch (suffix) {
                case "ingot" -> Optional.of(new MeltResult(metal, MetalType.INGOT_MB, false));
                case "nugget" -> Optional.of(new MeltResult(metal, MetalType.NUGGET_MB, false));
                case "plate" -> Optional.of(castPartScrap(metal, PatternType.PLATE));
                case "gear" -> Optional.of(castPartScrap(metal, PatternType.GEAR));
                case "pickaxe_head" -> Optional.of(castPartScrap(metal, PatternType.PICKAXE_HEAD));
                case "axe_head" -> Optional.of(castPartScrap(metal, PatternType.AXE_HEAD));
                case "shovel_head" -> Optional.of(castPartScrap(metal, PatternType.SHOVEL_HEAD));
                case "sword_blade" -> Optional.of(castPartScrap(metal, PatternType.SWORD_BLADE));
                case "pickaxe" -> Optional.of(toolScrap(metal, PatternType.PICKAXE_HEAD, stack));
                case "axe" -> Optional.of(toolScrap(metal, PatternType.AXE_HEAD, stack));
                case "shovel" -> Optional.of(toolScrap(metal, PatternType.SHOVEL_HEAD, stack));
                case "sword" -> Optional.of(toolScrap(metal, PatternType.SWORD_BLADE, stack));
                default -> Optional.empty();
            };
        }
        return Optional.empty();
    }

    private static MeltResult castPartScrap(MetalType metal, PatternType pattern) {
        int recovered = computeCastPartRemeltMb(
                pattern,
                CastworksConfig.getScrapRecoveryRate(),
                CastworksConfig.getScrapMinDurabilityFloor()
        );
        return new MeltResult(metal, recovered, true);
    }

    private static MeltResult toolScrap(MetalType metal, PatternType headPattern, ItemStack stack) {
        int recovered = computeCraftedToolRemeltMb(
                headPattern,
                stack.isDamageableItem() ? stack.getDamageValue() : 0,
                stack.isDamageableItem() ? stack.getMaxDamage() : 0,
                CastworksConfig.getScrapRecoveryRate(),
                CastworksConfig.getScrapMinDurabilityFloor()
        );
        return new MeltResult(metal, recovered, true);
    }

    /**
     * Pure-Java helper for remelting a cast output item (plate, gear, tool head, hopper, or ingot).
     */
    public static int computeCastPartRemeltMb(PatternType pattern, double baseRecoveryRate, double minDurabilityFloor) {
        if (pattern == PatternType.INGOT) {
            return MetalType.INGOT_MB;
        }
        return ScrapRecoveryMath.computeRecoveredMb(
                pattern.netPartMetalMb(),
                0,
                0,
                baseRecoveryRate,
                minDurabilityFloor
        );
    }

    /**
     * Pure-Java helper for remelting a tool crafted from a cast head/blade.
     */
    public static int computeCraftedToolRemeltMb(
            PatternType headPattern,
            int damage,
            int maxDamage,
            double baseRecoveryRate,
            double minDurabilityFloor
    ) {
        return ScrapRecoveryMath.computeRecoveredMb(
                headPattern.netPartMetalMb(),
                damage,
                maxDamage,
                baseRecoveryRate,
                minDurabilityFloor
        );
    }

    public static boolean isMeltable(ItemStack stack) {
        return resolve(stack).isPresent();
    }
}

package com.abrinsky.castworks.item;

import com.abrinsky.castworks.CastworksMod;
import com.abrinsky.castworks.block.ModBlocks;
import com.abrinsky.castworks.foundry.MetalType;
import com.abrinsky.castworks.foundry.PatternType;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Item registrations for Castworks Wave 1.
 */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CastworksMod.MOD_ID);

    // Block items
    public static final DeferredItem<BlockItem> BRICK_CRUCIBLE = ITEMS.registerSimpleBlockItem("brick_crucible", ModBlocks.BRICK_CRUCIBLE);
    public static final DeferredItem<BlockItem> SAND_FLASK = ITEMS.registerSimpleBlockItem("sand_flask", ModBlocks.SAND_FLASK);
    public static final DeferredItem<BlockItem> SHAKEOUT_GRATE = ITEMS.registerSimpleBlockItem("shakeout_grate", ModBlocks.SHAKEOUT_GRATE);

    // Core foundry items
    public static final DeferredItem<Item> GREEN_SAND = ITEMS.registerSimpleItem("green_sand");
    public static final DeferredItem<CastingLadleItem> CASTING_LADLE = ITEMS.register("casting_ladle",
            () -> new CastingLadleItem(new Item.Properties()));

    // Metal ingots & nuggets
    public static final DeferredItem<Item> COPPER_NUGGET = ITEMS.registerSimpleItem("copper_nugget");
    public static final DeferredItem<Item> ZINC_INGOT = ITEMS.registerSimpleItem("zinc_ingot");
    public static final DeferredItem<Item> ZINC_NUGGET = ITEMS.registerSimpleItem("zinc_nugget");
    public static final DeferredItem<Item> BRASS_INGOT = ITEMS.registerSimpleItem("brass_ingot");
    public static final DeferredItem<Item> BRASS_NUGGET = ITEMS.registerSimpleItem("brass_nugget");
    public static final DeferredItem<Item> BRONZE_INGOT = ITEMS.registerSimpleItem("bronze_ingot");
    public static final DeferredItem<Item> BRONZE_NUGGET = ITEMS.registerSimpleItem("bronze_nugget");

    // Reusable patterns
    public static final DeferredItem<PatternItem> PATTERN_INGOT = registerPattern(PatternType.INGOT);
    public static final DeferredItem<PatternItem> PATTERN_PICKAXE_HEAD = registerPattern(PatternType.PICKAXE_HEAD);
    public static final DeferredItem<PatternItem> PATTERN_AXE_HEAD = registerPattern(PatternType.AXE_HEAD);
    public static final DeferredItem<PatternItem> PATTERN_SHOVEL_HEAD = registerPattern(PatternType.SHOVEL_HEAD);
    public static final DeferredItem<PatternItem> PATTERN_SWORD_BLADE = registerPattern(PatternType.SWORD_BLADE);
    public static final DeferredItem<PatternItem> PATTERN_PLATE = registerPattern(PatternType.PLATE);
    public static final DeferredItem<PatternItem> PATTERN_GEAR = registerPattern(PatternType.GEAR);
    public static final DeferredItem<PatternItem> PATTERN_HOPPER = registerPattern(PatternType.HOPPER);

    // Cast plates (all 6 metals)
    public static final DeferredItem<Item> COPPER_PLATE = ITEMS.registerSimpleItem("copper_plate");
    public static final DeferredItem<Item> IRON_PLATE = ITEMS.registerSimpleItem("iron_plate");
    public static final DeferredItem<Item> GOLD_PLATE = ITEMS.registerSimpleItem("gold_plate");
    public static final DeferredItem<Item> ZINC_PLATE = ITEMS.registerSimpleItem("zinc_plate");
    public static final DeferredItem<Item> BRASS_PLATE = ITEMS.registerSimpleItem("brass_plate");
    public static final DeferredItem<Item> BRONZE_PLATE = ITEMS.registerSimpleItem("bronze_plate");

    // Cast gears (all 6 metals)
    public static final DeferredItem<Item> COPPER_GEAR = ITEMS.registerSimpleItem("copper_gear");
    public static final DeferredItem<Item> IRON_GEAR = ITEMS.registerSimpleItem("iron_gear");
    public static final DeferredItem<Item> GOLD_GEAR = ITEMS.registerSimpleItem("gold_gear");
    public static final DeferredItem<Item> ZINC_GEAR = ITEMS.registerSimpleItem("zinc_gear");
    public static final DeferredItem<Item> BRASS_GEAR = ITEMS.registerSimpleItem("brass_gear");
    public static final DeferredItem<Item> BRONZE_GEAR = ITEMS.registerSimpleItem("bronze_gear");

    // Cast tool heads (Iron, Gold, Bronze)
    public static final DeferredItem<Item> IRON_PICKAXE_HEAD = ITEMS.registerSimpleItem("iron_pickaxe_head");
    public static final DeferredItem<Item> IRON_AXE_HEAD = ITEMS.registerSimpleItem("iron_axe_head");
    public static final DeferredItem<Item> IRON_SHOVEL_HEAD = ITEMS.registerSimpleItem("iron_shovel_head");
    public static final DeferredItem<Item> IRON_SWORD_BLADE = ITEMS.registerSimpleItem("iron_sword_blade");

    public static final DeferredItem<Item> GOLD_PICKAXE_HEAD = ITEMS.registerSimpleItem("gold_pickaxe_head");
    public static final DeferredItem<Item> GOLD_AXE_HEAD = ITEMS.registerSimpleItem("gold_axe_head");
    public static final DeferredItem<Item> GOLD_SHOVEL_HEAD = ITEMS.registerSimpleItem("gold_shovel_head");
    public static final DeferredItem<Item> GOLD_SWORD_BLADE = ITEMS.registerSimpleItem("gold_sword_blade");

    public static final DeferredItem<Item> BRONZE_PICKAXE_HEAD = ITEMS.registerSimpleItem("bronze_pickaxe_head");
    public static final DeferredItem<Item> BRONZE_AXE_HEAD = ITEMS.registerSimpleItem("bronze_axe_head");
    public static final DeferredItem<Item> BRONZE_SHOVEL_HEAD = ITEMS.registerSimpleItem("bronze_shovel_head");
    public static final DeferredItem<Item> BRONZE_SWORD_BLADE = ITEMS.registerSimpleItem("bronze_sword_blade");

    // Assembled Foundry Bronze tools
    public static final DeferredItem<PickaxeItem> BRONZE_PICKAXE = ITEMS.register("bronze_pickaxe",
            () -> new PickaxeItem(BronzeTier.INSTANCE, new Item.Properties().attributes(PickaxeItem.createAttributes(BronzeTier.INSTANCE, 1.0f, -2.8f))));
    public static final DeferredItem<AxeItem> BRONZE_AXE = ITEMS.register("bronze_axe",
            () -> new AxeItem(BronzeTier.INSTANCE, new Item.Properties().attributes(AxeItem.createAttributes(BronzeTier.INSTANCE, 6.0f, -3.1f))));
    public static final DeferredItem<ShovelItem> BRONZE_SHOVEL = ITEMS.register("bronze_shovel",
            () -> new ShovelItem(BronzeTier.INSTANCE, new Item.Properties().attributes(ShovelItem.createAttributes(BronzeTier.INSTANCE, 1.5f, -3.0f))));
    public static final DeferredItem<SwordItem> BRONZE_SWORD = ITEMS.register("bronze_sword",
            () -> new SwordItem(BronzeTier.INSTANCE, new Item.Properties().attributes(SwordItem.createAttributes(BronzeTier.INSTANCE, 3, -2.4f))));

    private ModItems() {
    }

    private static DeferredItem<PatternItem> registerPattern(PatternType type) {
        return ITEMS.register("pattern_" + type.id(), () -> new PatternItem(type, new Item.Properties()));
    }

    public static Item plateFor(MetalType metal) {
        return switch (metal) {
            case COPPER -> COPPER_PLATE.get();
            case IRON -> IRON_PLATE.get();
            case GOLD -> GOLD_PLATE.get();
            case ZINC -> ZINC_PLATE.get();
            case BRASS -> BRASS_PLATE.get();
            case BRONZE -> BRONZE_PLATE.get();
        };
    }

    public static Item gearFor(MetalType metal) {
        return switch (metal) {
            case COPPER -> COPPER_GEAR.get();
            case IRON -> IRON_GEAR.get();
            case GOLD -> GOLD_GEAR.get();
            case ZINC -> ZINC_GEAR.get();
            case BRASS -> BRASS_GEAR.get();
            case BRONZE -> BRONZE_GEAR.get();
        };
    }

    public static Item pickaxeHeadFor(MetalType metal) {
        return switch (metal) {
            case IRON -> IRON_PICKAXE_HEAD.get();
            case GOLD -> GOLD_PICKAXE_HEAD.get();
            case BRONZE -> BRONZE_PICKAXE_HEAD.get();
            default -> throw new IllegalArgumentException("Unsupported pickaxe head metal: " + metal);
        };
    }

    public static Item axeHeadFor(MetalType metal) {
        return switch (metal) {
            case IRON -> IRON_AXE_HEAD.get();
            case GOLD -> GOLD_AXE_HEAD.get();
            case BRONZE -> BRONZE_AXE_HEAD.get();
            default -> throw new IllegalArgumentException("Unsupported axe head metal: " + metal);
        };
    }

    public static Item shovelHeadFor(MetalType metal) {
        return switch (metal) {
            case IRON -> IRON_SHOVEL_HEAD.get();
            case GOLD -> GOLD_SHOVEL_HEAD.get();
            case BRONZE -> BRONZE_SHOVEL_HEAD.get();
            default -> throw new IllegalArgumentException("Unsupported shovel head metal: " + metal);
        };
    }

    public static Item swordBladeFor(MetalType metal) {
        return switch (metal) {
            case IRON -> IRON_SWORD_BLADE.get();
            case GOLD -> GOLD_SWORD_BLADE.get();
            case BRONZE -> BRONZE_SWORD_BLADE.get();
            default -> throw new IllegalArgumentException("Unsupported sword blade metal: " + metal);
        };
    }
}

package com.abrinsky.castworks.foundry;

import com.abrinsky.castworks.item.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Maps (PatternType, MetalType) pairs to finished cast ItemStacks and sprue nugget ItemStacks.
 */
public final class CastingOutputRegistry {
    private CastingOutputRegistry() {
    }

    public static ItemStack createCastOutput(PatternType pattern, MetalType metal) {
        if (pattern == null || metal == null || !pattern.supportsMetal(metal)) {
            return ItemStack.EMPTY;
        }
        return switch (pattern) {
            case INGOT -> createIngot(metal);
            case PLATE -> new ItemStack(ModItems.plateFor(metal));
            case GEAR -> new ItemStack(ModItems.gearFor(metal));
            case PICKAXE_HEAD -> new ItemStack(ModItems.pickaxeHeadFor(metal));
            case AXE_HEAD -> new ItemStack(ModItems.axeHeadFor(metal));
            case SHOVEL_HEAD -> new ItemStack(ModItems.shovelHeadFor(metal));
            case SWORD_BLADE -> new ItemStack(ModItems.swordBladeFor(metal));
            case HOPPER -> metal == MetalType.IRON ? new ItemStack(Items.HOPPER) : ItemStack.EMPTY;
        };
    }

    public static ItemStack createIngot(MetalType metal) {
        return switch (metal) {
            case COPPER -> new ItemStack(Items.COPPER_INGOT);
            case IRON -> new ItemStack(Items.IRON_INGOT);
            case GOLD -> new ItemStack(Items.GOLD_INGOT);
            case ZINC -> new ItemStack(ModItems.ZINC_INGOT.get());
            case BRASS -> new ItemStack(ModItems.BRASS_INGOT.get());
            case BRONZE -> new ItemStack(ModItems.BRONZE_INGOT.get());
        };
    }

    public static ItemStack createNugget(MetalType metal, int count) {
        if (metal == null || count <= 0) {
            return ItemStack.EMPTY;
        }
        return switch (metal) {
            case COPPER -> new ItemStack(ModItems.COPPER_NUGGET.get(), count);
            case IRON -> new ItemStack(Items.IRON_NUGGET, count);
            case GOLD -> new ItemStack(Items.GOLD_NUGGET, count);
            case ZINC -> new ItemStack(ModItems.ZINC_NUGGET.get(), count);
            case BRASS -> new ItemStack(ModItems.BRASS_NUGGET.get(), count);
            case BRONZE -> new ItemStack(ModItems.BRONZE_NUGGET.get(), count);
        };
    }
}

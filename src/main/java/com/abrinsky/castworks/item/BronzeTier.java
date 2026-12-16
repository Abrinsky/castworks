package com.abrinsky.castworks.item;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/**
 * Tool tier for cast Foundry Bronze tools.
 * Durable, fast, and iron-level mining capability crafted from Copper + Iron bronze alloy.
 */
public enum BronzeTier implements Tier {
    INSTANCE;

    @Override
    public int getUses() {
        return 350;
    }

    @Override
    public float getSpeed() {
        return 6.5f;
    }

    @Override
    public float getAttackDamageBonus() {
        return 2.0f;
    }

    @Override
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return BlockTags.INCORRECT_FOR_IRON_TOOL;
    }

    @Override
    public int getEnchantmentValue() {
        return 16;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(ModItems.BRONZE_INGOT.get());
    }
}

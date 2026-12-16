package com.abrinsky.castworks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Detects valid heat sources beneath a Brick Crucible and cooling neighbors around a Sand Flask.
 * Includes soft, dependency-free path checks for optional Create Blaze Burners and Encased Fans.
 */
public final class HeatSourceHelper {
    public record HeatInfo(double speedMultiplier, String label) {
        public static final HeatInfo NONE = new HeatInfo(0.0, "Unheated");

        public boolean isHeated() {
            return speedMultiplier > 0.0;
        }
    }

    private HeatSourceHelper() {
    }

    public static HeatInfo inspectHeatBelow(Level level, BlockPos cruciblePos) {
        BlockPos belowPos = cruciblePos.below();
        if (!level.isInWorldBounds(belowPos) || !level.isLoaded(belowPos)) {
            return HeatInfo.NONE;
        }
        BlockState below = level.getBlockState(belowPos);
        return evaluateHeatState(below);
    }

    public static HeatInfo evaluateHeatState(BlockState state) {
        if (state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE)) {
            if (state.hasProperty(CampfireBlock.LIT) && state.getValue(CampfireBlock.LIT)) {
                return new HeatInfo(1.0, "Campfire (1.0x)");
            }
            return HeatInfo.NONE;
        }
        if (state.is(Blocks.MAGMA_BLOCK)) {
            return new HeatInfo(1.5, "Magma Block (1.5x)");
        }
        if (state.getBlock() instanceof AbstractFurnaceBlock) {
            if (state.hasProperty(AbstractFurnaceBlock.LIT) && state.getValue(AbstractFurnaceBlock.LIT)) {
                return new HeatInfo(1.5, "Lit Furnace (1.5x)");
            }
            return HeatInfo.NONE;
        }
        if (state.is(Blocks.LAVA) || state.getFluidState().is(FluidTags.LAVA)) {
            return new HeatInfo(2.0, "Lava (2.0x)");
        }
        if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)) {
            return new HeatInfo(1.75, "Open Flame (1.75x)");
        }

        // Optional Create Blaze Burner hook with zero hard mod dependency
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if ("blaze_burner".equals(id.getPath())) {
            String stateStr = state.toString().toLowerCase();
            if (stateStr.contains("seething") || stateStr.contains("kindled") || stateStr.contains("fading") || stateStr.contains("smouldering")) {
                return new HeatInfo(2.5, "Blaze Burner (2.5x)");
            }
            return HeatInfo.NONE;
        }

        return HeatInfo.NONE;
    }

    public static boolean hasColdNeighbor(Level level, BlockPos flaskPos) {
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = flaskPos.relative(dir);
            if (!level.isInWorldBounds(neighborPos) || !level.isLoaded(neighborPos)) {
                continue;
            }
            BlockState neighbor = level.getBlockState(neighborPos);
            if (isColdBlock(neighbor)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isColdBlock(BlockState state) {
        if (state.getFluidState().is(FluidTags.WATER)) {
            return true;
        }
        if (state.is(Blocks.WATER)
                || state.is(Blocks.ICE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.WATER_CAULDRON)) {
            return true;
        }
        // Optional Create Encased Fan hook with zero hard mod dependency
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return "encased_fan".equals(id.getPath());
    }
}

package com.abrinsky.castworks.block;

import com.abrinsky.castworks.CastworksMod;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Block registrations for Castworks Wave 1.
 */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CastworksMod.MOD_ID);

    public static final DeferredBlock<BrickCrucibleBlock> BRICK_CRUCIBLE = BLOCKS.register(
            "brick_crucible",
            () -> new BrickCrucibleBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(BrickCrucibleBlock.LIT) ? 12 : 0))
    );

    public static final DeferredBlock<SandFlaskBlock> SAND_FLASK = BLOCKS.register(
            "sand_flask",
            () -> new SandFlaskBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.5f, 3.0f)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(SandFlaskBlock.STAGE) == FlaskStage.MOLTEN ? 11 : 0))
    );

    public static final DeferredBlock<ShakeoutGrateBlock> SHAKEOUT_GRATE = BLOCKS.register(
            "shakeout_grate",
            () -> new ShakeoutGrateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
                    .noOcclusion())
    );

    private ModBlocks() {
    }
}

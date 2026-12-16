package com.abrinsky.castworks.block;

import com.abrinsky.castworks.CastworksMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * BlockEntity registrations and item capability hooks for Castworks.
 */
public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CastworksMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BrickCrucibleBlockEntity>> BRICK_CRUCIBLE =
            BLOCK_ENTITIES.register("brick_crucible", () ->
                    BlockEntityType.Builder.of(BrickCrucibleBlockEntity::new, ModBlocks.BRICK_CRUCIBLE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SandFlaskBlockEntity>> SAND_FLASK =
            BLOCK_ENTITIES.register("sand_flask", () ->
                    BlockEntityType.Builder.of(SandFlaskBlockEntity::new, ModBlocks.SAND_FLASK.get()).build(null));

    private ModBlockEntities() {
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                BRICK_CRUCIBLE.get(),
                (crucible, side) -> crucible.itemHandler()
        );
    }
}

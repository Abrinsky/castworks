package com.abrinsky.castworks.item;

import com.abrinsky.castworks.CastworksMod;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Custom item data components for Castworks.
 */
public final class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CastworksMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<LadleContents>> LADLE_CONTENTS =
            DATA_COMPONENTS.register("ladle_contents", () ->
                    DataComponentType.<LadleContents>builder()
                            .persistent(LadleContents.CODEC)
                            .networkSynchronized(LadleContents.STREAM_CODEC)
                            .build()
            );

    private ModDataComponents() {
    }
}

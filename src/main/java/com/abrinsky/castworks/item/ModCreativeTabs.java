package com.abrinsky.castworks.item;

import com.abrinsky.castworks.CastworksMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Creative mode tab containing all Castworks blocks, patterns, tools, and cast parts.
 */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CastworksMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CASTWORKS_TAB =
            CREATIVE_TABS.register("castworks", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.castworks"))
                    .icon(() -> new ItemStack(ModItems.BRICK_CRUCIBLE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.BRICK_CRUCIBLE.get());
                        output.accept(ModItems.SAND_FLASK.get());
                        output.accept(ModItems.SHAKEOUT_GRATE.get());

                        output.accept(ModItems.GREEN_SAND.get());
                        output.accept(ModItems.CASTING_LADLE.get());

                        output.accept(ModItems.PATTERN_INGOT.get());
                        output.accept(ModItems.PATTERN_PICKAXE_HEAD.get());
                        output.accept(ModItems.PATTERN_AXE_HEAD.get());
                        output.accept(ModItems.PATTERN_SHOVEL_HEAD.get());
                        output.accept(ModItems.PATTERN_SWORD_BLADE.get());
                        output.accept(ModItems.PATTERN_PLATE.get());
                        output.accept(ModItems.PATTERN_GEAR.get());
                        output.accept(ModItems.PATTERN_HOPPER.get());

                        output.accept(ModItems.COPPER_NUGGET.get());
                        output.accept(ModItems.ZINC_INGOT.get());
                        output.accept(ModItems.ZINC_NUGGET.get());
                        output.accept(ModItems.BRASS_INGOT.get());
                        output.accept(ModItems.BRASS_NUGGET.get());
                        output.accept(ModItems.BRONZE_INGOT.get());
                        output.accept(ModItems.BRONZE_NUGGET.get());

                        output.accept(ModItems.COPPER_PLATE.get());
                        output.accept(ModItems.IRON_PLATE.get());
                        output.accept(ModItems.GOLD_PLATE.get());
                        output.accept(ModItems.ZINC_PLATE.get());
                        output.accept(ModItems.BRASS_PLATE.get());
                        output.accept(ModItems.BRONZE_PLATE.get());

                        output.accept(ModItems.COPPER_GEAR.get());
                        output.accept(ModItems.IRON_GEAR.get());
                        output.accept(ModItems.GOLD_GEAR.get());
                        output.accept(ModItems.ZINC_GEAR.get());
                        output.accept(ModItems.BRASS_GEAR.get());
                        output.accept(ModItems.BRONZE_GEAR.get());

                        output.accept(ModItems.IRON_PICKAXE_HEAD.get());
                        output.accept(ModItems.IRON_AXE_HEAD.get());
                        output.accept(ModItems.IRON_SHOVEL_HEAD.get());
                        output.accept(ModItems.IRON_SWORD_BLADE.get());

                        output.accept(ModItems.GOLD_PICKAXE_HEAD.get());
                        output.accept(ModItems.GOLD_AXE_HEAD.get());
                        output.accept(ModItems.GOLD_SHOVEL_HEAD.get());
                        output.accept(ModItems.GOLD_SWORD_BLADE.get());

                        output.accept(ModItems.BRONZE_PICKAXE_HEAD.get());
                        output.accept(ModItems.BRONZE_AXE_HEAD.get());
                        output.accept(ModItems.BRONZE_SHOVEL_HEAD.get());
                        output.accept(ModItems.BRONZE_SWORD_BLADE.get());

                        output.accept(ModItems.BRONZE_PICKAXE.get());
                        output.accept(ModItems.BRONZE_AXE.get());
                        output.accept(ModItems.BRONZE_SHOVEL.get());
                        output.accept(ModItems.BRONZE_SWORD.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}

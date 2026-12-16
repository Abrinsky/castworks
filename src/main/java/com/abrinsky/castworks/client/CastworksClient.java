package com.abrinsky.castworks.client;

import com.abrinsky.castworks.CastworksMod;
import com.abrinsky.castworks.item.CastingLadleItem;
import com.abrinsky.castworks.item.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * Client-side entrypoint for Castworks config UI and item model predicates.
 */
@Mod(value = CastworksMod.MOD_ID, dist = Dist.CLIENT)
public final class CastworksClient {
    public CastworksClient(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(CastworksClient::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(
                ModItems.CASTING_LADLE.get(),
                ResourceLocation.fromNamespaceAndPath(CastworksMod.MOD_ID, "filled"),
                (stack, level, entity, seed) -> CastingLadleItem.isFilled(stack) ? 1.0f : 0.0f
        ));
    }
}

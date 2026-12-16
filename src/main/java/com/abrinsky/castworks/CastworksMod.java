package com.abrinsky.castworks;

import com.abrinsky.castworks.block.ModBlockEntities;
import com.abrinsky.castworks.block.ModBlocks;
import com.abrinsky.castworks.client.CastworksClient;
import com.abrinsky.castworks.command.CastworksCommand;
import com.abrinsky.castworks.item.ModCreativeTabs;
import com.abrinsky.castworks.item.ModDataComponents;
import com.abrinsky.castworks.item.ModItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entrypoint for Castworks Wave 1 (Grounded Tactile Sand Foundry).
 */
@Mod(CastworksMod.MOD_ID)
public final class CastworksMod {
    public static final String MOD_ID = "castworks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public CastworksMod(IEventBus modEventBus, ModContainer modContainer) {
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.SERVER, CastworksConfig.SERVER_SPEC);

        modEventBus.addListener(ModBlockEntities::registerCapabilities);
        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            CastworksClient.init(modEventBus, modContainer);
        }
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        CastworksCommand.register(event.getDispatcher());
    }
}

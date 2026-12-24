package com.aetherforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(AetherForge.MOD_ID)
public class AetherForge {
    public static final String MOD_ID = "aetherforge";

    public AetherForge(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(ModCapabilities::register);
        modContainer.registerConfig(ModConfig.Type.COMMON, AetherConfig.SPEC);

        NeoForge.EVENT_BUS.addListener(ModEvents::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(ModEvents::onPlayerTick);
    }
}

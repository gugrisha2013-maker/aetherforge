package com.aetherforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AetherForge.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> AETHERFORGE_TAB =
            CREATIVE_TABS.register("aetherforge_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.aetherforge"))
                    .icon(() -> new ItemStack(ModItems.AETHER_STAFF.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.AETHER_CODEX.get());
                        output.accept(ModItems.AETHER_STAFF.get());
                        output.accept(ModItems.AETHER_BLADE.get());
                        output.accept(ModItems.AETHER_DRILL.get());
                        output.accept(ModItems.CHRONO_CHARM.get());
                        output.accept(ModItems.AETHER_HELMET.get());
                        output.accept(ModItems.AETHER_CHESTPLATE.get());
                        output.accept(ModItems.AETHER_LEGGINGS.get());
                        output.accept(ModItems.AETHER_BOOTS.get());
                        output.accept(ModItems.AETHER_CRYSTAL.get());
                        output.accept(ModItems.AETHER_INGOT.get());
                        output.accept(ModItems.SOUL_SHARD.get());
                        output.accept(ModItems.ESSENCE_FIRE.get());
                        output.accept(ModItems.ESSENCE_STORM.get());
                        output.accept(ModItems.ESSENCE_VITAL.get());
                        output.accept(ModItems.ESSENCE_VOID.get());
                        output.accept(ModItems.PHIAL_FIRE.get());
                        output.accept(ModItems.PHIAL_STORM.get());
                        output.accept(ModItems.PHIAL_VITAL.get());
                        output.accept(ModItems.PHIAL_VOID.get());
                        output.accept(ModItems.CHRONO_CORE.get());
                        output.accept(ModItems.AETHER_ORE.get());
                        output.accept(ModItems.DEEPSLATE_AETHER_ORE.get());
                        output.accept(ModItems.AETHER_COLLECTOR.get());
                        output.accept(ModItems.AETHER_PYLON.get());
                        output.accept(ModItems.AETHER_BATTERY.get());
                        output.accept(ModItems.AETHER_INFUSER.get());
                        output.accept(ModItems.RUNIC_FURNACE.get());
                        output.accept(ModItems.SOUL_EXTRACTOR.get());
                        output.accept(ModItems.CHRONO_COIL.get());
                        output.accept(ModItems.RIFT_ANCHOR.get());
                        output.accept(ModItems.AETHER_OBELISK.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}

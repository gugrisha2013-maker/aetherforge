package com.aetherforge;

import com.aetherforge.blockentity.AbstractAetherBlockEntity;
import com.aetherforge.blockentity.RunicFurnaceBlockEntity;
import com.aetherforge.blockentity.SoulExtractorBlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class ModCapabilities {
    public static void register(RegisterCapabilitiesEvent event) {
        // Expose Forge Energy (FE) on Aether network blocks for compatibility with Mekanism/Thermal/Create/etc.
        registerEnergy(event, ModBlockEntities.AETHER_COLLECTOR.get());
        registerEnergy(event, ModBlockEntities.AETHER_PYLON.get());
        registerEnergy(event, ModBlockEntities.AETHER_BATTERY.get());
        registerEnergy(event, ModBlockEntities.RUNIC_FURNACE.get());
        registerEnergy(event, ModBlockEntities.SOUL_EXTRACTOR.get());
        registerEnergy(event, ModBlockEntities.CHRONO_COIL.get());
        registerEnergy(event, ModBlockEntities.RIFT_ANCHOR.get());
        registerEnergy(event, ModBlockEntities.AETHER_OBELISK.get());

        // Expose ItemHandlers for hopper/pipe automation
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.RUNIC_FURNACE.get(),
                (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.SOUL_EXTRACTOR.get(),
                (be, side) -> be.getItemHandler());
    }

    private static <T extends AbstractAetherBlockEntity> void registerEnergy(
            RegisterCapabilitiesEvent event, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, type, (be, side) -> asForgeEnergy(be));
    }

    private static IEnergyStorage asForgeEnergy(AbstractAetherBlockEntity node) {
        return new IEnergyStorage() {
            private int ratio() {
                return Math.max(1, AetherConfig.FE_PER_AETHER.get());
            }

            @Override
            public int receiveEnergy(int maxReceive, boolean simulate) {
                int aetherIn = maxReceive / ratio();
                return node.receiveAether(aetherIn, simulate) * ratio();
            }

            @Override
            public int extractEnergy(int maxExtract, boolean simulate) {
                int aetherOut = maxExtract / ratio();
                return node.extractAether(aetherOut, simulate) * ratio();
            }

            @Override
            public int getEnergyStored() {
                return node.getAether() * ratio();
            }

            @Override
            public int getMaxEnergyStored() {
                return node.getMaxAether() * ratio();
            }

            @Override
            public boolean canExtract() {
                return node.canExtractAether();
            }

            @Override
            public boolean canReceive() {
                return node.canReceiveAether();
            }
        };
    }

    private ModCapabilities() {}
}

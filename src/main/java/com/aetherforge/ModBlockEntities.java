package com.aetherforge;

import com.aetherforge.blockentity.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AetherForge.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AetherCollectorBlockEntity>> AETHER_COLLECTOR =
            BLOCK_ENTITIES.register("aether_collector",
                    () -> BlockEntityType.Builder.of(AetherCollectorBlockEntity::new, ModBlocks.AETHER_COLLECTOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AetherPylonBlockEntity>> AETHER_PYLON =
            BLOCK_ENTITIES.register("aether_pylon",
                    () -> BlockEntityType.Builder.of(AetherPylonBlockEntity::new, ModBlocks.AETHER_PYLON.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RunicFurnaceBlockEntity>> RUNIC_FURNACE =
            BLOCK_ENTITIES.register("runic_furnace",
                    () -> BlockEntityType.Builder.of(RunicFurnaceBlockEntity::new, ModBlocks.RUNIC_FURNACE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulExtractorBlockEntity>> SOUL_EXTRACTOR =
            BLOCK_ENTITIES.register("soul_extractor",
                    () -> BlockEntityType.Builder.of(SoulExtractorBlockEntity::new, ModBlocks.SOUL_EXTRACTOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChronoCoilBlockEntity>> CHRONO_COIL =
            BLOCK_ENTITIES.register("chrono_coil",
                    () -> BlockEntityType.Builder.of(ChronoCoilBlockEntity::new, ModBlocks.CHRONO_COIL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RiftAnchorBlockEntity>> RIFT_ANCHOR =
            BLOCK_ENTITIES.register("rift_anchor",
                    () -> BlockEntityType.Builder.of(RiftAnchorBlockEntity::new, ModBlocks.RIFT_ANCHOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AetherObeliskBlockEntity>> AETHER_OBELISK =
            BLOCK_ENTITIES.register("aether_obelisk",
                    () -> BlockEntityType.Builder.of(AetherObeliskBlockEntity::new, ModBlocks.AETHER_OBELISK.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AetherBatteryBlockEntity>> AETHER_BATTERY =
            BLOCK_ENTITIES.register("aether_battery",
                    () -> BlockEntityType.Builder.of(AetherBatteryBlockEntity::new, ModBlocks.AETHER_BATTERY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AetherInfuserBlockEntity>> AETHER_INFUSER =
            BLOCK_ENTITIES.register("aether_infuser",
                    () -> BlockEntityType.Builder.of(AetherInfuserBlockEntity::new, ModBlocks.AETHER_INFUSER.get()).build(null));

    private ModBlockEntities() {}
}

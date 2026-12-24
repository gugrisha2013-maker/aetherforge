package com.aetherforge;

import com.aetherforge.block.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AetherForge.MOD_ID);

    private static BlockBehaviour.Properties machineProps(int lightLevel) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PURPLE)
                .strength(3.0f, 6.0f)
                .sound(SoundType.AMETHYST)
                .requiresCorrectToolForDrops()
                .lightLevel(state -> lightLevel);
    }

    public static final DeferredBlock<Block> AETHER_COLLECTOR = BLOCKS.register(
            "aether_collector", () -> new AetherCollectorBlock(machineProps(9)));

    public static final DeferredBlock<Block> AETHER_PYLON = BLOCKS.register(
            "aether_pylon", () -> new AetherPylonBlock(machineProps(12)));

    public static final DeferredBlock<Block> RUNIC_FURNACE = BLOCKS.register(
            "runic_furnace", () -> new RunicFurnaceBlock(machineProps(10)));

    public static final DeferredBlock<Block> SOUL_EXTRACTOR = BLOCKS.register(
            "soul_extractor", () -> new SoulExtractorBlock(machineProps(8)));

    public static final DeferredBlock<Block> CHRONO_COIL = BLOCKS.register(
            "chrono_coil", () -> new ChronoCoilBlock(machineProps(13)));

    public static final DeferredBlock<Block> RIFT_ANCHOR = BLOCKS.register(
            "rift_anchor", () -> new RiftAnchorBlock(machineProps(11)));

    public static final DeferredBlock<Block> AETHER_OBELISK = BLOCKS.register(
            "aether_obelisk", () -> new AetherObeliskBlock(machineProps(10)));

    public static final DeferredBlock<Block> AETHER_BATTERY = BLOCKS.register(
            "aether_battery", () -> new AetherBatteryBlock(machineProps(8)));

    public static final DeferredBlock<Block> AETHER_INFUSER = BLOCKS.register(
            "aether_infuser", () -> new AetherInfuserBlock(machineProps(10)));

    public static final DeferredBlock<Block> AETHER_ORE = BLOCKS.register(
            "aether_ore", () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0f, 3.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 6)));

    public static final DeferredBlock<Block> DEEPSLATE_AETHER_ORE = BLOCKS.register(
            "deepslate_aether_ore", () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5f, 3.0f)
                    .sound(SoundType.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 7)));

    private ModBlocks() {}
}

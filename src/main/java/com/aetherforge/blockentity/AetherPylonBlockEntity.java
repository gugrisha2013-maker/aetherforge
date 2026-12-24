package com.aetherforge.blockentity;

import com.aetherforge.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class AetherPylonBlockEntity extends AbstractAetherBlockEntity {
    public AetherPylonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AETHER_PYLON.get(), pos, state, 4000, true, true);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AetherPylonBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        be.tickCounter++;

        boolean drawBeam = (be.tickCounter % 10 == 0);
        be.pushAetherToLinks(serverLevel, 60, drawBeam);
    }
}

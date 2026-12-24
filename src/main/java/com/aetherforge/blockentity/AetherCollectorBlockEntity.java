package com.aetherforge.blockentity;

import com.aetherforge.AetherConfig;
import com.aetherforge.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class AetherCollectorBlockEntity extends AbstractAetherBlockEntity {
    public AetherCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AETHER_COLLECTOR.get(), pos, state, 5000, false, true);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AetherCollectorBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        be.tickCounter++;

        int gen = AetherConfig.COLLECTOR_BASE_GEN.get(); // Base Aether per tick
        if (serverLevel.canSeeSky(pos.above())) gen += AetherConfig.COLLECTOR_SKY_BONUS.get();
        if (serverLevel.isNight()) gen += AetherConfig.COLLECTOR_NIGHT_BONUS.get(); // Stronger Aether flow under moonlight
        if (pos.getY() >= 90) gen += 4;

        // Bonus for nearby amethyst blocks/clusters
        for (Direction d : Direction.values()) {
            BlockState adj = serverLevel.getBlockState(pos.relative(d));
            if (adj.is(Blocks.AMETHYST_BLOCK) || adj.is(Blocks.AMETHYST_CLUSTER) || adj.is(Blocks.BUDDING_AMETHYST)) {
                gen += 5;
            }
        }

        if (be.aether < be.maxAether) {
            be.aether = Math.min(be.maxAether, be.aether + gen);
            be.setChanged();
        }

        boolean drawBeam = (be.tickCounter % 10 == 0);
        be.pushAetherToLinks(serverLevel, 40, drawBeam);

        if (be.tickCounter % 20 == 0) {
            serverLevel.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5,
                    3, 0.25, 0.15, 0.25, 0.05);
        }
    }
}

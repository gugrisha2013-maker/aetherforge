package com.aetherforge.blockentity;

import com.aetherforge.AetherConfig;
import com.aetherforge.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

public class ChronoCoilBlockEntity extends AbstractAetherBlockEntity {
    private static final int RADIUS = 4;
    private static final int COST_PER_PULSE = 20;
    private static final int EXTRA_TICKS = 3;
    private static final DustParticleOptions CHRONO_DUST =
            new DustParticleOptions(new Vector3f(0.45f, 0.95f, 0.85f), 0.9f);

    public ChronoCoilBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHRONO_COIL.get(), pos, state, 8000, true, false);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ChronoCoilBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        be.tickCounter++;

        if (be.tickCounter % 5 != 0) return;
        if (!be.consumeInternal(COST_PER_PULSE)) return;

        int r = AetherConfig.CHRONO_RADIUS.get();
        BlockPos min = pos.offset(-r, -1, -r);
        BlockPos max = pos.offset(r, 2, r);

        for (BlockPos target : BlockPos.betweenClosed(min, max)) {
            if (target.equals(pos)) continue;
            BlockState tState = serverLevel.getBlockState(target);
            if (tState.isAir()) continue;

            if (tState.isRandomlyTicking() && serverLevel.random.nextFloat() < 0.25f) {
                tState.randomTick(serverLevel, target.immutable(), serverLevel.random);
            }

            BlockEntity tBe = serverLevel.getBlockEntity(target);
            if (tBe != null && !(tBe instanceof ChronoCoilBlockEntity)) {
                accelerateBlockEntity(serverLevel, target.immutable(), tState, tBe);
            }
        }

        if (be.tickCounter % 15 == 0) {
            double angle = (be.tickCounter * 0.25);
            double px = pos.getX() + 0.5 + Math.cos(angle) * 1.4;
            double pz = pos.getZ() + 0.5 + Math.sin(angle) * 1.4;
            serverLevel.sendParticles(CHRONO_DUST, px, pos.getY() + 0.85, pz, 2, 0.05, 0.08, 0.05, 0.0);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> void accelerateBlockEntity(ServerLevel level, BlockPos pos, BlockState state, BlockEntity be) {
        BlockEntityTicker<T> ticker = state.getTicker(level, (BlockEntityType<T>) be.getType());
        if (ticker == null) return;
        for (int i = 0; i < EXTRA_TICKS; i++) {
            ticker.tick(level, pos, state, (T) be);
        }
    }
}

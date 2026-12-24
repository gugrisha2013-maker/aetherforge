package com.aetherforge.blockentity;

import com.aetherforge.AetherConfig;
import com.aetherforge.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Comparator;
import java.util.List;

public class AetherObeliskBlockEntity extends AbstractAetherBlockEntity {
    private static final double RANGE = 10.0;
    private static final int SHOT_COST = 80;
    private static final float DAMAGE = 6.0f;
    private static final DustParticleOptions ZAP_DUST =
            new DustParticleOptions(new Vector3f(0.4f, 0.98f, 1.0f), 1.3f);

    public AetherObeliskBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AETHER_OBELISK.get(), pos, state, 5000, true, false);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AetherObeliskBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        be.tickCounter++;
        if (be.tickCounter % 20 != 0) return;
        if (be.aether < SHOT_COST) return;

        AABB box = new AABB(pos).inflate(AetherConfig.OBELISK_RANGE.get());
        List<Monster> targets = serverLevel.getEntitiesOfClass(Monster.class, box, Monster::isAlive);
        if (targets.isEmpty()) return;

        Vec3 origin = Vec3.atCenterOf(pos).add(0, 0.6, 0);
        Monster target = targets.stream()
                .min(Comparator.comparingDouble(m -> m.distanceToSqr(origin)))
                .orElse(null);
        if (target == null) return;

        be.consumeInternal(SHOT_COST);
        Vec3 hit = target.position().add(0, target.getBbHeight() * 0.6, 0);
        int steps = Math.max(8, (int) (origin.distanceTo(hit) * 3));
        for (int i = 1; i <= steps; i++) {
            Vec3 p = origin.lerp(hit, i / (double) steps);
            serverLevel.sendParticles(ZAP_DUST, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
        }

        target.hurt(serverLevel.damageSources().magic(), AetherConfig.OBELISK_DAMAGE.get().floatValue());
        serverLevel.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.45f, 1.9f);
    }
}

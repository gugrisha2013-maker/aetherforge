package com.aetherforge;

import com.aetherforge.blockentity.SoulExtractorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

public final class ModEvents {
    private static final int RADIUS = 8;

    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.isCanceled()) return;
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player) return;
        if (!(entity.level() instanceof ServerLevel serverLevel)) return;

        BlockPos origin = entity.blockPosition();
        BlockPos min = origin.offset(-RADIUS, -4, -RADIUS);
        BlockPos max = origin.offset(RADIUS, 4, RADIUS);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockEntity be = serverLevel.getBlockEntity(pos);
            if (be instanceof SoulExtractorBlockEntity extractor) {
                extractor.absorbSoul(serverLevel, entity);
                break; // One extractor claims each soul
            }
        }
    }

    private ModEvents() {}
}

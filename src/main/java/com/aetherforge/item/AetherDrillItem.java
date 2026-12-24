package com.aetherforge.item;

import com.aetherforge.ModArmorMaterials;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class AetherDrillItem extends PickaxeItem {
    private static final ThreadLocal<Boolean> MINING_3X3 = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public AetherDrillItem(Properties properties) {
        super(ModArmorMaterials.AETHER_TIER, properties.attributes(
                PickaxeItem.createAttributes(ModArmorMaterials.AETHER_TIER, 1.0f, -2.8f)));
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        boolean result = super.mineBlock(stack, level, state, pos, entity);
        if (!level.isClientSide && !MINING_3X3.get() && entity instanceof ServerPlayer player && !player.isShiftKeyDown()) {
            MINING_3X3.set(true);
            try {
                Direction face = resolveHitFace(player);
                for (int a = -1; a <= 1; a++) {
                    for (int b = -1; b <= 1; b++) {
                        if (a == 0 && b == 0) continue;
                        BlockPos target = switch (face.getAxis()) {
                            case Y -> pos.offset(a, 0, b);
                            case X -> pos.offset(0, a, b);
                            case Z -> pos.offset(a, b, 0);
                        };
                        BlockState tState = level.getBlockState(target);
                        if (tState.isAir() || tState.getDestroySpeed(level, target) < 0) continue;
                        if (stack.isCorrectToolForDrops(tState)) {
                            player.gameMode.destroyBlock(target);
                        }
                    }
                }
            } finally {
                MINING_3X3.set(false);
            }
        }
        return result;
    }

    private static Direction resolveHitFace(ServerPlayer player) {
        HitResult hit = player.pick(5.0, 0.0f, false);
        if (hit instanceof BlockHitResult bhr) {
            return bhr.getDirection();
        }
        return Direction.orderedByNearest(player)[0];
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.aetherforge.drill").withStyle(ChatFormatting.AQUA));
    }
}

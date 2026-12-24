package com.aetherforge.item;

import com.aetherforge.ModArmorMaterials;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

public class AetherBladeItem extends SwordItem {
    private static final DustParticleOptions ARC = new DustParticleOptions(new Vector3f(0.28f, 0.94f, 1.0f), 1.1f);

    public AetherBladeItem(Properties properties) {
        super(ModArmorMaterials.AETHER_TIER, properties.attributes(
                SwordItem.createAttributes(ModArmorMaterials.AETHER_TIER, 3, -2.2f)));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel serverLevel) {
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
            target.hurt(serverLevel.damageSources().magic(), 2.5f);
            serverLevel.sendParticles(ARC, target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(),
                    10, 0.3, 0.3, 0.3, 0.04);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.pass(stack);

        // Aether Dash forward
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.x * 1.45, Math.max(0.25, look.y * 0.6 + 0.2), look.z * 1.45);
        player.hurtMarked = true;
        player.fallDistance = 0f;

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ARC, player.getX(), player.getY() + 1.0, player.getZ(), 18, 0.35, 0.45, 0.35, 0.08);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.5f, 1.6f);
        player.getCooldowns().addCooldown(this, 60);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.aetherforge.blade").withStyle(ChatFormatting.AQUA));
    }
}

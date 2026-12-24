package com.aetherforge;

import com.aetherforge.blockentity.SoulExtractorBlockEntity;
import com.aetherforge.item.ChronoCharmItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Vector3f;

public final class ModEvents {
    private static final int RADIUS = 8;
    private static final DustParticleOptions REWIND_DUST =
            new DustParticleOptions(new Vector3f(0.75f, 0.45f, 1.0f), 1.5f);

    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.isCanceled()) return;
        LivingEntity entity = event.getEntity();

        // Chrono Charm death-rewind save for players
        if (entity instanceof Player player && !player.level().isClientSide) {
            if (!player.getCooldowns().isOnCooldown(ModItems.CHRONO_CHARM.get()) && hasChronoCharm(player)) {
                event.setCanceled(true);
                player.setHealth(Math.max(8.0f, player.getMaxHealth() * 0.4f));
                player.removeAllEffects();
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 2));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 2));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
                player.getCooldowns().addCooldown(ModItems.CHRONO_CHARM.get(), ChronoCharmItem.COOLDOWN_TICKS);

                if (player.level() instanceof ServerLevel sl) {
                    sl.sendParticles(REWIND_DUST, player.getX(), player.getY() + 1.0, player.getZ(),
                            40, 0.6, 0.8, 0.6, 0.08);
                    sl.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.9f, 1.25f);
                }
                player.displayClientMessage(
                        Component.translatable("msg.aetherforge.chrono_saved").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD),
                        true);
                return;
            }
            return;
        }

        if (!(entity.level() instanceof ServerLevel serverLevel)) return;

        BlockPos origin = entity.blockPosition();
        BlockPos min = origin.offset(-RADIUS, -4, -RADIUS);
        BlockPos max = origin.offset(RADIUS, 4, RADIUS);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockEntity be = serverLevel.getBlockEntity(pos);
            if (be instanceof SoulExtractorBlockEntity extractor) {
                extractor.absorbSoul(serverLevel, entity);
                break;
            }
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        if (player.tickCount % 40 != 0) return;

        if (isWearingFullAetherArmor(player)) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0, true, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 80, 0, true, false, false));
            if (player.tickCount % 120 == 0 && player.getHealth() < player.getMaxHealth()) {
                player.heal(1.0f);
            }
        }
    }

    private static boolean hasChronoCharm(Player player) {
        if (player.getOffhandItem().is(ModItems.CHRONO_CHARM.get())) return true;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(ModItems.CHRONO_CHARM.get())) return true;
        }
        return false;
    }

    private static boolean isWearingFullAetherArmor(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.AETHER_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.AETHER_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.AETHER_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.AETHER_BOOTS.get());
    }

    private ModEvents() {}
}

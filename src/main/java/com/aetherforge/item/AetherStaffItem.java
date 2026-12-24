package com.aetherforge.item;

import com.aetherforge.ModBlocks;
import com.aetherforge.blockentity.AbstractAetherBlockEntity;
import com.aetherforge.blockentity.RiftAnchorBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.context.UseOnContext;
import org.joml.Vector3f;

import java.util.List;
import java.util.Optional;

public class AetherStaffItem extends Item {
    private static final String TAG_LINK_POS = "LinkPos";
    private static final String TAG_LINK_DIM = "LinkDim";
    private static final String TAG_LINK_RIFT = "LinkRift";
    private static final DustParticleOptions BOLT_DUST = new DustParticleOptions(new Vector3f(0.25f, 0.92f, 1.0f), 1.3f);
    private static final DustParticleOptions STASIS_DUST = new DustParticleOptions(new Vector3f(0.70f, 0.45f, 1.0f), 1.4f);

    public AetherStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;
        BlockPos pos = ctx.getClickedPos();
        BlockEntity be = level.getBlockEntity(pos);
        ItemStack stack = ctx.getItemInHand();

        if (!(be instanceof AbstractAetherBlockEntity node)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) return InteractionResult.SUCCESS;

        // Shift + Right-Click -> Inspect node status
        if (player.isShiftKeyDown()) {
            player.displayClientMessage(node.getStatusMessage(), true);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.6f, 1.3f);
            return InteractionResult.SUCCESS;
        }

        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();

        // Special two-way cross-dimension link for Rift Anchors
        if (be instanceof RiftAnchorBlockEntity targetRift) {
            if (tag.getBoolean(TAG_LINK_RIFT) && tag.contains(TAG_LINK_POS)) {
                BlockPos srcPos = BlockPos.of(tag.getLong(TAG_LINK_POS));
                String srcDim = tag.getString(TAG_LINK_DIM);
                String targetDim = level.dimension().location().toString();

                if (srcPos.equals(pos) && srcDim.equals(targetDim)) {
                    clearLink(stack);
                    player.displayClientMessage(Component.translatable("msg.aetherforge.link_cleared").withStyle(ChatFormatting.YELLOW), true);
                    return InteractionResult.SUCCESS;
                }

                targetRift.setPartner(srcPos, srcDim);
                if (level instanceof ServerLevel serverLevel) {
                    var srcLevel = RiftAnchorBlockEntity.findLevel(serverLevel.getServer(), srcDim);
                    if (srcLevel != null && srcLevel.getBlockEntity(srcPos) instanceof RiftAnchorBlockEntity srcRift) {
                        srcRift.setPartner(pos, targetDim);
                    }
                }
                clearLink(stack);
                player.displayClientMessage(Component.translatable("msg.aetherforge.rift_linked", pos.toShortString()).withStyle(ChatFormatting.LIGHT_PURPLE), true);
                level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7f, 1.4f);
            } else {
                tag.putLong(TAG_LINK_POS, pos.asLong());
                tag.putString(TAG_LINK_DIM, level.dimension().location().toString());
                tag.putBoolean(TAG_LINK_RIFT, true);
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                player.displayClientMessage(Component.translatable("msg.aetherforge.link_started", pos.toShortString()).withStyle(ChatFormatting.LIGHT_PURPLE), true);
                level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.7f, 1.2f);
            }
            return InteractionResult.SUCCESS;
        }

        // Standard Aether beam link (Collector/Pylon -> Pylon/Machine)
        if (tag.contains(TAG_LINK_POS) && !tag.getBoolean(TAG_LINK_RIFT)) {
            BlockPos srcPos = BlockPos.of(tag.getLong(TAG_LINK_POS));
            if (srcPos.equals(pos)) {
                clearLink(stack);
                player.displayClientMessage(Component.translatable("msg.aetherforge.link_cleared").withStyle(ChatFormatting.YELLOW), true);
                return InteractionResult.SUCCESS;
            }
            BlockEntity srcBe = level.getBlockEntity(srcPos);
            if (!(srcBe instanceof AbstractAetherBlockEntity srcNode) || !srcNode.canExtractAether()) {
                clearLink(stack);
                player.displayClientMessage(Component.translatable("msg.aetherforge.link_invalid").withStyle(ChatFormatting.RED), true);
                return InteractionResult.SUCCESS;
            }
            if (srcPos.distSqr(pos) > AbstractAetherBlockEntity.MAX_LINK_RANGE * AbstractAetherBlockEntity.MAX_LINK_RANGE) {
                player.displayClientMessage(Component.translatable("msg.aetherforge.link_too_far", AbstractAetherBlockEntity.MAX_LINK_RANGE).withStyle(ChatFormatting.RED), true);
                return InteractionResult.SUCCESS;
            }
            if (!node.canReceiveAether()) {
                player.displayClientMessage(Component.translatable("msg.aetherforge.link_not_receiver").withStyle(ChatFormatting.RED), true);
                return InteractionResult.SUCCESS;
            }

            boolean added = srcNode.toggleLink(pos);
            clearLink(stack);
            if (added) {
                player.displayClientMessage(Component.translatable("msg.aetherforge.link_connected", pos.toShortString()).withStyle(ChatFormatting.AQUA), true);
                level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.6f, 1.5f);
            } else {
                player.displayClientMessage(Component.translatable("msg.aetherforge.link_removed", pos.toShortString()).withStyle(ChatFormatting.YELLOW), true);
                level.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 0.6f, 0.9f);
            }
            return InteractionResult.SUCCESS;
        }

        if (node.canExtractAether()) {
            tag.putLong(TAG_LINK_POS, pos.asLong());
            tag.putString(TAG_LINK_DIM, level.dimension().location().toString());
            tag.putBoolean(TAG_LINK_RIFT, false);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            player.displayClientMessage(Component.translatable("msg.aetherforge.link_started", pos.toShortString()).withStyle(ChatFormatting.AQUA), true);
            level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.6f, 1.4f);
        } else {
            player.displayClientMessage(node.getStatusMessage(), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        Level level = player.level();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResult.PASS;

        // Chrono Stasis: freeze target mob for 4 seconds
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 10));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 5));
        target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 80, 5));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
        target.setDeltaMovement(Vec3.ZERO);
        target.hurtMarked = true;

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(STASIS_DUST, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 24, 0.5, 0.6, 0.5, 0.02);
        }
        level.playSound(null, target.blockPosition(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 0.8f, 1.3f);
        player.getCooldowns().addCooldown(this, 60);
        player.displayClientMessage(Component.translatable("msg.aetherforge.stasis_applied").withStyle(ChatFormatting.LIGHT_PURPLE), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.pass(stack);

        ServerLevel serverLevel = (ServerLevel) level;

        // Shift + RMB in air: Ore Ping (scan radius 10 for Aether/Diamond/Ancient Debris)
        if (player.isShiftKeyDown()) {
            BlockPos center = player.blockPosition();
            int r = 10;
            int found = 0;
            for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
                BlockState s = serverLevel.getBlockState(p);
                if (s.is(ModBlocks.AETHER_ORE.get()) || s.is(ModBlocks.DEEPSLATE_AETHER_ORE.get())
                        || s.is(Blocks.DIAMOND_ORE) || s.is(Blocks.DEEPSLATE_DIAMOND_ORE)
                        || s.is(Blocks.ANCIENT_DEBRIS)) {
                    found++;
                    if (found <= 12) {
                        Vec3 dirToOre = Vec3.atCenterOf(p).subtract(player.getEyePosition()).normalize();
                        Vec3 marker = player.getEyePosition().add(dirToOre.scale(2.6));
                        serverLevel.sendParticles(STASIS_DUST, marker.x, marker.y, marker.z, 4, 0.05, 0.05, 0.05, 0.01);
                    }
                }
            }
            player.displayClientMessage(Component.translatable("msg.aetherforge.ore_ping", found)
                    .withStyle(found > 0 ? ChatFormatting.AQUA : ChatFormatting.GRAY), true);
            level.playSound(null, center, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, found > 0 ? 1.7f : 0.8f);
            player.getCooldowns().addCooldown(this, 40);
            return InteractionResultHolder.success(stack);
        }

        // Fire an Aether beam ray up to 18 blocks
        Vec3 start = player.getEyePosition();
        Vec3 dir = player.getLookAngle();
        double maxDist = 18.0;
        Vec3 end = start.add(dir.scale(maxDist));

        AABB searchBox = player.getBoundingBox().expandTowards(dir.scale(maxDist)).inflate(1.0);
        LivingEntity hitEntity = null;
        double bestDist = maxDist;

        for (Entity e : level.getEntities(player, searchBox, ent -> ent instanceof LivingEntity && ent.isAlive())) {
            AABB box = e.getBoundingBox().inflate(0.35);
            Optional<Vec3> hit = box.clip(start, end);
            if (hit.isPresent()) {
                double d = start.distanceTo(hit.get());
                if (d < bestDist) {
                    bestDist = d;
                    hitEntity = (LivingEntity) e;
                }
            }
        }

        Vec3 beamEnd = start.add(dir.scale(bestDist));
        int steps = (int) (bestDist * 3);
        for (int i = 1; i <= steps; i++) {
            Vec3 p = start.lerp(beamEnd, i / (double) Math.max(steps, 1));
            serverLevel.sendParticles(BOLT_DUST, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
        }

        if (hitEntity != null) {
            hitEntity.hurt(level.damageSources().magic(), 7.0f);
            hitEntity.push(dir.x * 0.6, 0.25, dir.z * 0.6);
            serverLevel.sendParticles(BOLT_DUST, beamEnd.x, beamEnd.y, beamEnd.z, 16, 0.25, 0.25, 0.25, 0.05);
            level.playSound(null, hitEntity.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.5f, 1.8f);
        } else {
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.6f, 1.6f);
        }

        player.getCooldowns().addCooldown(this, 18);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.aetherforge.staff_1").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.aetherforge.staff_2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.aetherforge.staff_3").withStyle(ChatFormatting.LIGHT_PURPLE));
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.contains(TAG_LINK_POS)) {
            BlockPos pos = BlockPos.of(tag.getLong(TAG_LINK_POS));
            tooltip.add(Component.translatable("tooltip.aetherforge.staff_linking", pos.toShortString()).withStyle(ChatFormatting.YELLOW));
        }
    }

    private void clearLink(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.remove(TAG_LINK_POS);
        tag.remove(TAG_LINK_DIM);
        tag.remove(TAG_LINK_RIFT);
        if (tag.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
        } else {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
    }
}

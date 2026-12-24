package com.aetherforge.blockentity;

import com.aetherforge.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RiftAnchorBlockEntity extends AbstractAetherBlockEntity {
    public static final int TELEPORT_COST = 300;

    private BlockPos partnerPos = null;
    private String partnerDim = null;

    public RiftAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RIFT_ANCHOR.get(), pos, state, 6000, true, false);
    }

    public void setPartner(BlockPos pos, String dimId) {
        this.partnerPos = pos;
        this.partnerDim = dimId;
        setChanged();
        sync();
    }

    public boolean tryTeleport(ServerPlayer player) {
        if (partnerPos == null || partnerDim == null) {
            player.displayClientMessage(Component.translatable("msg.aetherforge.rift_unlinked"), true);
            return false;
        }
        if (aether < TELEPORT_COST) {
            player.displayClientMessage(Component.translatable("msg.aetherforge.rift_no_aether", aether, TELEPORT_COST), true);
            return false;
        }
        ServerLevel targetLevel = findLevel(player.server, partnerDim);
        if (targetLevel == null) {
            player.displayClientMessage(Component.translatable("msg.aetherforge.rift_missing"), true);
            return false;
        }

        consumeInternal(TELEPORT_COST);
        ServerLevel originLevel = player.serverLevel();
        originLevel.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 28, 0.4, 0.7, 0.4, 0.25);
        originLevel.playSound(null, worldPosition, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.0f);

        player.teleportTo(targetLevel, partnerPos.getX() + 0.5, partnerPos.getY() + 1.05, partnerPos.getZ() + 0.5,
                player.getYRot(), player.getXRot());

        targetLevel.sendParticles(ParticleTypes.PORTAL, partnerPos.getX() + 0.5, partnerPos.getY() + 1.2, partnerPos.getZ() + 0.5, 28, 0.4, 0.7, 0.4, 0.25);
        targetLevel.playSound(null, partnerPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.2f);
        return true;
    }

    public static ServerLevel findLevel(MinecraftServer server, String dimId) {
        if (dimId == null || dimId.isEmpty()) return null;
        ResourceLocation rl = ResourceLocation.tryParse(dimId);
        if (rl == null) return null;
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, rl));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RiftAnchorBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        be.tickCounter++;
        if (be.partnerPos != null && be.tickCounter % 15 == 0) {
            serverLevel.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5,
                    3, 0.25, 0.2, 0.25, 0.15);
        }
    }

    @Override
    public Component getStatusMessage() {
        String pText = partnerPos == null ? "-" : (partnerPos.toShortString() + " (" + partnerDim + ")");
        return Component.translatable("msg.aetherforge.rift_status", aether, maxAether, pText);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (partnerPos != null && partnerDim != null) {
            tag.putLong("PartnerPos", partnerPos.asLong());
            tag.putString("PartnerDim", partnerDim);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("PartnerPos") && tag.contains("PartnerDim")) {
            partnerPos = BlockPos.of(tag.getLong("PartnerPos"));
            partnerDim = tag.getString("PartnerDim");
        } else {
            partnerPos = null;
            partnerDim = null;
        }
    }
}

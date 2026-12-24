package com.aetherforge.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public abstract class AbstractAetherBlockEntity extends BlockEntity {
    public static final int MAX_LINK_RANGE = 16;
    public static final int MAX_LINKS = 4;

    protected static final DustParticleOptions BEAM_DUST =
            new DustParticleOptions(new Vector3f(0.20f, 0.90f, 1.0f), 0.75f);

    protected int aether = 0;
    protected final int maxAether;
    protected final boolean canReceive;
    protected final boolean canExtract;
    protected final List<BlockPos> links = new ArrayList<>();
    protected int tickCounter = 0;

    protected AbstractAetherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                        int maxAether, boolean canReceive, boolean canExtract) {
        super(type, pos, state);
        this.maxAether = maxAether;
        this.canReceive = canReceive;
        this.canExtract = canExtract;
    }

    public int getAether() {
        return aether;
    }

    public int getMaxAether() {
        return maxAether;
    }

    public boolean canReceiveAether() {
        return canReceive;
    }

    public boolean canExtractAether() {
        return canExtract;
    }

    public int receiveAether(int amount, boolean simulate) {
        if (!canReceive || amount <= 0) return 0;
        int accepted = Math.min(amount, maxAether - aether);
        if (!simulate && accepted > 0) {
            aether += accepted;
            setChanged();
        }
        return accepted;
    }

    public int extractAether(int amount, boolean simulate) {
        if (!canExtract || amount <= 0) return 0;
        int extracted = Math.min(amount, aether);
        if (!simulate && extracted > 0) {
            aether -= extracted;
            setChanged();
        }
        return extracted;
    }

    protected boolean consumeInternal(int amount) {
        if (aether < amount) return false;
        aether -= amount;
        setChanged();
        return true;
    }

    public List<BlockPos> getLinks() {
        return links;
    }

    /** Adds link if absent (returns true), or removes if already present (returns false). */
    public boolean toggleLink(BlockPos target) {
        if (links.remove(target)) {
            setChanged();
            sync();
            return false;
        }
        if (links.size() >= MAX_LINKS) {
            links.remove(0);
        }
        links.add(target);
        setChanged();
        sync();
        return true;
    }

    protected void pushAetherToLinks(ServerLevel serverLevel, int ratePerLink, boolean drawBeams) {
        if (links.isEmpty()) return;
        Iterator<BlockPos> it = links.iterator();
        boolean changed = false;
        while (it.hasNext()) {
            BlockPos targetPos = it.next();
            if (!serverLevel.isLoaded(targetPos)) continue;
            if (worldPosition.distSqr(targetPos) > MAX_LINK_RANGE * MAX_LINK_RANGE) {
                it.remove();
                changed = true;
                continue;
            }
            BlockEntity be = serverLevel.getBlockEntity(targetPos);
            if (!(be instanceof AbstractAetherBlockEntity target) || !target.canReceiveAether()) {
                it.remove();
                changed = true;
                continue;
            }
            if (aether > 0) {
                int offer = Math.min(ratePerLink, aether);
                int moved = target.receiveAether(offer, false);
                if (moved > 0) {
                    aether -= moved;
                    changed = true;
                }
            }
            if (drawBeams) {
                spawnBeam(serverLevel, worldPosition, targetPos, BEAM_DUST, 2.2);
            }
        }
        if (changed) setChanged();
    }

    public static void spawnBeam(ServerLevel level, BlockPos from, BlockPos to,
                                 DustParticleOptions particle, double pointsPerBlock) {
        Vec3 start = Vec3.atCenterOf(from).add(0, 0.25, 0);
        Vec3 end = Vec3.atCenterOf(to).add(0, 0.25, 0);
        double dist = start.distanceTo(end);
        int steps = Math.max(4, (int) Math.min(48, dist * pointsPerBlock));
        for (int i = 1; i < steps; i++) {
            Vec3 p = start.lerp(end, i / (double) steps);
            level.sendParticles(particle, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    public Component getStatusMessage() {
        return Component.translatable("msg.aetherforge.node_status",
                getBlockState().getBlock().getName(), aether, maxAether, links.size());
    }

    protected void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Aether", aether);
        ListTag list = new ListTag();
        for (BlockPos p : links) {
            list.add(LongTag.valueOf(p.asLong()));
        }
        tag.put("Links", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.aether = tag.getInt("Aether");
        this.links.clear();
        if (tag.contains("Links", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Links", Tag.TAG_LONG);
            for (int i = 0; i < list.size(); i++) {
                this.links.add(BlockPos.of(((LongTag) list.get(i)).getAsLong()));
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

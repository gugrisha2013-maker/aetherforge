package com.aetherforge.blockentity;

import com.aetherforge.ModBlockEntities;
import com.aetherforge.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

public class SoulExtractorBlockEntity extends AbstractAetherBlockEntity {
    private int fireEssence = 0;
    private int stormEssence = 0;
    private int vitalEssence = 0;
    private int voidEssence = 0;

    public SoulExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOUL_EXTRACTOR.get(), pos, state, 4000, false, true);
    }

    public void absorbSoul(ServerLevel level, LivingEntity dead) {
        EntityType<?> type = dead.getType();
        if (type == EntityType.BLAZE || type == EntityType.MAGMA_CUBE || type == EntityType.GHAST
                || type == EntityType.PIGLIN || type == EntityType.PIGLIN_BRUTE || type == EntityType.SKELETON) {
            fireEssence++;
        } else if (type == EntityType.CREEPER || type == EntityType.WITCH || type == EntityType.PHANTOM
                || type == EntityType.DROWNED || type == EntityType.GUARDIAN || type == EntityType.BREEZE) {
            stormEssence++;
        } else if (type == EntityType.ENDERMAN || type == EntityType.ENDERMITE || type == EntityType.SHULKER
                || type == EntityType.WITHER_SKELETON || type == EntityType.WARDEN || type == EntityType.SPIDER) {
            voidEssence++;
        } else {
            vitalEssence++;
        }

        // Convert part of the absorbed soul into bonus Aether
        aether = Math.min(maxAether, aether + 250);
        setChanged();
        sync();

        level.sendParticles(ParticleTypes.SOUL, dead.getX(), dead.getY() + 0.8, dead.getZ(), 10, 0.25, 0.3, 0.25, 0.04);
        level.sendParticles(ParticleTypes.SCULK_SOUL, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2,
                worldPosition.getZ() + 0.5, 6, 0.2, 0.2, 0.2, 0.03);
        level.playSound(null, worldPosition, SoundEvents.SOUL_ESCAPE.value(), SoundSource.BLOCKS, 0.7f, 1.2f);
    }

    public ItemStack extractOneEssence() {
        if (voidEssence > 0) { voidEssence--; setChanged(); sync(); return new ItemStack(ModItems.ESSENCE_VOID.get()); }
        if (stormEssence > 0) { stormEssence--; setChanged(); sync(); return new ItemStack(ModItems.ESSENCE_STORM.get()); }
        if (fireEssence > 0) { fireEssence--; setChanged(); sync(); return new ItemStack(ModItems.ESSENCE_FIRE.get()); }
        if (vitalEssence > 0) { vitalEssence--; setChanged(); sync(); return new ItemStack(ModItems.ESSENCE_VITAL.get()); }
        return ItemStack.EMPTY;
    }

    public IItemHandler getItemHandler() {
        return new IItemHandler() {
            @Override public int getSlots() { return 4; }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return switch (slot) {
                    case 0 -> fireEssence > 0 ? new ItemStack(ModItems.ESSENCE_FIRE.get(), Math.min(64, fireEssence)) : ItemStack.EMPTY;
                    case 1 -> stormEssence > 0 ? new ItemStack(ModItems.ESSENCE_STORM.get(), Math.min(64, stormEssence)) : ItemStack.EMPTY;
                    case 2 -> vitalEssence > 0 ? new ItemStack(ModItems.ESSENCE_VITAL.get(), Math.min(64, vitalEssence)) : ItemStack.EMPTY;
                    case 3 -> voidEssence > 0 ? new ItemStack(ModItems.ESSENCE_VOID.get(), Math.min(64, voidEssence)) : ItemStack.EMPTY;
                    default -> ItemStack.EMPTY;
                };
            }

            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (amount <= 0) return ItemStack.EMPTY;
                return switch (slot) {
                    case 0 -> pull(fireEssence, amount, ModItems.ESSENCE_FIRE.get(), v -> fireEssence = v, simulate);
                    case 1 -> pull(stormEssence, amount, ModItems.ESSENCE_STORM.get(), v -> stormEssence = v, simulate);
                    case 2 -> pull(vitalEssence, amount, ModItems.ESSENCE_VITAL.get(), v -> vitalEssence = v, simulate);
                    case 3 -> pull(voidEssence, amount, ModItems.ESSENCE_VOID.get(), v -> voidEssence = v, simulate);
                    default -> ItemStack.EMPTY;
                };
            }

            private ItemStack pull(int have, int req, Item item, java.util.function.IntConsumer setter, boolean simulate) {
                if (have <= 0) return ItemStack.EMPTY;
                int take = Math.min(have, Math.min(64, req));
                if (!simulate) {
                    setter.accept(have - take);
                    setChanged();
                    sync();
                }
                return new ItemStack(item, take);
            }

            @Override public int getSlotLimit(int slot) { return 64; }
            @Override public boolean isItemValid(int slot, ItemStack stack) { return false; }
        };
    }

    public void dropContents(Level level, BlockPos pos) {
        dropAll(level, pos, ModItems.ESSENCE_FIRE.get(), fireEssence);
        dropAll(level, pos, ModItems.ESSENCE_STORM.get(), stormEssence);
        dropAll(level, pos, ModItems.ESSENCE_VITAL.get(), vitalEssence);
        dropAll(level, pos, ModItems.ESSENCE_VOID.get(), voidEssence);
    }

    private void dropAll(Level level, BlockPos pos, Item item, int count) {
        while (count > 0) {
            int batch = Math.min(64, count);
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(item, batch));
            count -= batch;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SoulExtractorBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        be.tickCounter++;
        boolean drawBeam = (be.tickCounter % 10 == 0);
        be.pushAetherToLinks(serverLevel, 35, drawBeam);
    }

    @Override
    public Component getStatusMessage() {
        return Component.translatable("msg.aetherforge.extractor_status",
                aether, maxAether, fireEssence, stormEssence, vitalEssence, voidEssence);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Fire", fireEssence);
        tag.putInt("Storm", stormEssence);
        tag.putInt("Vital", vitalEssence);
        tag.putInt("Void", voidEssence);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fireEssence = tag.getInt("Fire");
        stormEssence = tag.getInt("Storm");
        vitalEssence = tag.getInt("Vital");
        voidEssence = tag.getInt("Void");
    }
}

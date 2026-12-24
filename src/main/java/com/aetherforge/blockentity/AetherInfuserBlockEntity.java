package com.aetherforge.blockentity;

import com.aetherforge.ModBlockEntities;
import com.aetherforge.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

public class AetherInfuserBlockEntity extends AbstractAetherBlockEntity {
    private static final int INFUSE_TIME = 50;
    private static final DustParticleOptions INFUSE_DUST =
            new DustParticleOptions(new Vector3f(0.55f, 0.90f, 1.0f), 1.0f);

    private ItemStack baseItem = ItemStack.EMPTY;
    private ItemStack essenceItem = ItemStack.EMPTY;
    private int progress = 0;

    public AetherInfuserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AETHER_INFUSER.get(), pos, state, 8000, true, false);
    }

    public static boolean isEssence(ItemStack stack) {
        return stack.is(ModItems.ESSENCE_FIRE.get())
                || stack.is(ModItems.ESSENCE_STORM.get())
                || stack.is(ModItems.ESSENCE_VITAL.get())
                || stack.is(ModItems.ESSENCE_VOID.get());
    }

    public boolean tryInsert(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (isEssence(stack)) {
            if (essenceItem.isEmpty()) {
                essenceItem = stack.copyWithCount(1);
                progress = 0;
                setChanged();
                sync();
                return true;
            }
            return false;
        }
        if (baseItem.isEmpty()) {
            baseItem = stack.copyWithCount(1);
            progress = 0;
            setChanged();
            sync();
            return true;
        }
        return false;
    }

    public ItemStack removeOne() {
        if (!essenceItem.isEmpty()) {
            ItemStack out = essenceItem;
            essenceItem = ItemStack.EMPTY;
            progress = 0;
            setChanged();
            sync();
            return out;
        }
        if (!baseItem.isEmpty()) {
            ItemStack out = baseItem;
            baseItem = ItemStack.EMPTY;
            progress = 0;
            setChanged();
            sync();
            return out;
        }
        return ItemStack.EMPTY;
    }

    public void dropContents(Level level, BlockPos pos) {
        if (!baseItem.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), baseItem);
        if (!essenceItem.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), essenceItem);
    }

    private record InfusionRecipe(Item base, Item essence, int aetherCost, ItemStack result) {}

    private static InfusionRecipe match(ItemStack base, ItemStack essence) {
        if (base.isEmpty() || essence.isEmpty()) return null;
        if (base.is(Items.IRON_INGOT) && essence.is(ModItems.ESSENCE_FIRE.get())) {
            return new InfusionRecipe(Items.IRON_INGOT, ModItems.ESSENCE_FIRE.get(), 400, new ItemStack(ModItems.AETHER_INGOT.get(), 2));
        }
        if (base.is(Items.AMETHYST_SHARD) && essence.is(ModItems.ESSENCE_STORM.get())) {
            return new InfusionRecipe(Items.AMETHYST_SHARD, ModItems.ESSENCE_STORM.get(), 300, new ItemStack(ModItems.AETHER_CRYSTAL.get(), 2));
        }
        if (base.is(Items.SOUL_SAND) && essence.is(ModItems.ESSENCE_VITAL.get())) {
            return new InfusionRecipe(Items.SOUL_SAND, ModItems.ESSENCE_VITAL.get(), 300, new ItemStack(ModItems.SOUL_SHARD.get(), 3));
        }
        if (base.is(Items.DIAMOND) && essence.is(ModItems.ESSENCE_VOID.get())) {
            return new InfusionRecipe(Items.DIAMOND, ModItems.ESSENCE_VOID.get(), 1000, new ItemStack(ModItems.CHRONO_CORE.get(), 1));
        }
        if (base.is(Items.GOLD_INGOT) && essence.is(ModItems.ESSENCE_VITAL.get())) {
            return new InfusionRecipe(Items.GOLD_INGOT, ModItems.ESSENCE_VITAL.get(), 350, new ItemStack(Items.EMERALD, 1));
        }
        if (base.is(Items.IRON_INGOT) && essence.is(ModItems.ESSENCE_VOID.get())) {
            return new InfusionRecipe(Items.IRON_INGOT, ModItems.ESSENCE_VOID.get(), 500, new ItemStack(Items.ENDER_PEARL, 1));
        }
        return null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AetherInfuserBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        be.tickCounter++;

        InfusionRecipe recipe = match(be.baseItem, be.essenceItem);
        if (recipe == null) {
            be.progress = 0;
            return;
        }
        int tickCost = Math.max(1, recipe.aetherCost() / INFUSE_TIME);
        if (be.aether < tickCost) return;

        be.consumeInternal(tickCost);
        be.progress++;

        if (be.tickCounter % 4 == 0) {
            double angle = be.tickCounter * 0.45;
            serverLevel.sendParticles(INFUSE_DUST,
                    pos.getX() + 0.5 + Math.cos(angle) * 0.65,
                    pos.getY() + 1.15,
                    pos.getZ() + 0.5 + Math.sin(angle) * 0.65,
                    2, 0.02, 0.04, 0.02, 0.0);
        }

        if (be.progress >= INFUSE_TIME) {
            be.progress = 0;
            be.baseItem = ItemStack.EMPTY;
            be.essenceItem = ItemStack.EMPTY;
            be.setChanged();
            be.sync();

            Containers.dropItemStack(serverLevel, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, recipe.result().copy());
            serverLevel.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.15);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9f, 1.4f);
        }
    }

    @Override
    public Component getStatusMessage() {
        String b = baseItem.isEmpty() ? "-" : baseItem.getHoverName().getString();
        String e = essenceItem.isEmpty() ? "-" : essenceItem.getHoverName().getString();
        return Component.translatable("msg.aetherforge.infuser_status", aether, maxAether, b, e, (int) (progress * 100.0 / INFUSE_TIME));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
        if (!baseItem.isEmpty()) tag.put("Base", baseItem.save(registries));
        if (!essenceItem.isEmpty()) tag.put("Essence", essenceItem.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = tag.getInt("Progress");
        baseItem = tag.contains("Base") ? ItemStack.parseOptional(registries, tag.getCompound("Base")) : ItemStack.EMPTY;
        essenceItem = tag.contains("Essence") ? ItemStack.parseOptional(registries, tag.getCompound("Essence")) : ItemStack.EMPTY;
    }
}

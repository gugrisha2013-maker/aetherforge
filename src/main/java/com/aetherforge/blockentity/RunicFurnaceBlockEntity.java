package com.aetherforge.blockentity;

import com.aetherforge.AetherConfig;
import com.aetherforge.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

import javax.annotation.Nullable;
import java.util.Optional;

public class RunicFurnaceBlockEntity extends AbstractAetherBlockEntity {
    private static final int AETHER_PER_TICK = 4;
    private static final int SMELT_TIME = 60; // 3x faster than vanilla

    private ItemStack input = ItemStack.EMPTY;
    private ItemStack output = ItemStack.EMPTY;
    private int progress = 0;

    public RunicFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RUNIC_FURNACE.get(), pos, state, 6000, true, false);
    }

    public ItemStack getInput() {
        return input;
    }

    public ItemStack getOutput() {
        return output;
    }

    public int insertInput(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (input.isEmpty()) {
            input = stack.copy();
            progress = 0;
            setChanged();
            sync();
            return stack.getCount();
        }
        if (ItemStack.isSameItemSameComponents(input, stack) && input.getCount() < input.getMaxStackSize()) {
            int moved = Math.min(stack.getCount(), input.getMaxStackSize() - input.getCount());
            input.grow(moved);
            setChanged();
            sync();
            return moved;
        }
        return 0;
    }

    public ItemStack takeOutput() {
        if (output.isEmpty()) return ItemStack.EMPTY;
        ItemStack res = output.copy();
        output = ItemStack.EMPTY;
        setChanged();
        sync();
        return res;
    }

    public void dropContents(Level level, BlockPos pos) {
        if (!input.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), input);
        if (!output.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), output);
    }

    private static boolean isRawOre(ItemStack stack) {
        return stack.is(Items.RAW_IRON) || stack.is(Items.RAW_GOLD) || stack.is(Items.RAW_COPPER);
    }

    public IItemHandler getItemHandler(@Nullable Direction side) {
        final boolean outputOnly = (side == Direction.DOWN);
        return new IItemHandler() {
            @Override
            public int getSlots() { return 2; }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return slot == 0 ? input : output;
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (outputOnly || slot != 0 || stack.isEmpty()) return stack;
                if (input.isEmpty()) {
                    if (!simulate) {
                        input = stack.copy();
                        progress = 0;
                        setChanged();
                        sync();
                    }
                    return ItemStack.EMPTY;
                }
                if (ItemStack.isSameItemSameComponents(input, stack) && input.getCount() < input.getMaxStackSize()) {
                    int moved = Math.min(stack.getCount(), input.getMaxStackSize() - input.getCount());
                    if (!simulate) {
                        input.grow(moved);
                        setChanged();
                        sync();
                    }
                    return moved == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
                }
                return stack;
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (slot != 1 || amount <= 0 || output.isEmpty()) return ItemStack.EMPTY;
                int take = Math.min(amount, output.getCount());
                ItemStack res = output.copyWithCount(take);
                if (!simulate) {
                    output.shrink(take);
                    setChanged();
                    sync();
                }
                return res;
            }

            @Override
            public int getSlotLimit(int slot) { return 64; }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) { return slot == 0 && !outputOnly; }
        };
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RunicFurnaceBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        be.tickCounter++;

        if (be.input.isEmpty() || be.aether < AETHER_PER_TICK) {
            if (be.progress > 0) be.progress = Math.max(0, be.progress - 1);
            return;
        }

        Optional<RecipeHolder<SmeltingRecipe>> recipeOpt = serverLevel.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(be.input), serverLevel);
        if (recipeOpt.isEmpty()) return;

        ItemStack result = recipeOpt.get().value().getResultItem(serverLevel.registryAccess()).copy();
        int yield = (AetherConfig.FURNACE_DOUBLE_ORES.get() && isRawOre(be.input))
                ? result.getCount() * 2 : result.getCount();
        result.setCount(yield);

        if (!be.output.isEmpty() && (!ItemStack.isSameItemSameComponents(be.output, result)
                || be.output.getCount() + result.getCount() > be.output.getMaxStackSize())) {
            return;
        }

        be.consumeInternal(AETHER_PER_TICK);
        be.progress++;

        if (be.tickCounter % 6 == 0) {
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                    2, 0.18, 0.08, 0.18, 0.01);
        }

        if (be.progress >= SMELT_TIME) {
            be.progress = 0;
            be.input.shrink(1);
            if (be.output.isEmpty()) {
                be.output = result;
            } else {
                be.output.grow(result.getCount());
            }
            be.setChanged();
            be.sync();
            serverLevel.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.25f, 1.6f);
        }
    }

    @Override
    public Component getStatusMessage() {
        String inName = input.isEmpty() ? "-" : (input.getCount() + "x " + input.getHoverName().getString());
        String outName = output.isEmpty() ? "-" : (output.getCount() + "x " + output.getHoverName().getString());
        return Component.translatable("msg.aetherforge.furnace_status", aether, maxAether, inName, outName,
                (int) (progress * 100.0 / SMELT_TIME));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
        if (!input.isEmpty()) tag.put("Input", input.save(registries));
        if (!output.isEmpty()) tag.put("Output", output.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = tag.getInt("Progress");
        input = tag.contains("Input") ? ItemStack.parseOptional(registries, tag.getCompound("Input")) : ItemStack.EMPTY;
        output = tag.contains("Output") ? ItemStack.parseOptional(registries, tag.getCompound("Output")) : ItemStack.EMPTY;
    }
}

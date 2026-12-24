package com.aetherforge.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class AetherCodexItem extends Item {
    public AetherCodexItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.sendSystemMessage(Component.translatable("codex.aetherforge.title").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
            player.sendSystemMessage(Component.translatable("codex.aetherforge.line1").withStyle(ChatFormatting.GRAY));
            player.sendSystemMessage(Component.translatable("codex.aetherforge.line2").withStyle(ChatFormatting.GRAY));
            player.sendSystemMessage(Component.translatable("codex.aetherforge.line3").withStyle(ChatFormatting.GRAY));
            player.sendSystemMessage(Component.translatable("codex.aetherforge.line4").withStyle(ChatFormatting.LIGHT_PURPLE));
            player.sendSystemMessage(Component.translatable("codex.aetherforge.line5").withStyle(ChatFormatting.GOLD));
            level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.7f, 1.0f);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.aetherforge.codex").withStyle(ChatFormatting.AQUA));
    }
}

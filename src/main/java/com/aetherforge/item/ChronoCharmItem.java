package com.aetherforge.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ChronoCharmItem extends Item {
    public static final int COOLDOWN_TICKS = 6000; // 5 minutes

    public ChronoCharmItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.aetherforge.chrono_charm").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}

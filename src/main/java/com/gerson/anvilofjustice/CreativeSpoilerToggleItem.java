package com.gerson.anvilofjustice;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class CreativeSpoilerToggleItem extends Item {

    private final boolean unlockMode;
    private final boolean spacer;

    public CreativeSpoilerToggleItem(boolean unlockMode) {
        this(unlockMode, false);
    }

    public CreativeSpoilerToggleItem(boolean unlockMode, boolean spacer) {
        super(new Item.Properties().stacksTo(1).rarity(spacer ? Rarity.COMMON : Rarity.EPIC).fireResistant());
        this.unlockMode = unlockMode;
        this.spacer = spacer;
    }

    public boolean isUnlockMode() {
        return unlockMode;
    }

    public boolean isSpacer() {
        return spacer;
    }

    @Override
    public Component getName(ItemStack stack) {
        if (spacer) return Component.empty();
        return super.getName(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return !spacer;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (spacer) return;
        if (unlockMode) {
            tooltip.add(Component.translatable("tooltip.anvilofjustice.unlock_everything")
                    .withStyle(ChatFormatting.RED));
        } else {
            tooltip.add(Component.translatable("tooltip.anvilofjustice.hide_spoilers")
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }
}

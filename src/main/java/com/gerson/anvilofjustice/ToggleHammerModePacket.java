package com.gerson.anvilofjustice;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ToggleHammerModePacket {

    public ToggleHammerModePacket() {
    }

    public static void encode(ToggleHammerModePacket msg, FriendlyByteBuf buf) {
    }

    public static ToggleHammerModePacket decode(FriendlyByteBuf buf) {
        return new ToggleHammerModePacket();
    }

    public static void handle(ToggleHammerModePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof AnvilOfJusticeItem item) || item.getEffectiveTier() != AnvilOfJusticeItem.AnvilTier.HAMMER) {
                stack = player.getOffhandItem();
            }

            if (stack.getItem() instanceof AnvilOfJusticeItem item && item.getEffectiveTier() == AnvilOfJusticeItem.AnvilTier.HAMMER) {
                CompoundTag tag = stack.getOrCreateTag();
                boolean newMeleeMode = !tag.getBoolean("MeleeMode");
                tag.putBoolean("MeleeMode", newMeleeMode);

                player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.8F, newMeleeMode ? 1.5F : 0.9F);
                Component msgText = newMeleeMode
                        ? Component.translatable("message.anvilofjustice.hammer_mode_melee").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                        : Component.translatable("message.anvilofjustice.hammer_mode_ranged").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD);
                player.displayClientMessage(msgText, true);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}

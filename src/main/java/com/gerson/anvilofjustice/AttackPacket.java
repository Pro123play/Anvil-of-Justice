package com.gerson.anvilofjustice;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class AttackPacket {
    private final boolean isSecondary;
    private final boolean autoTarget;
    private final boolean isShiftDown;

    public AttackPacket(boolean isSecondary, boolean autoTarget, boolean isShiftDown) {
        this.isSecondary = isSecondary;
        this.autoTarget = autoTarget;
        this.isShiftDown = isShiftDown;
    }

    public static void encode(AttackPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.isSecondary);
        buf.writeBoolean(msg.autoTarget);
        buf.writeBoolean(msg.isShiftDown);
    }

    public static AttackPacket decode(FriendlyByteBuf buf) {
        return new AttackPacket(buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(AttackPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof AnvilOfJusticeItem)) {
                stack = player.getOffhandItem();
            }

            if (stack.getItem() instanceof AnvilOfJusticeItem anvilItem) {
                anvilItem.performAttack(player.level(), player, msg.isSecondary, msg.autoTarget, msg.isShiftDown);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}

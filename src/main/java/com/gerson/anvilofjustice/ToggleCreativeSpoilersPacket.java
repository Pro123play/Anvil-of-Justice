package com.gerson.anvilofjustice;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class ToggleCreativeSpoilersPacket {
    private final boolean unlocked;

    public ToggleCreativeSpoilersPacket(boolean unlocked) {
        this.unlocked = unlocked;
    }

    public static void encode(ToggleCreativeSpoilersPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.unlocked);
    }

    public static ToggleCreativeSpoilersPacket decode(FriendlyByteBuf buf) {
        return new ToggleCreativeSpoilersPacket(buf.readBoolean());
    }

    public static void handle(ToggleCreativeSpoilersPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                applyServerSpoilerState(player, msg.unlocked);
            } else {
                CreativeSpoilerClientHandler.applySpoilerState(msg.unlocked);
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public static void applyServerSpoilerState(ServerPlayer player, boolean unlocked) {
        CompoundTag persistentData = player.getPersistentData();
        CompoundTag persisted = persistentData.contains(Player.PERSISTED_NBT_TAG, 10)
                ? persistentData.getCompound(Player.PERSISTED_NBT_TAG)
                : new CompoundTag();
        persisted.putBoolean("creative_spoilers_unlocked", unlocked);
        persistentData.put(Player.PERSISTED_NBT_TAG, persisted);

        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ToggleCreativeSpoilersPacket(unlocked));
    }
}

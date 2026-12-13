package com.gerson.anvilofjustice;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ShowObtainOverlayPacket {
    private final AnvilOfJusticeItem.AnvilTier tier;

    public ShowObtainOverlayPacket(AnvilOfJusticeItem.AnvilTier tier) {
        this.tier = tier;
    }

    public static void encode(ShowObtainOverlayPacket msg, FriendlyByteBuf buf) {
        buf.writeEnum(msg.tier);
    }

    public static ShowObtainOverlayPacket decode(FriendlyByteBuf buf) {
        return new ShowObtainOverlayPacket(buf.readEnum(AnvilOfJusticeItem.AnvilTier.class));
    }

    public static void handle(ShowObtainOverlayPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ObtainOverlayHandler.show(msg.tier))
        );
        ctx.get().setPacketHandled(true);
    }
}
package com.gerson.anvilofjustice;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AnvilOfJusticeMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, AttackPacket.class, AttackPacket::encode, AttackPacket::decode, AttackPacket::handle);
        CHANNEL.registerMessage(id++, ShowObtainOverlayPacket.class, ShowObtainOverlayPacket::encode, ShowObtainOverlayPacket::decode, ShowObtainOverlayPacket::handle);
        CHANNEL.registerMessage(id++, ToggleHammerModePacket.class, ToggleHammerModePacket::encode, ToggleHammerModePacket::decode, ToggleHammerModePacket::handle);
        CHANNEL.registerMessage(id++, ToggleCreativeSpoilersPacket.class, ToggleCreativeSpoilersPacket::encode, ToggleCreativeSpoilersPacket::decode, ToggleCreativeSpoilersPacket::handle);

    }
}

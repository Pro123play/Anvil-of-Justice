package com.gerson.anvilofjustice;

import net.minecraft.advancements.Advancement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID)
public class ObtainTracker {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer serverPlayer)) return;

        syncRevokedAdvancements(serverPlayer);

        for (ItemStack stack : serverPlayer.getInventory().items) {
            checkAndTrigger(serverPlayer, stack);
        }
        checkAndTrigger(serverPlayer, serverPlayer.getOffhandItem());
    }

    private static void syncRevokedAdvancements(ServerPlayer player) {
        if (player.tickCount % 20 != 0) return;

        CompoundTag persistentData = player.getPersistentData();
        if (!persistentData.contains(Player.PERSISTED_NBT_TAG, 10)) return;
        CompoundTag persisted = persistentData.getCompound(Player.PERSISTED_NBT_TAG);

        checkAndClearFlag(player, persisted, "obtain_normal", "anvilofjustice_obtained_normal");
        checkAndClearFlag(player, persisted, "obtain_requiem", "anvilofjustice_obtained_requiem");
        checkAndClearFlag(player, persisted, "obtain_undying", "anvilofjustice_obtained_undying");
        checkAndClearFlag(player, persisted, "obtain_true", "anvilofjustice_obtained_true");
        checkAndClearFlag(player, persisted, "obtain_hammer", "anvilofjustice_obtained_hammer");
        checkAndClearFlag(player, persisted, "obtain_spear", "anvilofjustice_obtained_spear");

        persistentData.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    private static void checkAndClearFlag(ServerPlayer player, CompoundTag persisted, String advName, String flagKey) {
        if (persisted.getBoolean(flagKey)) {
            Advancement adv = player.server.getAdvancements().getAdvancement(new ResourceLocation(AnvilOfJusticeMod.MODID, advName));
            if (adv != null && !player.getAdvancements().getOrStartProgress(adv).isDone()) {
                persisted.remove(flagKey);
            }
        }
    }

    private static void checkAndTrigger(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof AnvilOfJusticeItem anvilItem)) return;

        grantAdvancement(player, new ResourceLocation(AnvilOfJusticeMod.MODID, "root"));

        AnvilOfJusticeItem.AnvilTier tier = anvilItem.getTier();
        String flagKey = "anvilofjustice_obtained_" + tier.name().toLowerCase();

        CompoundTag persistentData = player.getPersistentData();
        CompoundTag persisted = persistentData.contains(Player.PERSISTED_NBT_TAG, 10)
                ? persistentData.getCompound(Player.PERSISTED_NBT_TAG)
                : new CompoundTag();

        if (!persisted.getBoolean(flagKey)) {
            persisted.putBoolean(flagKey, true);
            persistentData.put(Player.PERSISTED_NBT_TAG, persisted);

            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ShowObtainOverlayPacket(tier));

            ResourceLocation advId = switch (tier) {
                case NORMAL -> new ResourceLocation(AnvilOfJusticeMod.MODID, "obtain_normal");
                case REQUIEM -> new ResourceLocation(AnvilOfJusticeMod.MODID, "obtain_requiem");
                case UNDYING -> new ResourceLocation(AnvilOfJusticeMod.MODID, "obtain_undying");
                case TRUE -> new ResourceLocation(AnvilOfJusticeMod.MODID, "obtain_true");
                case HAMMER -> new ResourceLocation(AnvilOfJusticeMod.MODID, "obtain_hammer");
                case SPEAR -> new ResourceLocation(AnvilOfJusticeMod.MODID, "obtain_spear");
                default -> null;
            };
            if (advId != null) {
                grantAdvancement(player, advId);
            }
        }
    }

    private static void grantAdvancement(ServerPlayer player, ResourceLocation id) {
        Advancement advancement = player.server.getAdvancements().getAdvancement(id);
        if (advancement != null) {
            var progress = player.getAdvancements().getOrStartProgress(advancement);
            if (!progress.isDone()) {
                for (String criterion : progress.getRemainingCriteria()) {
                    player.getAdvancements().award(advancement, criterion);
                }
            }
        }
    }
}

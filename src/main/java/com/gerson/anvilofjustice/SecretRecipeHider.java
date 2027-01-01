package com.gerson.anvilofjustice;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID)
public class SecretRecipeHider {

    public static final ResourceLocation TRUE_ANVIL_RECIPE =
            new ResourceLocation(AnvilOfJusticeMod.MODID, "true_anvil_of_justice");
    public static final ResourceLocation SPEAR_RECIPE =
            new ResourceLocation(AnvilOfJusticeMod.MODID, "spear_of_justice");

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        CompoundTag persistentData = player.getPersistentData();
        CompoundTag persisted = persistentData.contains(Player.PERSISTED_NBT_TAG, 10)
                ? persistentData.getCompound(Player.PERSISTED_NBT_TAG)
                : new CompoundTag();

        boolean unlockedTrue = persisted.getBoolean("unlocked_recipe_true");
        boolean unlockedSpear = persisted.getBoolean("unlocked_recipe_spear");
        boolean creativeSpoilers = persisted.getBoolean("creative_spoilers_unlocked");

        List<Recipe<?>> toRevoke = new ArrayList<>();
        if (!unlockedTrue) {
            player.server.getRecipeManager().byKey(TRUE_ANVIL_RECIPE).ifPresent(toRevoke::add);
        }
        if (!unlockedSpear) {
            player.server.getRecipeManager().byKey(SPEAR_RECIPE).ifPresent(toRevoke::add);
        }
        if (!toRevoke.isEmpty()) {
            player.resetRecipes(toRevoke);
        }

        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new ToggleCreativeSpoilersPacket(creativeSpoilers));
    }
}

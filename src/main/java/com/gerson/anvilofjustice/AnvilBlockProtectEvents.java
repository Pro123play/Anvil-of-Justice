package com.gerson.anvilofjustice;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID)
public class AnvilBlockProtectEvents {

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        if (player.getMainHandItem().getItem() instanceof AnvilOfJusticeItem
                || player.getOffhandItem().getItem() instanceof AnvilOfJusticeItem) {
            event.setCanceled(true);
        }
    }
}


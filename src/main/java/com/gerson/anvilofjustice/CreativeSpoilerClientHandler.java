package com.gerson.anvilofjustice;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID, value = Dist.CLIENT)
public class CreativeSpoilerClientHandler {

    @SubscribeEvent
    public static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof CreativeModeInventoryScreen creativeScreen)) return;
        Slot slot = creativeScreen.getSlotUnderMouse();
        if (slot != null && slot.getItem().getItem() instanceof CreativeSpoilerToggleItem toggleItem) {
            event.setCanceled(true);
            if (!toggleItem.isSpacer()) {
                handleToggleClick(creativeScreen, toggleItem.isUnlockMode());
            }
        }
    }

    @SubscribeEvent
    public static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof CreativeModeInventoryScreen creativeScreen)) return;
        if (event.getKeyCode() == InputConstants.KEY_ESCAPE
                || Minecraft.getInstance().options.keyInventory.matches(event.getKeyCode(), event.getScanCode())) {
            return;
        }
        Slot slot = creativeScreen.getSlotUnderMouse();
        if (slot != null && slot.getItem().getItem() instanceof CreativeSpoilerToggleItem toggleItem) {
            event.setCanceled(true);
            if (!toggleItem.isSpacer()) {
                handleToggleClick(creativeScreen, toggleItem.isUnlockMode());
            }
        }
    }

    private static void handleToggleClick(CreativeModeInventoryScreen creativeScreen, boolean unlockMode) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.containerMenu.getCarried().getItem() instanceof CreativeSpoilerToggleItem) {
            mc.player.containerMenu.setCarried(ItemStack.EMPTY);
        }
        if (unlockMode) {
            mc.setScreen(new UnlockEverythingConfirmScreen(creativeScreen));
        } else {
            ModNetwork.CHANNEL.sendToServer(new ToggleCreativeSpoilersPacket(false));
            applySpoilerState(false);
        }
    }

    public static void applySpoilerState(boolean unlocked) {
        ModCreativeTabs.creativeSpoilersUnlocked = unlocked;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.level != null) {
            CreativeModeTab.ItemDisplayParameters params = new CreativeModeTab.ItemDisplayParameters(
                    mc.player.connection.enabledFeatures(),
                    mc.options.operatorItemsTab().get(),
                    mc.level.registryAccess()
            );
            ModCreativeTabs.ANVIL_OF_JUSTICE_TAB.get().buildContents(params);
            CreativeModeTabs.searchTab().buildContents(params);

            if (net.minecraftforge.fml.ModList.get().isLoaded("jei")) {
                AnvilJeiPlugin.applyJeiVisibility();
            }

            if (mc.screen instanceof CreativeModeInventoryScreen) {
                mc.setScreen(new CreativeModeInventoryScreen(
                        mc.player,
                        mc.player.connection.enabledFeatures(),
                        mc.options.operatorItemsTab().get()
                ));
            }
        }
    }
}

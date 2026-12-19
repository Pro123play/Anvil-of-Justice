package com.gerson.anvilofjustice;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID, value = Dist.CLIENT)
public class ModKeybinds {

    public static boolean autoTargetEnabled = false;

    public static final KeyMapping MAIN_ATTACK_KEY = new KeyMapping(
            "key.anvilofjustice.main_attack",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.MOUSE,
            GLFW.GLFW_MOUSE_BUTTON_RIGHT,
            "key.categories.anvilofjustice"
    );

    public static final KeyMapping SECONDARY_ATTACK_KEY = new KeyMapping(
            "key.anvilofjustice.secondary_attack",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.MOUSE,
            GLFW.GLFW_MOUSE_BUTTON_LEFT,
            "key.categories.anvilofjustice"
    );

    public static final KeyMapping TOGGLE_AUTOTARGET_KEY = new KeyMapping(
            "key.anvilofjustice.toggle_autotarget",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.anvilofjustice"
    );

    public static final KeyMapping TOGGLE_HAMMER_MODE_KEY = new KeyMapping(
            "key.anvilofjustice.toggle_hammer_mode",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_ALT,
            "key.categories.anvilofjustice"
    );

    @Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class RegistryEvents {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(MAIN_ATTACK_KEY);
            event.register(SECONDARY_ATTACK_KEY);
            event.register(TOGGLE_AUTOTARGET_KEY);
            event.register(TOGGLE_HAMMER_MODE_KEY);
        }
    }

    @SubscribeEvent
    public static void onMouseInput(InputEvent.MouseButton.Pre event) {
        handleInput();
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        handleInput();
    }
    private static boolean isHoldingRequiem(Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        return (main.getItem() instanceof AnvilOfJusticeItem a1 && a1.getEffectiveTier() == AnvilOfJusticeItem.AnvilTier.REQUIEM)
                || (off.getItem() instanceof AnvilOfJusticeItem a2 && a2.getEffectiveTier() == AnvilOfJusticeItem.AnvilTier.REQUIEM);
    }
    private static boolean isHoldingSpear(Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        if (main.getItem() instanceof AnvilOfJusticeItem a1) {
            var tier = a1.getEffectiveTier();
            if (tier == AnvilOfJusticeItem.AnvilTier.SPEAR || tier == AnvilOfJusticeItem.AnvilTier.TRIAL_SPEAR) {
                return true;
            }
        }
        if (off.getItem() instanceof AnvilOfJusticeItem a2) {
            var tier = a2.getEffectiveTier();
            if (tier == AnvilOfJusticeItem.AnvilTier.SPEAR || tier == AnvilOfJusticeItem.AnvilTier.TRIAL_SPEAR) {
                return true;
            }
        }
        return false;
    }


    private static void handleInput() {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.screen != null) return;

        while (TOGGLE_AUTOTARGET_KEY.consumeClick()) {
            autoTargetEnabled = !autoTargetEnabled;
            Component statusMsg = autoTargetEnabled
                    ? Component.translatable("message.anvilofjustice.autotarget_on").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
                    : Component.translatable("message.anvilofjustice.autotarget_off").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
            player.displayClientMessage(statusMsg, true);
        }

        while (TOGGLE_HAMMER_MODE_KEY.consumeClick()) {
            boolean holdingHammer = (player.getMainHandItem().getItem() instanceof AnvilOfJusticeItem a1 && a1.getEffectiveTier() == AnvilOfJusticeItem.AnvilTier.HAMMER)
                    || (player.getOffhandItem().getItem() instanceof AnvilOfJusticeItem a2 && a2.getEffectiveTier() == AnvilOfJusticeItem.AnvilTier.HAMMER);
            if (holdingHammer) {
                ModNetwork.CHANNEL.sendToServer(new ToggleHammerModePacket());
            }
        }

        boolean holdingItem = player.getMainHandItem().getItem() instanceof AnvilOfJusticeItem
                || player.getOffhandItem().getItem() instanceof AnvilOfJusticeItem;
        if (!holdingItem) return;

        boolean hammerInMelee = AnvilOfJusticeItem.isHammerMeleeMode(player.getMainHandItem())
                || AnvilOfJusticeItem.isHammerMeleeMode(player.getOffhandItem());
        if (hammerInMelee) return;

        boolean shiftHeld = mc.options.keyShift.isDown() || player.isShiftKeyDown();
        boolean holdingRequiem = isHoldingRequiem(player);
        boolean holdingSpear = isHoldingSpear(player);

        while (MAIN_ATTACK_KEY.consumeClick()) {
            HammerModelRenderer.triggerSwing(false);
            if (holdingRequiem) {
                RequiemStandRenderer.triggerAttack(shiftHeld, false, shiftHeld);
            }
            if (holdingSpear) {
                UndyneStandRenderer.triggerAttack(shiftHeld, false, shiftHeld);
            }
            ModNetwork.CHANNEL.sendToServer(new AttackPacket(false, autoTargetEnabled, shiftHeld));
        }

        while (SECONDARY_ATTACK_KEY.consumeClick()) {
            HammerModelRenderer.triggerSwing(true);
            if (holdingRequiem) {
                RequiemStandRenderer.triggerAttack(false, true, shiftHeld);
            }
            if (holdingSpear) {
                UndyneStandRenderer.triggerAttack(false, true, shiftHeld);
            }
            ModNetwork.CHANNEL.sendToServer(new AttackPacket(true, autoTargetEnabled, shiftHeld));
        }
    }
}

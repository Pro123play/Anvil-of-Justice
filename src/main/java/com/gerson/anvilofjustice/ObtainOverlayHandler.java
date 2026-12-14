package com.gerson.anvilofjustice;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID, value = Dist.CLIENT)
public class ObtainOverlayHandler {

    private static Component activeMessage = null;
    private static int remainingTicks = 0;
    private static int totalTicks = 300;

    public static void show(AnvilOfJusticeItem.AnvilTier tier) {
        activeMessage = switch (tier) {
            case NORMAL -> Component.translatable("message.anvilofjustice.obtain_normal").withStyle(ChatFormatting.GREEN);
            case REQUIEM -> Component.translatable("message.anvilofjustice.obtain_requiem").withStyle(ChatFormatting.GOLD);
            case UNDYING -> Component.translatable("message.anvilofjustice.obtain_undying").withStyle(ChatFormatting.RED);
            case TRUE -> Component.translatable("message.anvilofjustice.obtain_true").withStyle(ChatFormatting.AQUA);
            case HAMMER -> Component.translatable("message.anvilofjustice.obtain_hammer").withStyle(ChatFormatting.LIGHT_PURPLE);
            case SPEAR -> Component.translatable("message.anvilofjustice.obtain_spear").withStyle(ChatFormatting.AQUA);
            default -> null;
        };
        if (activeMessage == null) {
            remainingTicks = 0;
            return;
        }
        totalTicks = Math.max(60, AnvilConfig.OBTAIN_MESSAGE_SECONDS.get() * 20);
        remainingTicks = totalTicks;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && remainingTicks > 0) {
            remainingTicks--;
            if (remainingTicks <= 0) {
                activeMessage = null;
            }
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (activeMessage == null || remainingTicks <= 0) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;

        GuiGraphics graphics = event.getGuiGraphics();
        Font font = mc.font;
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        float alpha = 1.0F;
        int elapsed = totalTicks - remainingTicks;
        if (elapsed < 10) {
            alpha = elapsed / 10.0F;
        } else if (remainingTicks < 20) {
            alpha = remainingTicks / 20.0F;
        }

        int alphaInt = Math.max(4, Math.min(255, (int) (alpha * 255.0F)));
        int color = (alphaInt << 24) | 0xFFFFFF;
        int bgAlpha = Math.max(2, Math.min(140, (int) (alpha * 140.0F)));

        int maxWidth = Math.min(340, screenWidth - 40);
        List<FormattedCharSequence> lines = font.split(activeMessage, maxWidth);

        int lineHeight = font.lineHeight + 3;
        int totalHeight = lines.size() * lineHeight;
        int startY = (screenHeight / 2) - (totalHeight / 2) - 35;

        graphics.fill(
                (screenWidth / 2) - (maxWidth / 2) - 8,
                startY - 6,
                (screenWidth / 2) + (maxWidth / 2) + 8,
                startY + totalHeight + 4,
                (bgAlpha << 24)
        );

        for (int i = 0; i < lines.size(); i++) {
            FormattedCharSequence line = lines.get(i);
            int lineWidth = font.width(line);
            graphics.drawString(font, line, (screenWidth - lineWidth) / 2, startY + i * lineHeight, color, true);
        }
    }
}

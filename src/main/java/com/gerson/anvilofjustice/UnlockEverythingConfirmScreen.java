package com.gerson.anvilofjustice;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class UnlockEverythingConfirmScreen extends Screen {

    private final Screen parentScreen;

    public UnlockEverythingConfirmScreen(Screen parentScreen) {
        super(Component.translatable("screen.anvilofjustice.unlock_confirm.title"));
        this.parentScreen = parentScreen;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.addRenderableWidget(Button.builder(Component.translatable("gui.yes"), btn -> {
            ModNetwork.CHANNEL.sendToServer(new ToggleCreativeSpoilersPacket(true));
            this.minecraft.setScreen(parentScreen);
            CreativeSpoilerClientHandler.applySpoilerState(true);
        }).bounds(centerX - 105, centerY + 35, 95, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.no"), btn -> {
            this.minecraft.setScreen(parentScreen);
        }).bounds(centerX + 10, centerY + 35, 95, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        int boxWidth = 280;
        int boxHeight = 130;
        int left = (this.width - boxWidth) / 2;
        int top = (this.height - boxHeight) / 2 - 10;

        graphics.fill(left, top, left + boxWidth, top + boxHeight, 0xE0101010);
        graphics.renderOutline(left, top, boxWidth, boxHeight, 0xFFFFAA00);

        graphics.drawCenteredString(this.font,
                Component.translatable("screen.anvilofjustice.unlock_confirm.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                this.width / 2, top + 12, 0xFFFFFF);

        List<FormattedCharSequence> lines = this.font.split(
                Component.translatable("screen.anvilofjustice.unlock_confirm.body"), boxWidth - 24);
        int textY = top + 32;
        for (FormattedCharSequence line : lines) {
            graphics.drawCenteredString(this.font, line, this.width / 2, textY, 0xE0E0E0);
            textY += 11;
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

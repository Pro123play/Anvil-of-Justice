package com.gerson.anvilofjustice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID, value = Dist.CLIENT)
public class UndyingOrbitRenderer {

    private static ItemStack orbitAnvilStack = null;

    private static ItemStack getOrbitAnvil() {
        if (orbitAnvilStack == null) {
            orbitAnvilStack = new ItemStack(Items.ANVIL);
            orbitAnvilStack.enchant(Enchantments.UNBREAKING, 1);
        }
        return orbitAnvilStack;
    }

    private static boolean isHoldingUndying(Player player) {
        return (player.getMainHandItem().getItem() instanceof AnvilOfJusticeItem a1 && a1.getTier() == AnvilOfJusticeItem.AnvilTier.UNDYING)
                || (player.getOffhandItem().getItem() instanceof AnvilOfJusticeItem a2 && a2.getTier() == AnvilOfJusticeItem.AnvilTier.UNDYING);
    }

    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        if (player.isSpectator() || player.isInvisible() || !isHoldingUndying(player)) return;

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();
        float time = player.tickCount + event.getPartialTick();

        int count = 3;
        double radius = 1.25D;

        for (int i = 0; i < count; i++) {
            float angle = (time * 0.08F) + (float) ((2.0 * Math.PI * i) / count);
            double ox = Math.cos(angle) * radius;
            double oz = Math.sin(angle) * radius;
            double oy = 1.15D + Mth.sin(time * 0.12F + i) * 0.12D;

            poseStack.pushPose();
            poseStack.translate(ox, oy, oz);
            poseStack.mulPose(Axis.YP.rotation(-angle));
            poseStack.scale(0.45F, 0.45F, 0.45F);

            Minecraft.getInstance().getItemRenderer().renderStatic(
                    getOrbitAnvil(),
                    ItemDisplayContext.FIXED,
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    buffer,
                    player.level(),
                    player.getId()
            );
            poseStack.popPose();
        }
    }
}

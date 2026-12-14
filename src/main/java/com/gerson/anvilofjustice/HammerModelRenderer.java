package com.gerson.anvilofjustice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID, value = Dist.CLIENT)
public class HammerModelRenderer {

    private static ItemStack enchantedAnvil = null;
    private static ItemStack enchantedStick = null;
    private static int hammerSwingTicks = 0;
    private static boolean hammerHorizontalSwing = false;

    public static void triggerSwing(boolean horizontal) {
        hammerHorizontalSwing = horizontal;
        hammerSwingTicks = 8;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && hammerSwingTicks > 0) {
            hammerSwingTicks--;
        }
    }

    private static ItemStack getAnvil() {
        if (enchantedAnvil == null) {
            enchantedAnvil = new ItemStack(Items.ANVIL);
            enchantedAnvil.enchant(Enchantments.UNBREAKING, 1);
        }
        return enchantedAnvil;
    }

    private static ItemStack getStick() {
        if (enchantedStick == null) {
            enchantedStick = new ItemStack(Items.STICK);
            enchantedStick.enchant(Enchantments.UNBREAKING, 1);
        }
        return enchantedStick;
    }

    private static void renderPart(ItemRenderer renderer, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, Player player) {
        renderer.renderStatic(stack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, poseStack, buffer, player.level(), player.getId());
    }
    public static void render3DHammer(ItemRenderer renderer, PoseStack poseStack, MultiBufferSource buffer, Player player) {
        poseStack.pushPose();

        // Круглая объёмная рукоять строго по центру хвата (0, 0, 0)
        float[] radialAngles = new float[]{ 0.0F, 45.0F, 90.0F, 135.0F };
        double[] segmentHeights = new double[]{ 0.18D, 0.52D };
        for (double yPos : segmentHeights) {
            for (float yAngle : radialAngles) {
                poseStack.pushPose();
                poseStack.translate(0.0D, yPos, 0.0D);
                poseStack.mulPose(Axis.YP.rotationDegrees(yAngle));
                poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0F));
                poseStack.scale(0.45F, 0.45F, 0.45F);
                renderPart(renderer, getStick(), poseStack, buffer, player);
                poseStack.popPose();
            }
        }

        // 1. Передняя (самая крупная и широкая в поперечнике) ударная наковальня
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.84D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.scale(0.76F, 0.64F, 0.96F);
        renderPart(renderer, getAnvil(), poseStack, buffer, player);
        poseStack.popPose();

        // 2. Средняя наковальня — плотно входит в переднюю без ступеньки, лёгкий изгиб 15 градусов
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.85D, -0.26D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-15.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.scale(0.58F, 0.50F, 0.76F);
        renderPart(renderer, getAnvil(), poseStack, buffer, player);
        poseStack.popPose();

        // 3. Задняя (маленькая) наковальня — плавно завершает сужение обуха без разрыва
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.81D, -0.47D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-28.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.scale(0.42F, 0.36F, 0.56F);
        renderPart(renderer, getAnvil(), poseStack, buffer, player);
        poseStack.popPose();

        poseStack.popPose();
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof AnvilOfJusticeItem item) || item.getEffectiveTier() != AnvilOfJusticeItem.AnvilTier.HAMMER) return;
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        event.setCanceled(true);
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();

        boolean rightHand = (event.getHand() == InteractionHand.MAIN_HAND)
                ? (player.getMainArm() == HumanoidArm.RIGHT)
                : (player.getMainArm() == HumanoidArm.LEFT);
        float side = rightHand ? 1.0F : -1.0F;

        float swing = (hammerSwingTicks > 0) ? (1.0F - (hammerSwingTicks - event.getPartialTick()) / 8.0F) : 0.0F;
        float swingWave = (float) Math.sin(Mth.clamp(swing, 0.0F, 1.0F) * Math.PI);

        // Единая плавная анимация удара сверху вниз ВПЕРЁД на обе атаки от 1-го лица
        poseStack.translate(side * 0.46D, -0.48D - swingWave * 0.14D - event.getEquipProgress() * 0.4D, -0.74D - swingWave * 0.18D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(16.0F + swingWave * 65.0F));

        poseStack.scale(0.55F, 0.55F, 0.55F);
        render3DHammer(Minecraft.getInstance().getItemRenderer(), poseStack, event.getMultiBufferSource(), player);
        poseStack.popPose();
    }

    @SubscribeEvent
    public static void onRenderPlayerThirdPerson(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        if (player == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
        boolean mainHammer = player.getMainHandItem().getItem() instanceof AnvilOfJusticeItem a
                && a.getEffectiveTier() == AnvilOfJusticeItem.AnvilTier.HAMMER;
        if (!mainHammer) return;

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();

        float bodyYaw = Mth.rotLerp(event.getPartialTick(), player.yBodyRotO, player.yBodyRot);
        poseStack.mulPose(Axis.YP.rotationDegrees(-bodyYaw));

        float swing = (player == Minecraft.getInstance().player && hammerSwingTicks > 0)
                ? (1.0F - (hammerSwingTicks - event.getPartialTick()) / 8.0F)
                : player.getAttackAnim(event.getPartialTick());
        float swingWave = (float) Math.sin(Mth.clamp(swing, 0.0F, 1.0F) * Math.PI);

        float dir = (player.getMainArm() == HumanoidArm.RIGHT) ? 1.0F : -1.0F;
        poseStack.translate(-0.34F * dir, 0.92D, 0.22D);

        if (player == Minecraft.getInstance().player && hammerHorizontalSwing && swingWave > 0.01F) {
            // ПКМ от 3-го лица: широкий горизонтальный замах СПРАВА НАЛЕВО перед игроком
            poseStack.mulPose(Axis.YP.rotationDegrees(dir * (-50.0F + swingWave * 115.0F)));
            poseStack.mulPose(Axis.XP.rotationDegrees(82.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(dir * 90.0F));
        } else {
            // ЛКМ от 3-го лица: удар сверху вниз строго ВПЕРЁД
            poseStack.mulPose(Axis.XP.rotationDegrees(35.0F + swingWave * 70.0F));
        }

        poseStack.scale(1.55F, 1.55F, 1.55F);
        render3DHammer(Minecraft.getInstance().getItemRenderer(), poseStack, event.getMultiBufferSource(), player);
        poseStack.popPose();
    }
}

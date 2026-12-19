package com.gerson.anvilofjustice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID, value = Dist.CLIENT)
public class UndyneStandRenderer {

    private static ItemStack enchantedAnvilStack = null;
    private static ItemStack redHairWoolStack = null;
    private static ItemStack spearStack = null;

    private static int attackAnimTicks = 0;
    private static int totalAnimDuration = 14;
    private static boolean isBarrageAnim = false;
    private static boolean isSecondaryAnim = false;
    private static boolean isShiftAnim = false;

    public static void triggerAttack(boolean barrage, boolean secondary, boolean shift) {
        isBarrageAnim = barrage;
        isSecondaryAnim = secondary;
        isShiftAnim = shift;
        int baseSpeed = AnvilConfig.STAND_ANIM_DURATION_TICKS.get();
        totalAnimDuration = barrage ? Math.max(12, AnvilConfig.BARRAGE_ANVIL_COUNT.get() * 2 + 4) : baseSpeed;
        attackAnimTicks = totalAnimDuration;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && attackAnimTicks > 0) {
            attackAnimTicks--;
            if (attackAnimTicks <= 0) {
                isBarrageAnim = false;
                isSecondaryAnim = false;
                isShiftAnim = false;
            }
        }
    }

    private static ItemStack getBodyPartStack() {
        if (enchantedAnvilStack == null) {
            enchantedAnvilStack = new ItemStack(Items.ANVIL);
            enchantedAnvilStack.enchant(Enchantments.UNBREAKING, 1);
        }
        return enchantedAnvilStack;
    }

    private static ItemStack getRedHairWool() {
        if (redHairWoolStack == null) {
            redHairWoolStack = new ItemStack(Items.RED_WOOL);
            redHairWoolStack.enchant(Enchantments.UNBREAKING, 1);
        }
        return redHairWoolStack;
    }

    private static ItemStack getSpearStack() {
        if (spearStack == null) {
            spearStack = new ItemStack(ModItems.SPEAR_OF_JUSTICE.get());
        }
        return spearStack;
    }

    private static boolean isHoldingSpear(Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        if (main.getItem() instanceof AnvilOfJusticeItem a1) {
            var tier = a1.getEffectiveTier();
            if (tier == AnvilOfJusticeItem.AnvilTier.SPEAR || tier == AnvilOfJusticeItem.AnvilTier.TRIAL_SPEAR) return true;
        }
        if (off.getItem() instanceof AnvilOfJusticeItem a2) {
            var tier = a2.getEffectiveTier();
            if (tier == AnvilOfJusticeItem.AnvilTier.SPEAR || tier == AnvilOfJusticeItem.AnvilTier.TRIAL_SPEAR) return true;
        }
        return false;
    }

    private static void renderItemPart(ItemRenderer renderer, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, Player player) {
        renderer.renderStatic(stack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, poseStack, buffer, player.level(), player.getId());
    }

    private static void renderBodyPart(ItemRenderer renderer, PoseStack poseStack, MultiBufferSource buffer, Player player) {
        renderItemPart(renderer, getBodyPartStack(), poseStack, buffer, player);
    }

    private static void renderPonytailAttachedToHead(ItemRenderer renderer, PoseStack poseStack, MultiBufferSource buffer, Player player, float time, double yOffset, double zOffset) {
        float wave1 = Mth.sin(time * 0.14F) * 5.0F;
        float wave2 = Mth.cos(time * 0.12F) * 6.0F;

        poseStack.pushPose();
        poseStack.translate(0.0D, yOffset, zOffset);
        poseStack.mulPose(Axis.ZP.rotationDegrees(wave1 * 0.6F));

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.10D, -0.06D);
        poseStack.mulPose(Axis.XP.rotationDegrees(35.0F + wave1 * 0.4F));
        poseStack.scale(0.32F, 0.34F, 0.34F);
        renderItemPart(renderer, getRedHairWool(), poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.18D, -0.26D);
        poseStack.mulPose(Axis.XP.rotationDegrees(10.0F + wave1 * 0.7F));
        poseStack.scale(0.38F, 0.36F, 0.44F);
        renderItemPart(renderer, getRedHairWool(), poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.0D, -0.02D, -0.44D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-28.0F + wave2));
        poseStack.scale(0.36F, 0.50F, 0.38F);
        renderItemPart(renderer, getRedHairWool(), poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.0D, -0.32D, -0.44D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-12.0F - wave1));
        poseStack.scale(0.26F, 0.46F, 0.28F);
        renderItemPart(renderer, getRedHairWool(), poseStack, buffer, player);
        poseStack.popPose();

        poseStack.popPose();
    }

    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        if (player.isSpectator() || player.isInvisible() || !isHoldingSpear(player)) return;
        if (player == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;

        boolean attackOnly = AnvilConfig.UNDYNE_STAND_VISIBILITY.get() == AnvilConfig.UndyneStandVisibility.ATTACK_ONLY;
        if (attackOnly && attackAnimTicks <= 0) return;

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        float partialTick = event.getPartialTick();

        float time = player.tickCount + partialTick;
        float bobbingY = Mth.sin(time * 0.1F) * 0.10F;
        float bodySway = Mth.cos(time * 0.08F) * 2.5F;
        float idleArmSwing = Mth.sin(time * 0.12F) * 4.5F;

        float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        float headYaw = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot) - bodyYaw;
        float headPitch = Mth.lerp(partialTick, player.xRotO, player.getXRot());

        float combatFactor = 0.0F;
        float animProgress = 0.0F;
        if (player == Minecraft.getInstance().player && attackAnimTicks > 0) {
            float effectiveTicks = Math.max(0.0F, attackAnimTicks - partialTick);
            combatFactor = Mth.clamp(effectiveTicks / 4.0F, 0.0F, 1.0F);
            animProgress = 1.0F - Mth.clamp(effectiveTicks / (float) totalAnimDuration, 0.0F, 1.0F);
        }

        boolean usingSpearInHands = combatFactor > 0.05F && !isShiftAnim;

        double standX = Mth.lerp(combatFactor, 0.62D, 0.0D);
        double standY = Mth.lerp(combatFactor, 1.56D, 1.44D) + bobbingY;
        double standZ = Mth.lerp(combatFactor, -0.82D, 1.05D);
        float forwardLean = Mth.lerp(combatFactor, 10.0F, 18.0F);
        float torsoTwistY = 0.0F;

        float leftArmPitch = -22.0F + idleArmSwing;
        float rightArmPitch = -22.0F - idleArmSwing;
        float leftArmYaw = 0.0F;
        float rightArmYaw = 0.0F;
        double leftShoulderZ = 0.10D;
        double rightShoulderZ = 0.10D;

        if (combatFactor > 0.01F) {
            if (isShiftAnim) {
                if (isBarrageAnim) {
                    float punchWave = Mth.sin(time * 1.9F);
                    leftArmPitch = Mth.lerp(combatFactor, leftArmPitch, -88.0F - Math.max(0.0F, punchWave) * 8.0F);
                    rightArmPitch = Mth.lerp(combatFactor, rightArmPitch, -88.0F - Math.max(0.0F, -punchWave) * 8.0F);
                    leftShoulderZ = 0.12D + combatFactor * (Math.max(0.0F, punchWave) * 0.14D);
                    rightShoulderZ = 0.12D + combatFactor * (Math.max(0.0F, -punchWave) * 0.14D);
                } else {
                    leftArmPitch = Mth.lerp(combatFactor, leftArmPitch, -85.0F);
                    rightArmPitch = Mth.lerp(combatFactor, rightArmPitch, -85.0F);
                    leftShoulderZ = 0.22D;
                    rightShoulderZ = 0.22D;
                }
            } else if (!isSecondaryAnim) {
                float overheadSwing = Mth.lerp(animProgress, -155.0F, -20.0F);
                leftArmPitch = Mth.lerp(combatFactor, leftArmPitch, overheadSwing);
                rightArmPitch = Mth.lerp(combatFactor, rightArmPitch, overheadSwing);
                leftArmYaw = -16.0F * combatFactor;
                rightArmYaw = 16.0F * combatFactor;
                leftShoulderZ = 0.18D;
                rightShoulderZ = 0.18D;
            } else {
                float sweepAngle = Mth.lerp(animProgress, -70.0F, 70.0F);
                torsoTwistY = sweepAngle * 0.7F * combatFactor;
                leftArmPitch = Mth.lerp(combatFactor, leftArmPitch, -85.0F);
                rightArmPitch = Mth.lerp(combatFactor, rightArmPitch, -85.0F);
                leftArmYaw = (-25.0F + sweepAngle * 0.45F) * combatFactor;
                rightArmYaw = (25.0F + sweepAngle * 0.45F) * combatFactor;
                leftShoulderZ = 0.20D;
                rightShoulderZ = 0.20D;
            }
        }

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
        poseStack.translate(standX, standY, standZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(torsoTwistY));
        poseStack.mulPose(Axis.XP.rotationDegrees(forwardLean));
        poseStack.mulPose(Axis.ZP.rotationDegrees(bodySway * (1.0F - combatFactor * 0.6F)));

        poseStack.pushPose();
        poseStack.scale(1.56F, 1.38F, 1.22F);
        renderBodyPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        if (!usingSpearInHands) {
            poseStack.pushPose();
            poseStack.translate(-0.12D, -0.15D, -0.34D);
            poseStack.mulPose(Axis.ZP.rotationDegrees(-35.0F));
            poseStack.scale(1.25F, 1.25F, 1.25F);
            renderItemPart(itemRenderer, getSpearStack(), poseStack, buffer, player);
            poseStack.popPose();
        }

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.56D, 0.02D);
        if (AnvilConfig.UNDYNE_STAND_HEAD_TRACKING.get()) {
            poseStack.mulPose(Axis.YP.rotationDegrees(-headYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(headPitch * 0.7F));
        }
        renderPonytailAttachedToHead(itemRenderer, poseStack, buffer, player, time, 0.24D, -0.14D);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.scale(1.02F, 1.02F, 1.02F);
        renderBodyPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.44D, 0.08D, leftShoulderZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(leftArmYaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees((-10.0F - idleArmSwing) * (1.0F - combatFactor)));
        poseStack.mulPose(Axis.XP.rotationDegrees(leftArmPitch));
        poseStack.scale(0.46F, 1.26F, 0.64F);
        renderBodyPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(-0.44D, 0.08D, rightShoulderZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(rightArmYaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees((10.0F + idleArmSwing) * (1.0F - combatFactor)));
        poseStack.mulPose(Axis.XP.rotationDegrees(rightArmPitch));
        if (usingSpearInHands) {
            poseStack.pushPose();
            poseStack.translate(0.15D, -0.45D, 0.20D);
            poseStack.mulPose(Axis.XP.rotationDegrees(95.0F));
            poseStack.scale(1.30F, 1.30F, 1.30F);
            renderItemPart(itemRenderer, getSpearStack(), poseStack, buffer, player);
            poseStack.popPose();
        }
        poseStack.scale(0.46F, 1.26F, 0.64F);
        renderBodyPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.16D, -0.58D, -0.02D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-4.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(12.0F + bodySway));
        poseStack.scale(0.46F, 1.44F, 0.54F);
        renderBodyPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(-0.16D, -0.55D, 0.05D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(6.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(-10.0F - bodySway));
        poseStack.scale(0.46F, 1.44F, 0.54F);
        renderBodyPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        poseStack.popPose();
    }
}


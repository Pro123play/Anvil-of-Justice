package com.gerson.anvilofjustice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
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
public class RequiemStandRenderer {

    private static final ResourceLocation TURTLE_TEXTURE = new ResourceLocation("minecraft", "textures/entity/turtle/big_sea_turtle.png");
    private static ItemStack enchantedAnvilStack = null;
    private static ItemStack enchantedHairWoolStack = null;
    private static ModelPart turtleHeadPart = null;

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
    private static ItemStack getEnchantedAnvil() {
        if (enchantedAnvilStack == null) {
            enchantedAnvilStack = new ItemStack(Items.ANVIL);
            enchantedAnvilStack.enchant(Enchantments.UNBREAKING, 1);
        }
        return enchantedAnvilStack;
    }

    private static ItemStack getEnchantedHairWool() {
        if (enchantedHairWoolStack == null) {
            enchantedHairWoolStack = new ItemStack(Items.PINK_WOOL);
            enchantedHairWoolStack.enchant(Enchantments.UNBREAKING, 1);
        }
        return enchantedHairWoolStack;
    }

    private static ModelPart getTurtleHeadPart() {
        if (turtleHeadPart == null) {
            ModelPart root = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.TURTLE);
            turtleHeadPart = root.getChild("head");
            turtleHeadPart.setPos(0.0F, 0.0F, 0.0F);
        }
        return turtleHeadPart;
    }

    private static boolean isHoldingRequiem(Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();

        if (main.getItem() instanceof AnvilOfJusticeItem anvil && anvil.getEffectiveTier() == AnvilOfJusticeItem.AnvilTier.REQUIEM) {
            return true;
        }
        if (off.getItem() instanceof AnvilOfJusticeItem anvil && anvil.getEffectiveTier() == AnvilOfJusticeItem.AnvilTier.REQUIEM) {
            return true;
        }
        return false;
    }

    private static void renderItemPart(ItemRenderer renderer, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, Player player) {
        renderer.renderStatic(stack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, poseStack, buffer, player.level(), player.getId());
    }

    private static void renderAnvilPart(ItemRenderer renderer, PoseStack poseStack, MultiBufferSource buffer, Player player) {
        renderItemPart(renderer, getEnchantedAnvil(), poseStack, buffer, player);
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
        renderItemPart(renderer, getEnchantedHairWool(), poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.18D, -0.26D);
        poseStack.mulPose(Axis.XP.rotationDegrees(10.0F + wave1 * 0.7F));
        poseStack.scale(0.38F, 0.36F, 0.44F);
        renderItemPart(renderer, getEnchantedHairWool(), poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.0D, -0.02D, -0.44D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-28.0F + wave2));
        poseStack.scale(0.36F, 0.46F, 0.38F);
        renderItemPart(renderer, getEnchantedHairWool(), poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.0D, -0.28D, -0.42D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-12.0F - wave1));
        poseStack.scale(0.26F, 0.40F, 0.28F);
        renderItemPart(renderer, getEnchantedHairWool(), poseStack, buffer, player);
        poseStack.popPose();

        poseStack.popPose();
    }
    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getEntity() == mc.player
                && mc.options.getCameraType().isFirstPerson()
                && mc.screen == null) {
            return;
        }

        Player player = event.getEntity();
        if (player.isSpectator() || player.isInvisible() || !isHoldingRequiem(player)) return;
        if (player == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;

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

        boolean hasHelmet = AnvilConfig.STAND_TYPE.get() == AnvilConfig.StandType.WITH_HELMET;

        float combatFactor = 0.0F;
        float animProgress = 0.0F;
        if (player == Minecraft.getInstance().player && attackAnimTicks > 0) {
            float effectiveTicks = Math.max(0.0F, attackAnimTicks - partialTick);
            combatFactor = Mth.clamp(effectiveTicks / 4.0F, 0.0F, 1.0F);
            animProgress = 1.0F - Mth.clamp(effectiveTicks / (float) totalAnimDuration, 0.0F, 1.0F);
        }

        boolean usingHammerInHands = combatFactor > 0.05F && !isShiftAnim;

        double standX = Mth.lerp(combatFactor, -0.62D, 0.0D);
        double standY = Mth.lerp(combatFactor, 1.45D, 1.32D) + bobbingY;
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
        poseStack.scale(1.45F, 1.30F, 1.15F);
        renderAnvilPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        if (!usingHammerInHands) {
            poseStack.pushPose();
            poseStack.translate(-0.12D, -0.25D, -0.34D);
            poseStack.mulPose(Axis.ZP.rotationDegrees(-35.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
            poseStack.scale(1.10F, 1.10F, 1.10F);
            HammerModelRenderer.render3DHammer(itemRenderer, poseStack, buffer, player);
            poseStack.popPose();
        }
        poseStack.pushPose();
        if (!hasHelmet) {
            poseStack.translate(0.0D, 0.63D, 0.02D);
            renderPonytailAttachedToHead(itemRenderer, poseStack, buffer, player, time, 0.03D, -0.10D);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            poseStack.scale(1.15F, 1.15F, 1.15F);
            poseStack.translate(0.0D, 0.0D, -0.02D);
            ModelPart head = getTurtleHeadPart();
            head.xRot = 0.0F;
            head.yRot = 0.0F;
            head.zRot = 0.0F;
            VertexConsumer vertexConsumer = ItemRenderer.getFoilBufferDirect(buffer,
                    RenderType.entityCutoutNoCull(TURTLE_TEXTURE), false, true);
            head.render(poseStack, vertexConsumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        } else {
            poseStack.translate(0.0D, 0.62D, 0.03D);
            poseStack.mulPose(Axis.YP.rotationDegrees(-headYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(headPitch * 0.7F));
            renderPonytailAttachedToHead(itemRenderer, poseStack, buffer, player, time, 0.24D, -0.14D);
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
            poseStack.scale(1.05F, 1.05F, 1.05F);
            renderAnvilPart(itemRenderer, poseStack, buffer, player);
        }
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.52D, 0.08D, leftShoulderZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(leftArmYaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees((-12.0F - idleArmSwing) * (1.0F - combatFactor)));
        poseStack.mulPose(Axis.XP.rotationDegrees(leftArmPitch));
        poseStack.scale(0.64F, 1.24F, 0.88F);
        renderAnvilPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(-0.52D, 0.08D, rightShoulderZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(rightArmYaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees((12.0F + idleArmSwing) * (1.0F - combatFactor)));
        poseStack.mulPose(Axis.XP.rotationDegrees(rightArmPitch));
        if (usingHammerInHands) {
            poseStack.pushPose();
            poseStack.translate(0.45D, -0.45D, 0.15D);
            poseStack.mulPose(Axis.XP.rotationDegrees(95.0F));
            if (isSecondaryAnim) poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            poseStack.scale(1.20F, 1.20F, 1.20F);
            HammerModelRenderer.render3DHammer(itemRenderer, poseStack, buffer, player);
            poseStack.popPose();
        }
        poseStack.scale(0.64F, 1.24F, 0.88F);
        renderAnvilPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.20D, -0.58D, -0.03D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-5.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(12.0F + bodySway));
        poseStack.scale(0.48F, 1.22F, 0.56F);
        renderAnvilPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(-0.20D, -0.55D, 0.06D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(7.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(-10.0F - bodySway));
        poseStack.scale(0.48F, 1.18F, 0.56F);
        renderAnvilPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        poseStack.popPose();
    }
}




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
    private static boolean isBarrageAnim = false;

    public static void triggerAttack(boolean barrage) {
        isBarrageAnim = barrage;
        attackAnimTicks = barrage ? Math.max(12, AnvilConfig.BARRAGE_ANVIL_COUNT.get() * 2 + 4) : 12;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && attackAnimTicks > 0) {
            attackAnimTicks--;
            if (attackAnimTicks <= 0) {
                isBarrageAnim = false;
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

        if (main.getItem() instanceof AnvilOfJusticeItem anvil && anvil.getTier() == AnvilOfJusticeItem.AnvilTier.REQUIEM) {
            return true;
        }
        if (off.getItem() instanceof AnvilOfJusticeItem anvil && anvil.getTier() == AnvilOfJusticeItem.AnvilTier.REQUIEM) {
            return true;
        }
        return false;
    }

    private static void renderItemPart(ItemRenderer renderer, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, Player player) {
        renderer.renderStatic(
                stack,
                ItemDisplayContext.FIXED,
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                player.level(),
                player.getId()
        );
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

        // 1. Основание хвоста
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.10D, -0.06D);
        poseStack.mulPose(Axis.XP.rotationDegrees(35.0F + wave1 * 0.4F));
        poseStack.scale(0.32F, 0.34F, 0.34F);
        renderItemPart(renderer, getEnchantedHairWool(), poseStack, buffer, player);
        poseStack.popPose();

        // 2. Верхняя дуга
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.18D, -0.26D);
        poseStack.mulPose(Axis.XP.rotationDegrees(10.0F + wave1 * 0.7F));
        poseStack.scale(0.38F, 0.36F, 0.44F);
        renderItemPart(renderer, getEnchantedHairWool(), poseStack, buffer, player);
        poseStack.popPose();

        // 3. Средний ниспадающий изгиб
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.02D, -0.44D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-28.0F + wave2));
        poseStack.scale(0.36F, 0.46F, 0.38F);
        renderItemPart(renderer, getEnchantedHairWool(), poseStack, buffer, player);
        poseStack.popPose();

        // 4. Нижний кончик хвоста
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
        Player player = event.getEntity();
        if (player.isSpectator() || player.isInvisible() || !isHoldingRequiem(player)) {
            return;
        }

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
        if (player == Minecraft.getInstance().player && attackAnimTicks > 0) {
            float effectiveTicks = Math.max(0.0F, attackAnimTicks - partialTick);
            combatFactor = Mth.clamp(effectiveTicks / 4.0F, 0.0F, 1.0F);
        }

        double standX = Mth.lerp(combatFactor, -0.62D, 0.0D);
        double standY = Mth.lerp(combatFactor, 1.45D, 1.32D) + bobbingY;
        double standZ = Mth.lerp(combatFactor, -0.82D, 1.05D);
        float forwardLean = Mth.lerp(combatFactor, 10.0F, 18.0F);

        float leftArmPitch = -22.0F + idleArmSwing;
        float rightArmPitch = -22.0F - idleArmSwing;
        double leftShoulderZ = 0.10D;
        double rightShoulderZ = 0.10D;

        if (combatFactor > 0.01F) {
            if (isBarrageAnim) {
                float punchWave = Mth.sin(time * 1.9F);
                float leftPunch = Math.max(0.0F, punchWave);
                float rightPunch = Math.max(0.0F, -punchWave);

                leftArmPitch = Mth.lerp(combatFactor, leftArmPitch, -88.0F - leftPunch * 8.0F);
                rightArmPitch = Mth.lerp(combatFactor, rightArmPitch, -88.0F - rightPunch * 8.0F);
                leftShoulderZ = 0.12D + combatFactor * (leftPunch * 0.14D);
                rightShoulderZ = 0.12D + combatFactor * (rightPunch * 0.14D);
            } else {
                leftArmPitch = Mth.lerp(combatFactor, leftArmPitch, -85.0F);
                rightArmPitch = Mth.lerp(combatFactor, rightArmPitch, -85.0F);
                leftShoulderZ = 0.12D + combatFactor * 0.10D;
                rightShoulderZ = 0.12D + combatFactor * 0.10D;
            }
        }

        poseStack.pushPose();

        poseStack.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
        poseStack.translate(standX, standY, standZ);
        poseStack.mulPose(Axis.XP.rotationDegrees(forwardLean));
        poseStack.mulPose(Axis.ZP.rotationDegrees(bodySway * (1.0F - combatFactor * 0.6F)));

        // 1. ТОРС
        poseStack.pushPose();
        poseStack.scale(1.45F, 1.30F, 1.15F);
        renderAnvilPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();

        // 2. ГОЛОВА + ХВОСТ ВОЛОС
        poseStack.pushPose();
        if (!hasHelmet) {
            // Без шлема (черепаха) — хвост посажен прямо на затылок (y = 0.03D, z = -0.10D)
            poseStack.translate(0.0D, 0.63D, 0.02D);

            renderPonytailAttachedToHead(itemRenderer, poseStack, buffer, player, time, 0.03D, -0.10D);

            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));

            float turtleHeadScale = 1.15F;
            poseStack.scale(turtleHeadScale, turtleHeadScale, turtleHeadScale);
            poseStack.translate(0.0D, 0.0D, -0.02D);
            ModelPart head = getTurtleHeadPart();
            head.xRot = 0.0F;
            head.yRot = 0.0F;
            head.zRot = 0.0F;
            VertexConsumer vertexConsumer = ItemRenderer.getFoilBufferDirect(
                    buffer,
                    RenderType.entityCutoutNoCull(TURTLE_TEXTURE),
                    false,
                    true
            );
            head.render(poseStack, vertexConsumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        } else {
// В шлеме (наковальня) — хвост выше (y = 0.24D, z = -0.14D) и крутится вместе со шлемом
            poseStack.translate(0.0D, 0.62D, 0.03D);
            poseStack.mulPose(Axis.YP.rotationDegrees(-headYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(headPitch * 0.7F));
            renderPonytailAttachedToHead(itemRenderer, poseStack, buffer, player, time, 0.24D, -0.14D);
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
            poseStack.scale(1.05F, 1.05F, 1.05F);
            renderAnvilPart(itemRenderer, poseStack, buffer, player);
        }
        poseStack.popPose();
// 3. ЛЕВАЯ РУКА
        poseStack.pushPose();
        poseStack.translate(0.52D, 0.08D, leftShoulderZ);
        poseStack.mulPose(Axis.ZP.rotationDegrees((-12.0F - idleArmSwing) * (1.0F - combatFactor)));
        poseStack.mulPose(Axis.XP.rotationDegrees(leftArmPitch));
        poseStack.scale(0.64F, 1.24F, 0.88F);
        renderAnvilPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();
// 4. ПРАВАЯ РУКА
        poseStack.pushPose();
        poseStack.translate(-0.52D, 0.08D, rightShoulderZ);
        poseStack.mulPose(Axis.ZP.rotationDegrees((12.0F + idleArmSwing) * (1.0F - combatFactor)));
        poseStack.mulPose(Axis.XP.rotationDegrees(rightArmPitch));
        poseStack.scale(0.64F, 1.24F, 0.88F);
        renderAnvilPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();
// 5. ЛЕВАЯ НОГА
        poseStack.pushPose();
        poseStack.translate(0.20D, -0.58D, -0.03D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-5.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(12.0F + bodySway));
        poseStack.scale(0.48F, 1.22F, 0.56F);
        renderAnvilPart(itemRenderer, poseStack, buffer, player);
        poseStack.popPose();
// 6. ПРАВАЯ НОГА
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
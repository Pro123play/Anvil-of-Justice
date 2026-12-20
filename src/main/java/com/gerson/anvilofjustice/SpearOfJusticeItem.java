package com.gerson.anvilofjustice;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SpearOfJusticeItem extends AnvilOfJusticeItem {

    public SpearOfJusticeItem(AnvilTier tier) {
        super(tier);
    }

    @Override
    public void performAttack(Level level, Player player, boolean isSecondary, boolean autoTarget, boolean isShiftDown) {
        if (level.isClientSide || player.getCooldowns().isOnCooldown(this)) return;

        boolean shiftActive = isShiftDown || player.isShiftKeyDown();
        ItemStack heldStack = (player.getMainHandItem().getItem() == this) ? player.getMainHandItem() : player.getOffhandItem();
        if (isTrial() && !heldStack.isEmpty()) {
            consumeTrialCharge(heldStack, player);
        }

        float dualMult = getDualStandStatMultiplier(player);
        int cooldown = AnvilConfig.SPEAR_COOLDOWN_TICKS.get();
        LivingEntity lockedTarget = autoTarget ? findNearestVisibleTarget(level, player, 40.0D) : null;

        if (player instanceof ServerPlayer serverPlayer && shiftActive) {
            if (isSecondary) {
                boolean forceTimeStopTarget = autoTarget || AnvilConfig.FORCE_TIMESTOP_AUTOTARGET.get();
                JusticeAbilitiesHandler.activateRequiemTimeStop(serverPlayer, serverPlayer.position(), forceTimeStopTarget, true);
            } else {
                JusticeAbilitiesHandler.activateStandBarrage(serverPlayer, autoTarget, true);
            }
            player.getCooldowns().addCooldown(this, cooldown * 2);
            return;
        }

        double speed = AnvilConfig.SPEAR_THROW_SPEED.get();
        if (isSecondary) {
            Vec3 eyePos = player.getEyePosition();
            Vec3 look = (lockedTarget != null)
                    ? lockedTarget.getBoundingBox().getCenter().subtract(eyePos).normalize()
                    : player.getLookAngle();
            Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize().scale(0.5);
            Vec3 up = right.cross(look).normalize().scale(0.5);
            Vec3[] offsets = new Vec3[]{
                    right.add(up), right.subtract(up),
                    right.scale(-1).add(up), right.scale(-1).subtract(up)
            };
            for (Vec3 off : offsets) {
                Vec3 pos = eyePos.add(look.scale(1.5)).add(off);
                JusticeSpearEntity spear = new JusticeSpearEntity(level, player, pos);
                spear.setDamageMultiplier(dualMult);
                spear.launch(look.scale(speed));
                level.addFreshEntity(spear);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 0.7F);
        } else {
            Vec3 lookPoint = (lockedTarget != null)
                    ? lockedTarget.position()
                    : player.pick(35.0D, 0.0F, false).getLocation();
            double height = AnvilConfig.SPEAR_SPAWN_HEIGHT.get();
            List<Vec3> targets = findGridTargets(level, player, lookPoint, AnvilTier.SPEAR, autoTarget);
            for (Vec3 pos : targets) {
                JusticeSpearEntity spear = new JusticeSpearEntity(level, player, new Vec3(pos.x, pos.y + height, pos.z));
                spear.setDamageMultiplier(dualMult);
                spear.launch(new Vec3(0, -1.8, 0));
                level.addFreshEntity(spear);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.6F, 1.4F);
        }
        player.getCooldowns().addCooldown(this, cooldown);
    }
}

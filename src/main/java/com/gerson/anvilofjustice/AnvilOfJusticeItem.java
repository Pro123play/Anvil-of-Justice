package com.gerson.anvilofjustice;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AnvilOfJusticeItem extends Item {

    public enum AnvilTier {
        NORMAL,
        REQUIEM,
        UNDYING,
        TRUE
    }

    private final AnvilTier tier;

    public AnvilOfJusticeItem(AnvilTier tier) {
        super(new Item.Properties()
                .stacksTo(1)
                .rarity(tier == AnvilTier.NORMAL ? Rarity.RARE : Rarity.EPIC)
                .fireResistant()
        );
        this.tier = tier;
    }

    public AnvilTier getTier() {
        return tier;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return 0.0F;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (tier == AnvilTier.TRUE) {
            tooltip.add(Component.translatable("tooltip.anvilofjustice.true_anvil")
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
        } else if (tier == AnvilTier.UNDYING) {
            tooltip.add(Component.translatable("tooltip.anvilofjustice.undying_anvil")
                    .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
        } else if (tier == AnvilTier.REQUIEM) {
            tooltip.add(Component.literal("\"I'm ancient!\"")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
        } else {
            tooltip.add(Component.literal("\"I'm old!\"")
                    .withStyle(ChatFormatting.GREEN, ChatFormatting.ITALIC));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }

    public static boolean isValidTarget(LivingEntity entity, Player attacker) {
        if (!entity.isAlive() || entity == attacker) return false;

        if (AnvilConfig.PROTECT_TAMED_PETS.get() && entity instanceof TamableAnimal tamable && tamable.isTame()) {
            return false;
        }

        ResourceLocation id = EntityType.getKey(entity.getType());
        if (id != null && AnvilConfig.IGNORED_MOBS.get().contains(id.toString())) {
            return false;
        }

        return true;
    }

    @Nullable
    public static LivingEntity findNearestVisibleTarget(Level level, Player player, double range) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getLookAngle().normalize();
        AABB searchBox = player.getBoundingBox().inflate(range);

        List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, searchBox,
                e -> isValidTarget(e, player) && player.hasLineOfSight(e));

        LivingEntity bestTarget = null;
        double bestDistSqr = Double.MAX_VALUE;

        for (LivingEntity target : candidates) {
            Vec3 toTarget = target.getBoundingBox().getCenter().subtract(eyePos).normalize();
            if (lookVec.dot(toTarget) > 0.5D) {
                double distSqr = target.distanceToSqr(player);
                if (distSqr < bestDistSqr) {
                    bestDistSqr = distSqr;
                    bestTarget = target;
                }
            }
        }
        return bestTarget;
    }

    public void performAttack(Level level, Player player, boolean isSecondary, boolean autoTarget, boolean isShiftDown) {
        if (level.isClientSide || player.getCooldowns().isOnCooldown(this)) return;

        LivingEntity lockedTarget = autoTarget ? findNearestVisibleTarget(level, player, 40.0D) : null;

        if (player instanceof ServerPlayer serverPlayer && (isShiftDown || player.isShiftKeyDown())) {
            if (tier == AnvilTier.NORMAL) {
                if (isSecondary) {
                    JusticeAbilitiesHandler.activateHeavyShot(serverPlayer, lockedTarget);
                } else {
                    Vec3 fallbackPos = (lockedTarget != null) ? lockedTarget.position() : player.pick(35.0D, 0.0F, false).getLocation();
                    JusticeAbilitiesHandler.activateOldWarriorShockwave(serverPlayer, fallbackPos);
                }
                player.getCooldowns().addCooldown(this, AnvilConfig.COOLDOWN_TICKS.get() * 2);
                return;
            } else if (tier == AnvilTier.REQUIEM) {
                if (isSecondary) {
                    boolean forceTimeStopTarget = autoTarget || AnvilConfig.FORCE_TIMESTOP_AUTOTARGET.get();
                    JusticeAbilitiesHandler.activateRequiemTimeStop(serverPlayer, serverPlayer.position(), forceTimeStopTarget);
                } else {
                    JusticeAbilitiesHandler.activateStandBarrage(serverPlayer, autoTarget);
                }
                player.getCooldowns().addCooldown(this, AnvilConfig.COOLDOWN_TICKS.get() * 2);
                return;
            } else if (tier == AnvilTier.UNDYING && !isSecondary) {
                JusticeAbilitiesHandler.activateParry(serverPlayer);
                player.getCooldowns().addCooldown(this, AnvilConfig.COOLDOWN_TICKS.get() * 2);
                return;
            } else if (tier == AnvilTier.TRUE) {
                if (isSecondary) {
                    Vec3 center = (lockedTarget != null) ? lockedTarget.position() : player.pick(35.0D, 0.0F, false).getLocation();
                    JusticeAbilitiesHandler.activateHammerBarrageRing(serverPlayer, center);
                } else {
                    JusticeAbilitiesHandler.activateGreenSoulDome(serverPlayer);
                }
                player.getCooldowns().addCooldown(this, AnvilConfig.COOLDOWN_TICKS.get() * 2);
                return;
            }
        }

        if (isSecondary) {
            Vec3 eyePos = player.getEyePosition();
            Vec3 look = (lockedTarget != null)
                    ? lockedTarget.getBoundingBox().getCenter().subtract(eyePos).normalize()
                    : player.getLookAngle();
            double speed = AnvilConfig.THROW_SPEED.get();

            if (tier == AnvilTier.NORMAL) {
                JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, eyePos.x + look.x, eyePos.y - 0.3, eyePos.z + look.z, player, tier);
                anvil.launchStraight(look.scale(speed));
                level.addFreshEntity(anvil);
            } else if (tier == AnvilTier.REQUIEM) {
                Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize().scale(0.5);
                Vec3 up = right.cross(look).normalize().scale(0.5);
                Vec3[] offsets = {
                        right.add(up), right.subtract(up),
                        right.scale(-1).add(up), right.scale(-1).subtract(up)
                };
                for (Vec3 off : offsets) {
                    Vec3 pos = eyePos.add(look.scale(1.5)).add(off);
                    JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, pos.x, pos.y, pos.z, player, tier);
                    anvil.launchStraight(look.scale(speed));
                    level.addFreshEntity(anvil);
                }
            } else if (tier == AnvilTier.UNDYING) {
                Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize().scale(0.9);
                Vec3 up = right.cross(look).normalize().scale(0.9);
                Vec3[] offsets = {
                        Vec3.ZERO, right, right.scale(-1), up, up.scale(-1)
                };
                for (Vec3 off : offsets) {
                    Vec3 pos = eyePos.add(look.scale(1.6)).add(off);
                    JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, pos.x, pos.y, pos.z, player, tier);
                    anvil.launchStraight(look.scale(speed * 1.1));
                    level.addFreshEntity(anvil);
                }
            } else {
                Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize().scale(1.0);
                Vec3 up = right.cross(look).normalize().scale(1.0);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        Vec3 pos = eyePos.add(look.scale(1.8)).add(right.scale(dx)).add(up.scale(dy));
                        JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, pos.x, pos.y, pos.z, player, tier);
                        anvil.launchStraight(look.scale(speed));
                        level.addFreshEntity(anvil);
                    }
                }
            }
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, tier == AnvilTier.TRUE ? 0.4F : 0.7F);

        } else {
            Vec3 lookPoint;
            if (lockedTarget != null) {
                lookPoint = lockedTarget.position();
            } else {
                HitResult hit = player.pick(35.0D, 0.0F, false);
                lookPoint = hit.getLocation();
            }
            double height = AnvilConfig.SPAWN_HEIGHT.get();
            if (tier == AnvilTier.NORMAL) {
                Vec3 targetPos = (lockedTarget != null) ? lockedTarget.position() : findSingleTarget(level, player, lookPoint);
                JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, targetPos.x, targetPos.y + height, targetPos.z, player, tier);
                level.addFreshEntity(anvil);
            } else {
                List<Vec3> targets = findGridTargets(level, player, lookPoint, tier, autoTarget);
                for (Vec3 pos : targets) {
                    JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, pos.x, pos.y + height, pos.z, player, tier);
                    level.addFreshEntity(anvil);
                }
            }
            level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.6F, tier == AnvilTier.TRUE ? 2.0F : 1.4F);
        }
        player.getCooldowns().addCooldown(this, AnvilConfig.COOLDOWN_TICKS.get());
    }

    private Vec3 findSingleTarget(Level level, Player player, Vec3 lookPoint) {
        AABB box = new AABB(lookPoint, lookPoint).inflate(4.5D);
        List<Monster> mobs = level.getEntitiesOfClass(Monster.class, box, m -> isValidTarget(m, player));
        if (!mobs.isEmpty()) {
            mobs.sort(Comparator.comparingDouble(m -> m.distanceToSqr(lookPoint)));
            return mobs.get(0).position();
        }
        return lookPoint;
    }

    private List<Vec3> findGridTargets(Level level, Player player, Vec3 center, AnvilTier currentTier, boolean autoTarget) {
        double searchRadius = (currentTier == AnvilTier.TRUE) ? 11.0D : 9.0D;
        AABB box = new AABB(center, center).inflate(searchRadius);
        List<LivingEntity> mobs = autoTarget
                ? level.getEntitiesOfClass(LivingEntity.class, box, m -> isValidTarget(m, player) && player.hasLineOfSight(m))
                : new ArrayList<>(level.getEntitiesOfClass(Monster.class, box, m -> isValidTarget(m, player)));
        mobs.sort(Comparator.comparingDouble(m -> m.distanceToSqr(center)));

        List<Vec3> gridOffsets = new ArrayList<>();
        if (currentTier == AnvilTier.TRUE) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    gridOffsets.add(new Vec3(x, 0, z));
                }
            }
        } else if (currentTier == AnvilTier.UNDYING) {
            gridOffsets.add(new Vec3(0, 0, 0));
            gridOffsets.add(new Vec3(1, 0, 0));
            gridOffsets.add(new Vec3(-1, 0, 0));
            gridOffsets.add(new Vec3(0, 0, 1));
            gridOffsets.add(new Vec3(0, 0, -1));
        } else {
            gridOffsets.add(new Vec3(0.5, 0, 0.5));
            gridOffsets.add(new Vec3(-0.5, 0, 0.5));
            gridOffsets.add(new Vec3(0.5, 0, -0.5));
            gridOffsets.add(new Vec3(-0.5, 0, -0.5));
        }

        List<Vec3> result = new ArrayList<>();
        for (int i = 0; i < gridOffsets.size(); i++) {
            if (i < mobs.size()) {
                result.add(mobs.get(i).position());
            } else {
                result.add(center.add(gridOffsets.get(i)));
            }
        }
        return result;
    }
}

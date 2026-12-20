package com.gerson.anvilofjustice;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID)
public class JusticeAbilitiesHandler {

    private static final Map<UUID, Integer> GREEN_SOUL_DOME_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> PARRY_WINDOW_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> STAND_BARRAGE_TICKS = new HashMap<>();
    private static final Map<UUID, Boolean> STAND_BARRAGE_AUTOTARGET = new HashMap<>();
    private static final Map<UUID, Boolean> STAND_BARRAGE_SPEARS = new HashMap<>();
    private static final Map<UUID, Long> UNDYING_WILL_COOLDOWN = new HashMap<>();
    private static final Map<UUID, Long> ORBIT_RETALIATE_COOLDOWN = new HashMap<>();

    public static void activateOldWarriorShockwave(ServerPlayer player, Vec3 fallbackPos) {
        ServerLevel level = player.serverLevel();
        float dualMult = AnvilOfJusticeItem.getDualStandStatMultiplier(player);
        AABB box = player.getBoundingBox().inflate(5.0D);
        List<LivingEntity> enemies = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> AnvilOfJusticeItem.isValidTarget(e, player));

        for (LivingEntity enemy : enemies) {
            Vec3 push = enemy.position().subtract(player.position()).normalize().scale(1.1D);
            enemy.setDeltaMovement(push.x, 0.45D, push.z);
            enemy.hurtMarked = true;
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
        }

        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.8F);
        JusticeParticles.spawn(level, ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5, player.getZ(), 25, 2.0, 0.2, 2.0, 0.1);
        player.displayClientMessage(Component.translatable("message.anvilofjustice.warrior_shockwave").withStyle(ChatFormatting.GREEN), true);

        Vec3 dropPos = fallbackPos;
        if (!enemies.isEmpty()) {
            enemies.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));
            dropPos = enemies.get(0).position();
        }
        JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, dropPos.x, dropPos.y + AnvilConfig.SPAWN_HEIGHT.get(), dropPos.z, player, AnvilOfJusticeItem.AnvilTier.NORMAL);
        anvil.setDamageMultiplier(1.5F * dualMult);
        level.addFreshEntity(anvil);
    }

    public static void activateHeavyShot(ServerPlayer player, LivingEntity lockedTarget) {
        ServerLevel level = player.serverLevel();
        float dualMult = AnvilOfJusticeItem.getDualStandStatMultiplier(player);
        Vec3 eyePos = player.getEyePosition();
        Vec3 look = (lockedTarget != null)
                ? lockedTarget.getBoundingBox().getCenter().subtract(eyePos).normalize()
                : player.getLookAngle();
        double speed = AnvilConfig.THROW_SPEED.get() * 1.45D;

        JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, eyePos.x + look.x, eyePos.y - 0.2, eyePos.z + look.z, player, AnvilOfJusticeItem.AnvilTier.NORMAL);
        anvil.setDamageMultiplier(2.0F * dualMult);
        anvil.launchStraight(look.scale(speed));
        level.addFreshEntity(anvil);

        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 1.0F, 0.6F);
        player.displayClientMessage(Component.translatable("message.anvilofjustice.heavy_shot").withStyle(ChatFormatting.GREEN), true);
    }

    public static void activateStandBarrage(ServerPlayer player, boolean autoTarget, boolean useSpears) {
        float dualMult = AnvilOfJusticeItem.getDualStandStatMultiplier(player);
        int baseCount = useSpears ? AnvilConfig.SPEAR_BARRAGE_COUNT.get() : AnvilConfig.BARRAGE_ANVIL_COUNT.get();
        int count = Math.max(1, Math.round(baseCount * dualMult));
        STAND_BARRAGE_TICKS.put(player.getUUID(), count * 2);
        STAND_BARRAGE_AUTOTARGET.put(player.getUUID(), autoTarget);
        STAND_BARRAGE_SPEARS.put(player.getUUID(), useSpears);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.6F);
        player.displayClientMessage(Component.translatable("message.anvilofjustice.stand_barrage").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
    }

    public static void activateRequiemTimeStop(ServerPlayer player, Vec3 center, boolean forceAutoTarget, boolean useSpears) {
        ServerLevel level = player.serverLevel();
        float dualMult = AnvilOfJusticeItem.getDualStandStatMultiplier(player);
        int baseFreeze = useSpears ? AnvilConfig.SPEAR_TIME_STOP_TICKS.get() : AnvilConfig.TIME_STOP_TICKS.get();
        int freezeTicks = Math.max(10, Math.round(baseFreeze * dualMult));
        double radius = useSpears ? AnvilConfig.SPEAR_TIME_STOP_RADIUS.get() : AnvilConfig.TIME_STOP_RADIUS.get();

        AABB area = player.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                e -> AnvilOfJusticeItem.isValidTarget(e, player));

        targets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));

        for (LivingEntity target : targets) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, freezeTicks, 127, false, false, false));
            target.addEffect(new MobEffectInstance(MobEffects.JUMP, freezeTicks, 128, false, false, false));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, freezeTicks, 5, false, false, false));
            target.setDeltaMovement(Vec3.ZERO);
            target.hurtMarked = true;

            JusticeParticles.spawn(level, ParticleTypes.END_ROD, target.getX(), target.getY() + target.getBbHeight() + 0.3D, target.getZ(), 3, 0.2, 0.1, 0.2, 0.0);
        }

        int ringPoints = Math.max(24, (int) (radius * 5));
        for (int i = 0; i < ringPoints; i++) {
            double angle = (2.0 * Math.PI * i) / ringPoints;
            double px = player.getX() + Math.cos(angle) * radius;
            double pz = player.getZ() + Math.sin(angle) * radius;
            JusticeParticles.spawn(level, ParticleTypes.END_ROD, px, player.getY() + 0.25D, pz, 1, 0.0, 0.05, 0.0, 0.0);
        }

        double height = useSpears ? AnvilConfig.SPEAR_SPAWN_HEIGHT.get() : AnvilConfig.SPAWN_HEIGHT.get();
        int baseProjectiles = forceAutoTarget ? Math.max(6, targets.size()) : 6;
        int projectileCount = Math.max(1, Math.round(baseProjectiles * dualMult));
        for (int i = 0; i < projectileCount; i++) {
            double angle = (2.0 * Math.PI * i) / projectileCount;
            boolean lockOnMob = forceAutoTarget && !targets.isEmpty();
            LivingEntity targetMob = lockOnMob ? targets.get(i % targets.size()) : null;

            double ox = (targetMob != null) ? targetMob.getX() : player.getX() + Math.cos(angle) * (radius * 0.5);
            double oz = (targetMob != null) ? targetMob.getZ() : player.getZ() + Math.sin(angle) * (radius * 0.5);
            double oy = (targetMob != null) ? targetMob.getY() : player.getY();

            if (useSpears) {
                JusticeSpearEntity spear = new JusticeSpearEntity(level, player, new Vec3(ox, oy + height, oz));
                spear.setDamageMultiplier(1.3F * dualMult);
                spear.launch(new Vec3(0, -1.8, 0));
                level.addFreshEntity(spear);
            } else {
                JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, ox, oy + height, oz, player, AnvilOfJusticeItem.AnvilTier.REQUIEM);
                anvil.setDamageMultiplier(1.3F * dualMult);
                level.addFreshEntity(anvil);
            }
        }

        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.5F, 1.8F);
        player.displayClientMessage(Component.translatable("message.anvilofjustice.requiem_timestop").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
    }

    public static void activateGreenSoulDome(ServerPlayer player) {
        int durationTicks = AnvilConfig.GREEN_SOUL_DOME_SECONDS.get() * 20;
        GREEN_SOUL_DOME_TICKS.put(player.getUUID(), durationTicks);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.5F);
        player.displayClientMessage(Component.translatable("message.anvilofjustice.green_soul_dome").withStyle(ChatFormatting.GREEN), true);
    }

    public static void activateHammerBarrageRing(ServerPlayer player, Vec3 targetCenter) {
        ServerLevel level = player.serverLevel();
        float dualMult = AnvilOfJusticeItem.getDualStandStatMultiplier(player);
        int count = Math.max(1, Math.round(AnvilConfig.RING_ANVIL_COUNT.get() * dualMult));
        double radius = 4.5D;
        double heightOffset = 5.5D;
        double speed = AnvilConfig.THROW_SPEED.get() * 1.15D;

        for (int i = 0; i < count; i++) {
            double angle = (2.0 * Math.PI * i) / count;
            double sx = targetCenter.x + Math.cos(angle) * radius;
            double sy = targetCenter.y + heightOffset;
            double sz = targetCenter.z + Math.sin(angle) * radius;

            Vec3 spawnPos = new Vec3(sx, sy, sz);
            Vec3 dirToCenter = targetCenter.add(0, 0.5, 0).subtract(spawnPos).normalize();

            JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, sx, sy, sz, player, AnvilOfJusticeItem.AnvilTier.TRUE);
            anvil.setDamageMultiplier(dualMult);
            anvil.launchStraight(dirToCenter.scale(speed));
            level.addFreshEntity(anvil);
        }

        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 1.8F);
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 1.8F);
        JusticeParticles.spawn(level, ParticleTypes.SOUL_FIRE_FLAME, targetCenter.x, targetCenter.y + 0.5, targetCenter.z, 35, 1.2, 0.5, 1.2, 0.08);
    }

    public static void activateParry(ServerPlayer player) {
        PARRY_WINDOW_TICKS.put(player.getUUID(), 16);
        player.level().playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0F, 1.6F);
        player.displayClientMessage(Component.translatable("message.anvilofjustice.parry_ready").withStyle(ChatFormatting.YELLOW), true);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        UUID id = player.getUUID();

        if (STAND_BARRAGE_TICKS.containsKey(id)) {
            int left = STAND_BARRAGE_TICKS.get(id) - 1;
            if (left <= 0) {
                STAND_BARRAGE_TICKS.remove(id);
                STAND_BARRAGE_AUTOTARGET.remove(id);
                STAND_BARRAGE_SPEARS.remove(id);
            } else {
                STAND_BARRAGE_TICKS.put(id, left);
                if (left % 2 == 0) {
                    boolean autoTarget = STAND_BARRAGE_AUTOTARGET.getOrDefault(id, false);
                    boolean useSpears = STAND_BARRAGE_SPEARS.getOrDefault(id, false);
                    float dualMult = AnvilOfJusticeItem.getDualStandStatMultiplier(player);
                    Vec3 eyePos = player.getEyePosition();
                    Vec3 look = player.getLookAngle();
                    Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
                    double sideOffset = ((left / 2) % 2 == 0) ? 0.65D : -0.65D;
                    double upOffset = ((left / 4) % 2 == 0) ? 0.35D : 0.10D;

                    Vec3 spawnPos = eyePos.add(look.scale(1.2)).add(right.scale(sideOffset)).add(0, upOffset, 0);
                    LivingEntity target = autoTarget
                            ? AnvilOfJusticeItem.findNearestVisibleTarget(player.level(), player, 40.0D)
                            : null;
                    Vec3 shotDir = (target != null)
                            ? new Vec3(target.getX(), target.getEyeY() - 0.25D, target.getZ()).subtract(spawnPos).normalize()
                            : look;

                    if (useSpears) {
                        JusticeSpearEntity spear = new JusticeSpearEntity(player.level(), player, spawnPos);
                        spear.setDamageMultiplier(dualMult);
                        spear.launch(shotDir.scale(AnvilConfig.SPEAR_THROW_SPEED.get() * 1.2D));
                        player.level().addFreshEntity(spear);
                    } else {
                        JusticeAnvilEntity anvil = new JusticeAnvilEntity(player.level(), spawnPos.x, spawnPos.y, spawnPos.z, player, AnvilOfJusticeItem.AnvilTier.REQUIEM);
                        anvil.setDamageMultiplier(dualMult);
                        anvil.launchStraight(shotDir.scale(AnvilConfig.THROW_SPEED.get() * 1.2D));
                        player.level().addFreshEntity(anvil);
                    }
                    player.level().playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.7F, 1.5F);
                }
            }
        }

        if (PARRY_WINDOW_TICKS.containsKey(id)) {
            int left = PARRY_WINDOW_TICKS.get(id) - 1;
            if (left <= 0) PARRY_WINDOW_TICKS.remove(id);
            else PARRY_WINDOW_TICKS.put(id, left);
        }

        if (GREEN_SOUL_DOME_TICKS.containsKey(id)) {
            int left = GREEN_SOUL_DOME_TICKS.get(id) - 1;
            if (left <= 0) GREEN_SOUL_DOME_TICKS.remove(id);
            else {
                GREEN_SOUL_DOME_TICKS.put(id, left);
                tickGreenSoulDome(player, left);
            }
        }
    }

    private static void tickGreenSoulDome(ServerPlayer player, int ticksLeft) {
        ServerLevel level = player.serverLevel();
        double radius = 3.8D;
        if (ticksLeft % 2 == 0) {
            for (int i = 0; i < 18; i++) {
                double theta = Math.random() * 2.0 * Math.PI;
                double phi = Math.acos(2.0 * Math.random() - 1.0);
                double px = player.getX() + radius * Math.sin(phi) * Math.cos(theta);
                double py = player.getY() + 1.0 + radius * Math.cos(phi);
                double pz = player.getZ() + radius * Math.sin(phi) * Math.sin(theta);
                JusticeParticles.spawn(level, ParticleTypes.HAPPY_VILLAGER, px, py, pz, 1, 0, 0, 0, 0);
            }
        }
        AABB domeBox = player.getBoundingBox().inflate(radius);
        List<Projectile> projectiles = level.getEntitiesOfClass(Projectile.class, domeBox, p -> p.getOwner() != player);
        for (Projectile proj : projectiles) {
            proj.setDeltaMovement(proj.getDeltaMovement().scale(-1.3D));
            proj.setOwner(player);
            level.playSound(null, proj.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.7F, 1.9F);
        }
        List<LivingEntity> enemies = level.getEntitiesOfClass(LivingEntity.class, domeBox, e -> AnvilOfJusticeItem.isValidTarget(e, player));
        for (LivingEntity enemy : enemies) {
            Vec3 push = enemy.position().subtract(player.position()).normalize().scale(0.85D);
            enemy.setDeltaMovement(push.x, 0.35D, push.z);
            enemy.hurtMarked = true;
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getEntity() instanceof ServerPlayer player)) return;
        UUID id = player.getUUID();
        Entity attacker = event.getSource().getEntity();
        float dualMult = AnvilOfJusticeItem.getDualStandStatMultiplier(player);

        if (PARRY_WINDOW_TICKS.containsKey(id)) {
            event.setCanceled(true);
            PARRY_WINDOW_TICKS.remove(id);
            player.invulnerableTime = 20;
            player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.2F, 1.7F);
            player.displayClientMessage(Component.translatable("message.anvilofjustice.parry_success").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
            if (attacker instanceof LivingEntity target && AnvilOfJusticeItem.isValidTarget(target, player)) {
                Vec3 eyePos = player.getEyePosition();
                Vec3 dir = target.getBoundingBox().getCenter().subtract(eyePos).normalize();
                JusticeAnvilEntity counterAnvil = new JusticeAnvilEntity(player.level(), eyePos.x + dir.x, eyePos.y, eyePos.z + dir.z, player, AnvilOfJusticeItem.AnvilTier.UNDYING);
                counterAnvil.setDamageMultiplier(AnvilConfig.PARRY_DAMAGE_MULTIPLIER.get().floatValue() * dualMult);
                counterAnvil.launchStraight(dir.scale(AnvilConfig.THROW_SPEED.get() * 1.4D));
                player.level().addFreshEntity(counterAnvil);
            }
            return;
        }

        boolean holdingUndying = isHoldingTier(player, AnvilOfJusticeItem.AnvilTier.UNDYING);
        if (holdingUndying && attacker instanceof LivingEntity target && AnvilOfJusticeItem.isValidTarget(target, player)) {
            long now = player.level().getGameTime();
            long lastShot = ORBIT_RETALIATE_COOLDOWN.getOrDefault(id, 0L);
            if (now - lastShot >= 30) {
                ORBIT_RETALIATE_COOLDOWN.put(id, now);
                Vec3 start = player.position().add(0, 1.5, 0);
                Vec3 dir = target.getBoundingBox().getCenter().subtract(start).normalize();
                JusticeAnvilEntity orbitAnvil = new JusticeAnvilEntity(player.level(), start.x, start.y, start.z, player, AnvilOfJusticeItem.AnvilTier.UNDYING);
                orbitAnvil.setDamageMultiplier(dualMult);
                orbitAnvil.launchStraight(dir.scale(AnvilConfig.THROW_SPEED.get()));
                player.level().addFreshEntity(orbitAnvil);
                player.level().playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.8F, 1.4F);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (!hasTierInInventory(player, AnvilOfJusticeItem.AnvilTier.TRUE)) return;

        UUID id = player.getUUID();
        long now = player.level().getGameTime();
        long lastTrigger = UNDYING_WILL_COOLDOWN.getOrDefault(id, -100000L);
        long cooldownTicks = AnvilConfig.UNDYING_WILL_COOLDOWN_SECONDS.get() * 20L;

        if (now - lastTrigger >= cooldownTicks) {
            UNDYING_WILL_COOLDOWN.put(id, now);
            event.setCanceled(true);
            player.setHealth(8.0F);
            player.removeAllEffects();
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1));
            ServerLevel level = player.serverLevel();
            level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.2F, 0.6F);
            JusticeParticles.spawn(level, ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0, player.getZ(), 50, 0.5, 0.8, 0.5, 0.2);
            player.displayClientMessage(Component.translatable("message.anvilofjustice.undying_will").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
            Entity killer = event.getSource().getEntity();
            if (killer instanceof LivingEntity target && AnvilOfJusticeItem.isValidTarget(target, player)) {
                float dualMult = AnvilOfJusticeItem.getDualStandStatMultiplier(player);
                JusticeAnvilEntity wrathAnvil = new JusticeAnvilEntity(level, target.getX(), target.getY() + 10.0, target.getZ(), player, AnvilOfJusticeItem.AnvilTier.TRUE);
                wrathAnvil.setDamageMultiplier(3.0F * dualMult);
                level.addFreshEntity(wrathAnvil);
            }
        }
    }

    private static boolean isHoldingTier(Player player, AnvilOfJusticeItem.AnvilTier tier) {
        return (player.getMainHandItem().getItem() instanceof AnvilOfJusticeItem a1 && a1.getEffectiveTier() == tier)
                || (player.getOffhandItem().getItem() instanceof AnvilOfJusticeItem a2 && a2.getEffectiveTier() == tier);
    }

    private static boolean hasTierInInventory(Player player, AnvilOfJusticeItem.AnvilTier tier) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof AnvilOfJusticeItem a && a.getEffectiveTier() == tier) return true;
        }
        return isHoldingTier(player, tier);
    }
}

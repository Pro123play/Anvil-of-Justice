package com.gerson.anvilofjustice;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
        TRUE,
        HAMMER,
        SPEAR,
        TRIAL_TRUE,
        TRIAL_SPEAR
    }

    private final AnvilTier tier;
    private final Multimap<Attribute, AttributeModifier> hammerModifiers;

    public AnvilOfJusticeItem(AnvilTier tier) {
        super(new Item.Properties()
                .stacksTo(1)
                .rarity(tier == AnvilTier.NORMAL || tier == AnvilTier.HAMMER ? Rarity.RARE : Rarity.EPIC)
                .fireResistant()
        );
        this.tier = tier;

        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        if (tier == AnvilTier.HAMMER) {
            builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 11.0D, AttributeModifier.Operation.ADDITION));
            builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.2D, AttributeModifier.Operation.ADDITION));
        }
        this.hammerModifiers = builder.build();
    }

    public AnvilTier getTier() {
        return tier;
    }

    public AnvilTier getEffectiveTier() {
        if (tier == AnvilTier.TRIAL_TRUE) return AnvilTier.TRUE;
        if (tier == AnvilTier.TRIAL_SPEAR) return AnvilTier.SPEAR;
        return tier;
    }

    public boolean isTrial() {
        return tier == AnvilTier.TRIAL_TRUE || tier == AnvilTier.TRIAL_SPEAR;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (tier == AnvilTier.HAMMER && slot == EquipmentSlot.MAINHAND) {
            double damage = AnvilConfig.HAMMER_MELEE_DAMAGE.get();
            ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
            builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", damage - 1.0D, AttributeModifier.Operation.ADDITION));
            builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.2D, AttributeModifier.Operation.ADDITION));
            return builder.build();
        }
        return super.getAttributeModifiers(slot, stack);
    }

    public static boolean isHammerMeleeMode(ItemStack stack) {
        return stack.getItem() instanceof AnvilOfJusticeItem item
                && item.getEffectiveTier() == AnvilTier.HAMMER
                && stack.hasTag()
                && stack.getTag().getBoolean("MeleeMode");
    }

    public static boolean isGersonStandWeapon(ItemStack stack) {
        if (!(stack.getItem() instanceof AnvilOfJusticeItem item)) return false;
        AnvilTier eff = item.getEffectiveTier();
        return eff == AnvilTier.REQUIEM || eff == AnvilTier.UNDYING || eff == AnvilTier.HAMMER || eff == AnvilTier.TRUE;
    }

    public static boolean isSpearWeapon(ItemStack stack) {
        return stack.getItem() instanceof SpearOfJusticeItem
                || (stack.getItem() instanceof AnvilOfJusticeItem item && item.getEffectiveTier() == AnvilTier.SPEAR);
    }

    public static boolean isDualStandActive(LivingEntity entity) {
        if (entity == null) return false;
        ItemStack main = entity.getMainHandItem();
        ItemStack off = entity.getOffhandItem();
        return (isGersonStandWeapon(main) && isSpearWeapon(off))
                || (isSpearWeapon(main) && isGersonStandWeapon(off));
    }

    public static float getDualStandStatMultiplier(LivingEntity entity) {
        return isDualStandActive(entity) ? (float) AnvilConfig.DUAL_STAND_MULTIPLIER.get().value : 1.0F;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return isTrial();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int max = Math.max(1, AnvilConfig.DEBUG_TRIAL_USES.get());
        int used = stack.getOrCreateTag().getInt("TrialUses");
        int remaining = Math.max(0, max - used);
        return Math.round(13.0F * remaining / (float) max);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        int max = Math.max(1, AnvilConfig.DEBUG_TRIAL_USES.get());
        int used = stack.getOrCreateTag().getInt("TrialUses");
        float f = Math.max(0.0F, (float) (max - used) / (float) max);
        return Mth.hsvToRgb(f / 3.0F, 1.0F, 1.0F);
    }

    public boolean consumeTrialCharge(ItemStack stack, Player player) {
        if (!isTrial() || player.getAbilities().instabuild) return true;

        int max = Math.max(1, AnvilConfig.DEBUG_TRIAL_USES.get());
        CompoundTag tag = stack.getOrCreateTag();
        int used = tag.getInt("TrialUses") + 1;
        tag.putInt("TrialUses", used);

        if (used >= max) {
            AnvilTier brokenTier = this.tier;
            stack.shrink(1);
            player.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
            player.sendSystemMessage(Component.translatable("message.anvilofjustice.trial_unlocked_recipe").withStyle(ChatFormatting.LIGHT_PURPLE));

            if (player instanceof ServerPlayer serverPlayer) {
                boolean isTrueTrial = (brokenTier == AnvilTier.TRIAL_TRUE);
                ResourceLocation recipeId = isTrueTrial
                        ? SecretRecipeHider.TRUE_ANVIL_RECIPE
                        : SecretRecipeHider.SPEAR_RECIPE;

                CompoundTag persistentData = serverPlayer.getPersistentData();
                CompoundTag persisted = persistentData.contains(Player.PERSISTED_NBT_TAG, 10)
                        ? persistentData.getCompound(Player.PERSISTED_NBT_TAG)
                        : new CompoundTag();
                persisted.putBoolean(isTrueTrial ? "unlocked_recipe_true" : "unlocked_recipe_spear", true);
                persistentData.put(Player.PERSISTED_NBT_TAG, persisted);

                serverPlayer.server.getRecipeManager().byKey(recipeId).ifPresent(recipe -> {
                    serverPlayer.awardRecipes(java.util.List.of(recipe));
                });

                String advName = isTrueTrial ? "knowledge_true" : "knowledge_spear";
                var adv = serverPlayer.server.getAdvancements().getAdvancement(new ResourceLocation(AnvilOfJusticeMod.MODID, advName));
                if (adv != null) {
                    var progress = serverPlayer.getAdvancements().getOrStartProgress(adv);
                    for (String criterion : progress.getRemainingCriteria()) {
                        serverPlayer.getAdvancements().award(adv, criterion);
                    }
                }
            }
            return false;
        }
        return true;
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
        AnvilTier eff = getEffectiveTier();
        if (eff == AnvilTier.TRUE) {
            tooltip.add(Component.translatable("tooltip.anvilofjustice.true_anvil")
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
        } else if (eff == AnvilTier.UNDYING) {
            tooltip.add(Component.translatable("tooltip.anvilofjustice.undying_anvil")
                    .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
        } else if (eff == AnvilTier.SPEAR) {
            tooltip.add(Component.translatable("tooltip.anvilofjustice.spear_of_justice")
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
        } else if (eff == AnvilTier.HAMMER) {
            tooltip.add(Component.translatable("tooltip.anvilofjustice.hammer_of_justice")
                    .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC));
            boolean melee = isHammerMeleeMode(stack);
            tooltip.add(Component.translatable(melee
                            ? "tooltip.anvilofjustice.hammer_mode_melee"
                            : "tooltip.anvilofjustice.hammer_mode_ranged")
                    .withStyle(melee ? ChatFormatting.GOLD : ChatFormatting.AQUA));
        } else if (eff == AnvilTier.REQUIEM) {
            tooltip.add(Component.literal("\"I'm ancient!\"")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
        } else {
            tooltip.add(Component.literal("\"I'm old!\"")
                    .withStyle(ChatFormatting.GREEN, ChatFormatting.ITALIC));
        }

        if (isTrial()) {
            int max = Math.max(1, AnvilConfig.DEBUG_TRIAL_USES.get());
            int used = stack.getOrCreateTag().getInt("TrialUses");
            int left = Math.max(0, max - used);
            tooltip.add(Component.translatable("tooltip.anvilofjustice.trial_weapon", left, max)
                    .withStyle(ChatFormatting.RED));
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

    private static void spawnProjectile(Level level, Player player, Vec3 pos, Vec3 velocity, AnvilTier behaviorTier, float damageMult) {
        if (behaviorTier == AnvilTier.SPEAR) {
            JusticeSpearEntity spear = new JusticeSpearEntity(level, player, pos);
            spear.setDamageMultiplier(damageMult);
            spear.launch(velocity);
            level.addFreshEntity(spear);
        } else {
            JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, pos.x, pos.y, pos.z, player, behaviorTier);
            anvil.setDamageMultiplier(damageMult);
            anvil.launchStraight(velocity);
            level.addFreshEntity(anvil);
        }
    }

    public void performAttack(Level level, Player player, boolean isSecondary, boolean autoTarget, boolean isShiftDown) {
        if (level.isClientSide || player.getCooldowns().isOnCooldown(this)) return;

        AnvilTier eff = getEffectiveTier();
        boolean shiftActive = isShiftDown || player.isShiftKeyDown();

        ItemStack heldStack = (player.getMainHandItem().getItem() == this) ? player.getMainHandItem() : player.getOffhandItem();
        if (eff == AnvilTier.HAMMER && isHammerMeleeMode(heldStack)) {
            return;
        }
        if (isTrial() && !heldStack.isEmpty()) {
            consumeTrialCharge(heldStack, player);
        }

        float dualMult = getDualStandStatMultiplier(player);
        LivingEntity lockedTarget = autoTarget ? findNearestVisibleTarget(level, player, 40.0D) : null;

        if (player instanceof ServerPlayer serverPlayer && shiftActive) {
            if (eff == AnvilTier.NORMAL || eff == AnvilTier.HAMMER) {
                if (isSecondary) {
                    JusticeAbilitiesHandler.activateHeavyShot(serverPlayer, lockedTarget);
                } else {
                    Vec3 fallbackPos = (lockedTarget != null) ? lockedTarget.position() : player.pick(35.0D, 0.0F, false).getLocation();
                    JusticeAbilitiesHandler.activateOldWarriorShockwave(serverPlayer, fallbackPos);
                }
                player.getCooldowns().addCooldown(this, AnvilConfig.COOLDOWN_TICKS.get() * 2);
                return;
            } else if (eff == AnvilTier.REQUIEM || eff == AnvilTier.SPEAR) {
                boolean useSpears = (eff == AnvilTier.SPEAR);
                if (isSecondary) {
                    boolean forceTimeStopTarget = autoTarget || AnvilConfig.FORCE_TIMESTOP_AUTOTARGET.get();
                    JusticeAbilitiesHandler.activateRequiemTimeStop(serverPlayer, serverPlayer.position(), forceTimeStopTarget, useSpears);
                } else {
                    JusticeAbilitiesHandler.activateStandBarrage(serverPlayer, autoTarget, useSpears);
                }
                player.getCooldowns().addCooldown(this, AnvilConfig.COOLDOWN_TICKS.get() * 2);
                return;
            } else if (eff == AnvilTier.UNDYING && !isSecondary) {
                JusticeAbilitiesHandler.activateParry(serverPlayer);
                player.getCooldowns().addCooldown(this, AnvilConfig.COOLDOWN_TICKS.get() * 2);
                return;
            } else if (eff == AnvilTier.TRUE) {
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

            if (eff == AnvilTier.NORMAL || eff == AnvilTier.HAMMER) {
                spawnProjectile(level, player, new Vec3(eyePos.x + look.x, eyePos.y - 0.3, eyePos.z + look.z), look.scale(speed), AnvilTier.NORMAL, dualMult);
            } else if (eff == AnvilTier.REQUIEM || eff == AnvilTier.SPEAR) {
                Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize().scale(0.5);
                Vec3 up = right.cross(look).normalize().scale(0.5);
                Vec3[] offsets = new Vec3[]{right.add(up), right.subtract(up), right.scale(-1).add(up), right.scale(-1).subtract(up)};
                for (Vec3 off : offsets) {
                    spawnProjectile(level, player, eyePos.add(look.scale(1.5)).add(off), look.scale(speed), eff, dualMult);
                }
            } else if (eff == AnvilTier.UNDYING) {
                Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize().scale(0.9);
                Vec3 up = right.cross(look).normalize().scale(0.9);
                Vec3[] offsets = new Vec3[]{Vec3.ZERO, right, right.scale(-1), up, up.scale(-1)};
                for (Vec3 off : offsets) {
                    spawnProjectile(level, player, eyePos.add(look.scale(1.6)).add(off), look.scale(speed * 1.1), eff, dualMult);
                }
            } else {
                Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize().scale(1.0);
                Vec3 up = right.cross(look).normalize().scale(1.0);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        spawnProjectile(level, player, eyePos.add(look.scale(1.8)).add(right.scale(dx)).add(up.scale(dy)), look.scale(speed), eff, dualMult);
                    }
                }
            }
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, eff == AnvilTier.TRUE ? 0.4F : 0.7F);
        } else {
            Vec3 lookPoint = (lockedTarget != null) ? lockedTarget.position() : player.pick(35.0D, 0.0F, false).getLocation();
            double height = AnvilConfig.SPAWN_HEIGHT.get();
            if (eff == AnvilTier.NORMAL || eff == AnvilTier.HAMMER) {
                Vec3 targetPos = (lockedTarget != null) ? lockedTarget.position() : findSingleTarget(level, player, lookPoint);
                JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, targetPos.x, targetPos.y + height, targetPos.z, player, AnvilTier.NORMAL);
                anvil.setDamageMultiplier(dualMult);
                level.addFreshEntity(anvil);
            } else {
                List<Vec3> targets = findGridTargets(level, player, lookPoint, eff, autoTarget);
                for (Vec3 pos : targets) {
                    if (eff == AnvilTier.SPEAR) {
                        spawnProjectile(level, player, new Vec3(pos.x, pos.y + height, pos.z), new Vec3(0, -1.8, 0), eff, dualMult);
                    } else {
                        JusticeAnvilEntity anvil = new JusticeAnvilEntity(level, pos.x, pos.y + height, pos.z, player, eff);
                        anvil.setDamageMultiplier(dualMult);
                        level.addFreshEntity(anvil);
                    }
                }
            }
            level.playSound(null, player.blockPosition(),
                    eff == AnvilTier.SPEAR ? SoundEvents.TRIDENT_THROW : SoundEvents.ANVIL_PLACE,
                    SoundSource.PLAYERS, 0.6F, eff == AnvilTier.TRUE ? 2.0F : 1.4F);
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

    protected List<Vec3> findGridTargets(Level level, Player player, Vec3 center, AnvilTier currentTier, boolean autoTarget) {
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


package com.gerson.anvilofjustice;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class JusticeAnvilEntity extends FallingBlockEntity {
    private boolean killedTarget = false;
    private boolean landed = false;
    private boolean flyingStraight = false;
    private Vec3 straightVelocity = Vec3.ZERO;
    private int flightTicks = 0;
    private int totalTicks = 0;
    private float damageMultiplier = 1.0F;
    private final Player owner;
    private final AnvilOfJusticeItem.AnvilTier tier;

    public JusticeAnvilEntity(Level level, double x, double y, double z, Player owner, AnvilOfJusticeItem.AnvilTier tier) {
        super(EntityType.FALLING_BLOCK, level);
        this.blocksBuilding = false;
        this.setPos(x, y, z);
        this.setDeltaMovement(Vec3.ZERO);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.setStartPos(this.blockPosition());
        this.dropItem = false;
        this.owner = owner;
        this.tier = tier;
    }

    public void setDamageMultiplier(float multiplier) {
        this.damageMultiplier = multiplier;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        if (entity instanceof JusticeAnvilEntity || entity == this.owner) {
            return false;
        }
        return super.canCollideWith(entity);
    }

    @Override
    public BlockState getBlockState() {
        return Blocks.ANVIL.defaultBlockState();
    }

    public void launchStraight(Vec3 velocity) {
        this.flyingStraight = true;
        this.straightVelocity = velocity;
        this.setNoGravity(true);
        this.setDeltaMovement(velocity);
    }

    private boolean matchesBlockList(BlockState state, List<? extends String> entries) {
        ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        for (String entry : entries) {
            if (entry == null || entry.isBlank()) continue;
            String clean = entry.trim();
            if (clean.startsWith("#")) {
                ResourceLocation tagId = ResourceLocation.tryParse(clean.substring(1));
                if (tagId != null && state.is(TagKey.create(Registries.BLOCK, tagId))) {
                    return true;
                }
            } else if (blockId != null && blockId.toString().equals(clean)) {
                return true;
            }
        }
        return false;
    }

    private boolean isSoftOrLeafBlock(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty()) return false;
        if (state.is(Blocks.ANVIL) || state.is(Blocks.CHIPPED_ANVIL) || state.is(Blocks.DAMAGED_ANVIL)
                || state.getDestroySpeed(this.level(), BlockPos.ZERO) < 0) {
            return false;
        }
        if (matchesBlockList(state, AnvilConfig.FLIGHT_BREAK_BLACKLIST.get())) {
            return false;
        }
        return matchesBlockList(state, AnvilConfig.BREAKABLE_BLOCKS_IN_FLIGHT.get());
    }

    private void breakSoftBlocksInPath(ServerLevel serverLevel, Vec3 velocity) {
        AABB expanded = this.getBoundingBox().expandTowards(velocity).inflate(0.15D);
        BlockPos min = BlockPos.containing(expanded.minX, expanded.minY, expanded.minZ);
        BlockPos max = BlockPos.containing(expanded.maxX, expanded.maxY, expanded.maxZ);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = serverLevel.getBlockState(pos);
            if (isSoftOrLeafBlock(state)) {
                serverLevel.destroyBlock(pos, false);
            }
        }
    }

    @Override
    public void tick() {
        if (landed) {
            this.discard();
            return;
        }

        totalTicks++;
        if (!this.level().isClientSide && totalTicks > 300) {
            this.discard();
            return;
        }

        if (flyingStraight) {
            flightTicks++;

            if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
                breakSoftBlocksInPath(serverLevel, straightVelocity);
            }

            this.setDeltaMovement(straightVelocity);
            this.move(MoverType.SELF, this.getDeltaMovement());

            if (!this.level().isClientSide) {
                AABB hitBox = this.getBoundingBox().inflate(0.35);
                List<LivingEntity> hitEntities = this.level().getEntitiesOfClass(LivingEntity.class, hitBox,
                        e -> AnvilOfJusticeItem.isValidTarget(e, owner));

                if (!hitEntities.isEmpty()) {
                    dealJusticeDamage(hitEntities);
                }

                if (!hitEntities.isEmpty() || this.horizontalCollision || this.verticalCollision || flightTicks > 60) {
                    if (this.horizontalCollision) {
                        Vec3 backDir = straightVelocity.normalize().scale(-0.35D);
                        this.setPos(this.getX() + backDir.x, this.getY(), this.getZ() + backDir.z);
                    }
                    this.flyingStraight = false;
                    this.setNoGravity(false);
                    this.setDeltaMovement(0.0D, -0.35D, 0.0D);
                }
            }
            return;
        }

        Vec3 fallVel = this.getDeltaMovement().add(0.0D, -0.06D, 0.0D);
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            breakSoftBlocksInPath(serverLevel, fallVel);
        }

        this.setDeltaMovement(fallVel);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));

        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            AABB area = this.getBoundingBox().inflate(0.35);
            List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, area,
                    e -> AnvilOfJusticeItem.isValidTarget(e, owner));
            if (!targets.isEmpty()) {
                dealJusticeDamage(targets);
            }

            if (this.onGround() || this.verticalCollision) {
                this.landed = true;
                BlockPos pos = this.blockPosition();
                GameRules rules = serverLevel.getGameRules();
                boolean playLand = AnvilConfig.PLAY_ANVIL_LAND_SOUND.get();
                boolean playBreak = AnvilConfig.PLAY_ANVIL_BREAK_SOUND.get();

                if (killedTarget) {
                    int stayTicks = rules.getInt(ModGameRules.KILL_STAY_TICKS);
                    if (stayTicks > 0) {
                        BlockPos placed = placeAnvilBlock(serverLevel, pos);
                        AnvilCleanupManager.schedule(serverLevel, placed != null ? placed : pos, stayTicks);
                    }
                    if (playLand) {
                        serverLevel.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.0F, tier == AnvilOfJusticeItem.AnvilTier.TRUE ? 1.6F : 1.0F);
                    }

                    double px = pos.getX() + 0.5;
                    double py = pos.getY() + 1.2;
                    double pz = pos.getZ() + 0.5;

                    if (tier == AnvilOfJusticeItem.AnvilTier.TRUE) {
                        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, px, py, pz, 30, 0.45, 0.45, 0.45, 0.08);
                        serverLevel.sendParticles(ParticleTypes.SOUL, px, py, pz, 18, 0.4, 0.4, 0.4, 0.05);
                        serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, px, py, pz, 25, 0.45, 0.45, 0.45, 0.15);
                    } else if (tier == AnvilOfJusticeItem.AnvilTier.REQUIEM || tier == AnvilOfJusticeItem.AnvilTier.UNDYING) {
                        serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH, px, py, pz, 35, 0.45, 0.45, 0.45, 0.08);
                        serverLevel.sendParticles(ParticleTypes.PORTAL, px, py, pz, 30, 0.5, 0.5, 0.5, 0.3);
                        serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, px, py, pz, 25, 0.4, 0.4, 0.4, 0.15);
                    } else {
                        serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, px, py, pz, 40, 0.45, 0.45, 0.45, 0.15);
                    }
                } else {
                    int missTicks = rules.getInt(ModGameRules.MISS_STAY_TICKS);
                    if (rules.getBoolean(ModGameRules.PLACE_ON_MISS) && missTicks > 0) {
                        BlockPos placed = placeAnvilBlock(serverLevel, pos);
                        AnvilCleanupManager.schedule(serverLevel, placed != null ? placed : pos, missTicks);
                        if (playLand) {
                            serverLevel.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.8F, 1.0F);
                        }
                    } else if (playBreak) {
                        serverLevel.playSound(null, pos, SoundEvents.ANVIL_DESTROY, SoundSource.BLOCKS, 0.8F, 1.1F);
                    }
                }

                this.discard();
            }
        }
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    private void dealJusticeDamage(List<LivingEntity> targets) {
        float damage = this.level().getGameRules().getInt(ModGameRules.ANVIL_DAMAGE) * this.damageMultiplier;
        for (LivingEntity target : targets) {
            target.hurt(this.damageSources().anvil(this), damage);
            if (target.isDeadOrDying()) {
                this.killedTarget = true;
            }
        }
    }

    private BlockPos placeAnvilBlock(ServerLevel level, BlockPos pos) {
        if (level.getBlockState(pos).canBeReplaced()) {
            level.setBlock(pos, Blocks.ANVIL.defaultBlockState(), 3);
            return pos;
        }
        BlockPos above = pos.above();
        if (level.getBlockState(above).canBeReplaced()) {
            level.setBlock(above, Blocks.ANVIL.defaultBlockState(), 3);
            return above;
        }
        return null;
    }
}
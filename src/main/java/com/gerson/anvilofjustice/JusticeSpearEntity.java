package com.gerson.anvilofjustice;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class JusticeSpearEntity extends ThrownTrident {

    private float damageMultiplier = 1.0F;
    private int groundTicks = 0;
    private static ItemStack enchantedTridentStack = null;

    private static ItemStack getVisualTrident() {
        if (enchantedTridentStack == null) {
            enchantedTridentStack = new ItemStack(Items.TRIDENT);
            enchantedTridentStack.enchant(Enchantments.UNBREAKING, 1);
        }
        return enchantedTridentStack.copy();
    }

    public JusticeSpearEntity(Level level, LivingEntity shooter, Vec3 startPos) {
        super(level, shooter, getVisualTrident());
        this.setPos(startPos.x, startPos.y, startPos.z);
        this.pickup = Pickup.DISALLOWED;
    }

    public void setDamageMultiplier(float multiplier) {
        this.damageMultiplier = multiplier;
    }

    public void launch(Vec3 velocity) {
        this.shoot(velocity.x, velocity.y, velocity.z, (float) velocity.length(), 0.5F);
    }

    @Override
    public void playerTouch(Player player) {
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

    private void breakSoftBlocksInPath(ServerLevel serverLevel) {
        AABB expanded = this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(0.25D);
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
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel && !this.inGround) {
            breakSoftBlocksInPath(serverLevel);
        }

        super.tick();

        if (!this.level().isClientSide) {
            int maxGroundTicks = AnvilConfig.SPEAR_DESPAWN_TICKS.get();
            if (this.inGround) {
                groundTicks++;
                if (groundTicks >= maxGroundTicks) {
                    this.discard();
                }
            } else if (this.tickCount > 240) {
                this.discard();
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (result.getEntity() instanceof LivingEntity target && this.getOwner() instanceof LivingEntity owner) {
            if (owner instanceof Player p && !AnvilOfJusticeItem.isValidTarget(target, p)) {
                return;
            }
            float baseDamage = this.level().getGameRules().getInt(ModGameRules.SPEAR_DAMAGE) * this.damageMultiplier;
            target.hurt(this.damageSources().trident(this, owner), baseDamage);
            this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.1F);
            if (!this.level().isClientSide) {
                this.discard();
            }
            return;
        }
        super.onHitEntity(result);
    }
}

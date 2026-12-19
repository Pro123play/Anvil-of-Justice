package com.gerson.anvilofjustice;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID)
public class AnvilCleanupManager {

    private static final String MOD_ANVIL_TAG = "AnvilOfJusticeTracked";

    private static class CleanupTask {
        final ResourceKey<Level> dim;
        BlockPos pos;
        int ticksLeft;

        CleanupTask(ResourceKey<Level> dim, BlockPos pos, int ticks) {
            this.dim = dim;
            this.pos = pos.immutable();
            this.ticksLeft = ticks;
        }
    }

    private static final List<CleanupTask> TASKS = new ArrayList<>();
    private static final Set<BlockPos> EXPECTED_FALL_ORIGINS = new HashSet<>();

    public static void schedule(ServerLevel level, BlockPos pos, int ticks) {
        if (pos == null) return;
        BlockPos immutablePos = pos.immutable();
        EXPECTED_FALL_ORIGINS.add(immutablePos);
        TASKS.add(new CleanupTask(level.dimension(), immutablePos, Math.max(1, ticks)));
    }

    private static boolean isAnvilBlock(BlockState state) {
        return state.is(Blocks.ANVIL) || state.is(Blocks.CHIPPED_ANVIL) || state.is(Blocks.DAMAGED_ANVIL);
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (event.getEntity() instanceof FallingBlockEntity falling && !(falling instanceof JusticeAnvilEntity)) {
            BlockPos origin = falling.blockPosition();
            if (EXPECTED_FALL_ORIGINS.remove(origin) || EXPECTED_FALL_ORIGINS.remove(origin.above())) {
                falling.addTag(MOD_ANVIL_TAG);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getLevel() instanceof ServerLevel serverLevel)) return;
        if (event.getEntity() instanceof FallingBlockEntity falling && falling.getTags().contains(MOD_ANVIL_TAG)) {
            BlockPos landedPos = falling.blockPosition();
            TASKS.add(new CleanupTask(serverLevel.dimension(), landedPos, 5));
        }
    }
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (TASKS.isEmpty() && EXPECTED_FALL_ORIGINS.isEmpty()) return;

        if (event.getServer().getTickCount() % 100 == 0) {
            EXPECTED_FALL_ORIGINS.clear();
        }

        MinecraftServer server = event.getServer();
        Iterator<CleanupTask> it = TASKS.iterator();
        boolean removeAllMode = AnvilConfig.ANVIL_CLEANUP_MODE.get() == AnvilConfig.AnvilCleanupMode.ALL_ANVILS;

        while (it.hasNext()) {
            CleanupTask task = it.next();
            task.ticksLeft--;
            if (task.ticksLeft <= 0) {
                ServerLevel level = server.getLevel(task.dim);
                if (level != null) {
                    boolean removed = false;
                    if (removeAllMode) {
                        for (BlockPos checkPos : BlockPos.betweenClosed(task.pos.offset(-1, -4, -1), task.pos.offset(1, 1, 1))) {
                            if (isAnvilBlock(level.getBlockState(checkPos))) {
                                level.setBlock(checkPos, Blocks.AIR.defaultBlockState(), 3);
                                removed = true;
                            }
                        }
                    } else {
                        for (int dy = 1; dy >= -4; dy--) {
                            BlockPos checkPos = task.pos.offset(0, dy, 0);
                            if (isAnvilBlock(level.getBlockState(checkPos))) {
                                level.setBlock(checkPos, Blocks.AIR.defaultBlockState(), 3);
                                removed = true;
                                break;
                            }
                        }
                        // Если наковальня всё ещё падает как сущность — продлеваем таймер
                        AABB box = new AABB(task.pos).inflate(1.5D, 4.0D, 1.5D);
                        if (!level.getEntitiesOfClass(FallingBlockEntity.class, box, e -> e.getTags().contains(MOD_ANVIL_TAG)).isEmpty()) {
                            task.ticksLeft = 5;
                            continue;
                        }
                    }
                    if (removed && AnvilConfig.PLAY_ANVIL_BREAK_SOUND.get()) {
                        level.playSound(null, task.pos, SoundEvents.ANVIL_DESTROY, SoundSource.BLOCKS, 0.7F, 1.2F);
                    }
                }
                it.remove();
            }
        }
    }
}

package com.gerson.anvilofjustice;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID)
public class AnvilCleanupManager {

    private static class CleanupTask {
        final ResourceKey<Level> dim;
        final BlockPos pos;
        int ticksLeft;

        CleanupTask(ResourceKey<Level> dim, BlockPos pos, int ticks) {
            this.dim = dim;
            this.pos = pos.immutable();
            this.ticksLeft = ticks;
        }
    }

    private static final List<CleanupTask> TASKS = new ArrayList<>();

    public static void schedule(ServerLevel level, BlockPos pos, int ticks) {
        if (pos == null) return;
        TASKS.add(new CleanupTask(level.dimension(), pos, Math.max(1, ticks)));
    }

    private static boolean isAnvilBlock(BlockState state) {
        return state.is(Blocks.ANVIL) || state.is(Blocks.CHIPPED_ANVIL) || state.is(Blocks.DAMAGED_ANVIL);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || TASKS.isEmpty()) return;

        MinecraftServer server = event.getServer();
        Iterator<CleanupTask> it = TASKS.iterator();

        while (it.hasNext()) {
            CleanupTask task = it.next();
            task.ticksLeft--;
            if (task.ticksLeft <= 0) {
                ServerLevel level = server.getLevel(task.dim);
                if (level != null) {
                    boolean removed = false;
                    // Проверяем исходную точку и до 3 блоков вниз (на случай гравитации при спаме)
                    for (int dy = 0; dy >= -3; dy--) {
                        BlockPos checkPos = task.pos.offset(0, dy, 0);
                        if (isAnvilBlock(level.getBlockState(checkPos))) {
                            level.setBlock(checkPos, Blocks.AIR.defaultBlockState(), 3);
                            removed = true;
                            break;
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

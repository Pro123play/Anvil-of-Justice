package com.gerson.anvilofjustice;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID)
public class AnvilCleanupManager {

    private static class ScheduledRemoval {
        final ResourceKey<Level> dimension;
        final BlockPos pos;
        int ticksLeft;
        boolean secondPassDone;

        ScheduledRemoval(ResourceKey<Level> dimension, BlockPos pos, int ticksLeft) {
            this.dimension = dimension;
            this.pos = pos.immutable();
            this.ticksLeft = ticksLeft;
            this.secondPassDone = false;
        }
    }

    private static final List<ScheduledRemoval> SCHEDULED = new ArrayList<>();

    public static void schedule(ServerLevel level, BlockPos pos, int ticks) {
        BlockPos immutablePos = pos.immutable();
        for (ScheduledRemoval item : SCHEDULED) {
            if (item.dimension.equals(level.dimension()) && item.pos.equals(immutablePos)) {
                item.ticksLeft = Math.max(item.ticksLeft, ticks);
                item.secondPassDone = false;
                return;
            }
        }
        SCHEDULED.add(new ScheduledRemoval(level.dimension(), immutablePos, Math.max(1, ticks)));
    }

    private static boolean isAnyAnvil(BlockState state) {
        return state.is(BlockTags.ANVIL)
                || state.is(Blocks.ANVIL)
                || state.is(Blocks.CHIPPED_ANVIL)
                || state.is(Blocks.DAMAGED_ANVIL);
    }

    private static boolean clearArea(ServerLevel level, BlockPos center) {
        boolean removedAny = false;
        for (int dy = 6; dy >= -2; dy--) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos checkPos = center.offset(dx, dy, dz);
                    if (isAnyAnvil(level.getBlockState(checkPos))) {
                        level.removeBlock(checkPos, false);
                        removedAny = true;
                    }
                }
            }
        }
        return removedAny;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SCHEDULED.isEmpty()) return;

        MinecraftServer server = event.getServer();
        Iterator<ScheduledRemoval> iterator = SCHEDULED.iterator();

        while (iterator.hasNext()) {
            ScheduledRemoval entry = iterator.next();
            entry.ticksLeft--;

            if (entry.ticksLeft <= 0) {
                ServerLevel level = server.getLevel(entry.dimension);
                if (level != null && level.isLoaded(entry.pos)) {
                    if (clearArea(level, entry.pos) && !entry.secondPassDone && AnvilConfig.PLAY_ANVIL_BREAK_SOUND.get()) {
                        level.playSound(null, entry.pos, SoundEvents.ANVIL_DESTROY, SoundSource.BLOCKS, 0.7F, 1.3F);
                    }
                }

                if (!entry.secondPassDone) {
                    entry.secondPassDone = true;
                    entry.ticksLeft = 6;
                } else {
                    iterator.remove();
                }
            }
        }
    }

    @Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID, value = Dist.CLIENT)
    public static class ClientSoundFilter {
        @SubscribeEvent
        public static void onPlaySound(PlaySoundEvent event) {
            if (event.getSound() == null) return;
            String soundName = event.getSound().getLocation().getPath();

            if (!AnvilConfig.PLAY_ANVIL_BREAK_SOUND.get() && soundName.equals("block.anvil.destroy")) {
                event.setSound(null);
            } else if (!AnvilConfig.PLAY_ANVIL_LAND_SOUND.get()
                    && soundName.equals("block.anvil.land")
                    && event.getSound().getSource() == SoundSource.BLOCKS) {
                event.setSound(null);
            }
        }
    }
}
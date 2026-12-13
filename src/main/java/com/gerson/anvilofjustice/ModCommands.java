package com.gerson.anvilofjustice;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collection;
import java.util.List;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID)
public class ModCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("anvilofjustice")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("debug")
                        .then(Commands.literal("reset")
                                .executes(ctx -> resetProgress(ctx.getSource(), List.of(ctx.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> resetProgress(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets")))
                                )
                        )
                        .then(Commands.literal("regen-config")
                                .executes(ctx -> regenConfig(ctx.getSource()))
                        )
                )
        );
    }

    private static int regenConfig(CommandSourceStack source) {
        try {
            AnvilConfig.forceRegenerateConfig();
            source.sendSuccess(() -> Component.literal("Конфиг Anvil of Justice принудительно перезаписан по умолчанию!")
                    .withStyle(ChatFormatting.GREEN), true);
            return 1;
        } catch (Exception e) {
            source.sendFailure(Component.literal("Ошибка при перезаписи конфига: " + e.getMessage()));
            return 0;
        }
    }

    private static int resetProgress(CommandSourceStack source, Collection<ServerPlayer> targets) {
        String[] advNames = {"obtain_normal", "obtain_requiem", "obtain_undying", "obtain_true"};
        String[] flagKeys = {"anvilofjustice_obtained_normal", "anvilofjustice_obtained_requiem", "anvilofjustice_obtained_undying", "anvilofjustice_obtained_true"};

        for (ServerPlayer player : targets) {
            CompoundTag persistentData = player.getPersistentData();
            if (persistentData.contains(Player.PERSISTED_NBT_TAG, 10)) {
                CompoundTag persisted = persistentData.getCompound(Player.PERSISTED_NBT_TAG);
                for (String key : flagKeys) {
                    persisted.remove(key);
                }
                persistentData.put(Player.PERSISTED_NBT_TAG, persisted);
            }

            for (String advName : advNames) {
                Advancement adv = player.server.getAdvancements().getAdvancement(new ResourceLocation(AnvilOfJusticeMod.MODID, advName));
                if (adv != null) {
                    var progress = player.getAdvancements().getOrStartProgress(adv);
                    for (String criterion : progress.getCompletedCriteria()) {
                        player.getAdvancements().revoke(adv, criterion);
                    }
                }
            }
        }

        if (targets.size() == 1) {
            ServerPlayer single = targets.iterator().next();
            source.sendSuccess(() -> Component.literal("Прогресс Anvil of Justice сброшен для " + single.getName().getString() + "!")
                    .withStyle(ChatFormatting.GREEN), true);
        } else {
            source.sendSuccess(() -> Component.literal("Прогресс Anvil of Justice сброшен для " + targets.size() + " игроков!")
                    .withStyle(ChatFormatting.GREEN), true);
        }

        return targets.size();
    }
}

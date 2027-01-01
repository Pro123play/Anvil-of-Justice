package com.gerson.anvilofjustice;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID)
public class ModCommands {

    private static final int MAX_PASSWORD_USES = 3;

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("anvilofjustice")
                .then(Commands.literal("password")
                        .then(Commands.argument("value", StringArgumentType.word())
                                .executes(ctx -> checkPassword(ctx.getSource(), StringArgumentType.getString(ctx, "value")))
                        )
                )
                .then(Commands.literal("debug")
                        .requires(source -> source.hasPermission(2))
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

    private static int checkPassword(CommandSourceStack source, String input) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception e) {
            return 0;
        }

        if ("Gerson_Boom".equals(input)) {
            return handlePasswordReward(player, "pwd_uses_gerson",
                    new ItemStack(ModItems.TRIAL_TRUE_ANVIL.get()),
                    "da_trial_true",
                    "message.anvilofjustice.password_gerson");
        } else if ("Undine".equals(input)) {
            return handlePasswordReward(player, "pwd_uses_undine",
                    new ItemStack(ModItems.TRIAL_SPEAR_OF_JUSTICE.get()),
                    "da_trial_spear",
                    "message.anvilofjustice.password_undine");
        } else {
            player.sendSystemMessage(Component.translatable("message.anvilofjustice.password_invalid")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
    }
    private static int handlePasswordReward(ServerPlayer player, String nbtCounterKey, ItemStack reward, String advName, String successLangKey) {
        CompoundTag persistentData = player.getPersistentData();
        CompoundTag persisted = persistentData.contains(Player.PERSISTED_NBT_TAG, 10)
                ? persistentData.getCompound(Player.PERSISTED_NBT_TAG)
                : new CompoundTag();

        int used = persisted.getInt(nbtCounterKey);
        if (used >= MAX_PASSWORD_USES) {
            player.sendSystemMessage(Component.translatable("message.anvilofjustice.password_limit")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }

        persisted.putInt(nbtCounterKey, used + 1);
        persistentData.put(Player.PERSISTED_NBT_TAG, persisted);

        if (!player.getInventory().add(reward)) {
            player.drop(reward, false);
        }

        Advancement adv = player.server.getAdvancements().getAdvancement(new ResourceLocation(AnvilOfJusticeMod.MODID, advName));
        if (adv != null) {
            var progress = player.getAdvancements().getOrStartProgress(adv);
            for (String criterion : progress.getRemainingCriteria()) {
                player.getAdvancements().award(adv, criterion);
            }
        }

        int left = MAX_PASSWORD_USES - (used + 1);
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8F, 1.2F);
        player.sendSystemMessage(Component.translatable(successLangKey, left).withStyle(ChatFormatting.GOLD));
        return 1;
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
        String[] advNames = {
                "obtain_normal", "obtain_requiem", "obtain_undying", "obtain_true", "obtain_hammer",
                "obtain_spear", "da_trial_true", "da_trial_spear", "knowledge_true", "knowledge_spear",
                "recipes/misc/true_anvil_of_justice", "recipes/misc/spear_of_justice"
        };
        String[] flagKeys = {
                "anvilofjustice_obtained_normal", "anvilofjustice_obtained_requiem", "anvilofjustice_obtained_undying",
                "anvilofjustice_obtained_true", "anvilofjustice_obtained_hammer", "anvilofjustice_obtained_spear",
                "pwd_uses_gerson", "pwd_uses_undine", "unlocked_recipe_true", "unlocked_recipe_spear",
                "creative_spoilers_unlocked"
        };

        for (ServerPlayer player : targets) {
            CompoundTag persistentData = player.getPersistentData();
            if (persistentData.contains(Player.PERSISTED_NBT_TAG, 10)) {
                CompoundTag persisted = persistentData.getCompound(Player.PERSISTED_NBT_TAG);
                for (String key : flagKeys) {
                    persisted.remove(key);
                }
                persistentData.put(Player.PERSISTED_NBT_TAG, persisted);
            }

            List<Recipe<?>> toReset = new ArrayList<>();
            player.server.getRecipeManager().byKey(SecretRecipeHider.TRUE_ANVIL_RECIPE).ifPresent(toReset::add);
            player.server.getRecipeManager().byKey(SecretRecipeHider.SPEAR_RECIPE).ifPresent(toReset::add);
            if (!toReset.isEmpty()) {
                player.resetRecipes(toReset);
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

            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                    new ToggleCreativeSpoilersPacket(false));
        }

        if (targets.size() == 1) {
            ServerPlayer single = targets.iterator().next();
            source.sendSuccess(() -> Component.literal("Прогресс и лимиты паролей сброшены для " + single.getName().getString() + "!")
                    .withStyle(ChatFormatting.GREEN), true);
        } else {
            source.sendSuccess(() -> Component.literal("Прогресс и лимиты паролей сброшены для " + targets.size() + " игроков!")
                    .withStyle(ChatFormatting.GREEN), true);
        }

        return targets.size();
    }
}

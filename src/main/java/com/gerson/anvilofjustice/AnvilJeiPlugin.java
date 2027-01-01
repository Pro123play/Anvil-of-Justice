package com.gerson.anvilofjustice;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import java.util.List;

@JeiPlugin
public class AnvilJeiPlugin implements IModPlugin {

    private static IJeiRuntime jeiRuntime = null;
    private static boolean trueUnlockedState = false;
    private static boolean spearUnlockedState = false;
    private static boolean lastCreativeSpoilersState = false;

    public AnvilJeiPlugin() {
        MinecraftForge.EVENT_BUS.addListener(this::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(this::onRecipesUpdated);
    }

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(AnvilOfJusticeMod.MODID, "jei_plugin");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        jeiRuntime = runtime;
        syncFromBook();
        applyJeiVisibility();
    }

    private void onRecipesUpdated(RecipesUpdatedEvent event) {
        syncFromBook();
        applyJeiVisibility();
    }

    private void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || jeiRuntime == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.tickCount % 10 == 0) {
            boolean prevTrue = trueUnlockedState;
            boolean prevSpear = spearUnlockedState;
            boolean prevSpoilers = lastCreativeSpoilersState;
            syncFromBook();
            if (prevTrue != trueUnlockedState || prevSpear != spearUnlockedState || prevSpoilers != ModCreativeTabs.creativeSpoilersUnlocked) {
                applyJeiVisibility();
            }
        }
    }

    private static void syncFromBook() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return;

        RecipeManager rm = mc.level.getRecipeManager();
        var book = player.getRecipeBook();

        trueUnlockedState = rm.byKey(SecretRecipeHider.TRUE_ANVIL_RECIPE).map(book::contains).orElse(false);
        spearUnlockedState = rm.byKey(SecretRecipeHider.SPEAR_RECIPE).map(book::contains).orElse(false);
    }

    public static void applyJeiVisibility() {
        if (jeiRuntime == null || Minecraft.getInstance().level == null) return;
        boolean spoilersUnlocked = ModCreativeTabs.creativeSpoilersUnlocked;
        lastCreativeSpoilersState = spoilersUnlocked;

        var ingredientManager = jeiRuntime.getIngredientManager();
        List<ItemStack> utilityItems = List.of(
                new ItemStack(ModItems.UNLOCK_EVERYTHING.get()),
                new ItemStack(ModItems.HIDE_SPOILERS.get()),
                new ItemStack(ModItems.CREATIVE_SPACER.get())
        );
        ingredientManager.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, utilityItems);

        List<ItemStack> spoilerItems = List.of(
                new ItemStack(ModItems.TRUE_ANVIL_OF_JUSTICE.get()),
                new ItemStack(ModItems.TRIAL_TRUE_ANVIL.get()),
                new ItemStack(ModItems.TRIAL_SPEAR_OF_JUSTICE.get())
        );
        if (spoilersUnlocked) {
            ingredientManager.addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, spoilerItems);
        } else {
            ingredientManager.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, spoilerItems);
        }

        RecipeManager rm = Minecraft.getInstance().level.getRecipeManager();
        rm.byKey(SecretRecipeHider.TRUE_ANVIL_RECIPE).ifPresent(r -> {
            if (r instanceof CraftingRecipe cr) {
                if (trueUnlockedState || spoilersUnlocked) {
                    jeiRuntime.getRecipeManager().unhideRecipes(RecipeTypes.CRAFTING, List.of(cr));
                } else {
                    jeiRuntime.getRecipeManager().hideRecipes(RecipeTypes.CRAFTING, List.of(cr));
                }
            }
        });

        rm.byKey(SecretRecipeHider.SPEAR_RECIPE).ifPresent(r -> {
            if (r instanceof CraftingRecipe cr) {
                if (spearUnlockedState || spoilersUnlocked) {
                    jeiRuntime.getRecipeManager().unhideRecipes(RecipeTypes.CRAFTING, List.of(cr));
                } else {
                    jeiRuntime.getRecipeManager().hideRecipes(RecipeTypes.CRAFTING, List.of(cr));
                }
            }
        });
    }
}

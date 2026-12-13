package com.gerson.anvilofjustice;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID)
public class SecretAnvilRecipes {

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        String name = event.getName();

        if (name == null || name.isBlank()) return;

        // Разрешаем секретный крафт ТОЛЬКО из обычной ванильной наковальни
        if (!left.is(Items.ANVIL)) return;

        // Убираем пробелы и приводим к нижнему регистру (чтобы не зависеть от регистра букв)
        String cleanName = name.replace(" ", "").toLowerCase();

        // 1. Обычная Наковальня правосудия ("Anvil Of Justice")
        if (cleanName.equals("anvilofjustice")) {
            event.setOutput(new ItemStack(ModItems.ANVIL_OF_JUSTICE.get()));
            event.setCost(5);
            event.setMaterialCost(1);
        }
        // 2. Реквием ("AnvilOfJustice:Requiem" или "AnvilOfJustice:Reqiem")
        else if (cleanName.equals("anvilofjustice:requiem") || cleanName.equals("anvilofjustice:reqiem")) {
            event.setOutput(new ItemStack(ModItems.ANVIL_OF_JUSTICE_REQUIEM.get()));
            event.setCost(15);
            event.setMaterialCost(1);
        }
        // 3. Истинная Наковальня правосудия ("True Anvil of Justice")
        else if (cleanName.equals("trueanvilofjustice")) {
            event.setOutput(new ItemStack(ModItems.TRUE_ANVIL_OF_JUSTICE.get()));
            event.setCost(30);
            event.setMaterialCost(1);
        }
    }
}

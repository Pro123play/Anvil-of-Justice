package com.gerson.anvilofjustice;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AnvilOfJusticeMod.MODID);

    public static final RegistryObject<Item> ANVIL_OF_JUSTICE = ITEMS.register("anvil_of_justice",
            () -> new AnvilOfJusticeItem(AnvilOfJusticeItem.AnvilTier.NORMAL));

    public static final RegistryObject<Item> ANVIL_OF_JUSTICE_REQUIEM = ITEMS.register("anvil_of_justice_requiem",
            () -> new AnvilOfJusticeItem(AnvilOfJusticeItem.AnvilTier.REQUIEM));

    public static final RegistryObject<Item> UNDYING_ANVIL_OF_JUSTICE = ITEMS.register("undying_anvil_of_justice",
            () -> new AnvilOfJusticeItem(AnvilOfJusticeItem.AnvilTier.UNDYING));

    public static final RegistryObject<Item> TRUE_ANVIL_OF_JUSTICE = ITEMS.register("true_anvil_of_justice",
            () -> new AnvilOfJusticeItem(AnvilOfJusticeItem.AnvilTier.TRUE));

    public static final RegistryObject<Item> HAMMER_OF_JUSTICE = ITEMS.register("hammer_of_justice",
            () -> new AnvilOfJusticeItem(AnvilOfJusticeItem.AnvilTier.HAMMER));

    public static final RegistryObject<Item> SPEAR_OF_JUSTICE = ITEMS.register("spear_of_justice",
            () -> new SpearOfJusticeItem(AnvilOfJusticeItem.AnvilTier.SPEAR));

    public static final RegistryObject<Item> TRIAL_TRUE_ANVIL = ITEMS.register("trial_true_anvil_of_justice",
            () -> new AnvilOfJusticeItem(AnvilOfJusticeItem.AnvilTier.TRIAL_TRUE));

    public static final RegistryObject<Item> TRIAL_SPEAR_OF_JUSTICE = ITEMS.register("trial_spear_of_justice",
            () -> new SpearOfJusticeItem(AnvilOfJusticeItem.AnvilTier.TRIAL_SPEAR));

    public static final RegistryObject<Item> UNLOCK_EVERYTHING = ITEMS.register("unlock_everything",
            () -> new CreativeSpoilerToggleItem(true));

    public static final RegistryObject<Item> HIDE_SPOILERS = ITEMS.register("hide_spoilers",
            () -> new CreativeSpoilerToggleItem(false));

    public static final RegistryObject<Item> CREATIVE_SPACER = ITEMS.register("creative_spacer",
            () -> new CreativeSpoilerToggleItem(false, true));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}

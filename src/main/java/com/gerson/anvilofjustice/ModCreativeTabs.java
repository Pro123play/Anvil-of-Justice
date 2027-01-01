package com.gerson.anvilofjustice;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AnvilOfJusticeMod.MODID);

    public static boolean creativeSpoilersUnlocked = false;

    public static final RegistryObject<CreativeModeTab> ANVIL_OF_JUSTICE_TAB = CREATIVE_TABS.register("anvil_of_justice_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.ANVIL_OF_JUSTICE.get()))
                    .title(Component.translatable("creativetab.anvilofjustice"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.ANVIL_OF_JUSTICE.get());
                        output.accept(ModItems.ANVIL_OF_JUSTICE_REQUIEM.get());
                        output.accept(ModItems.UNDYING_ANVIL_OF_JUSTICE.get());
                        output.accept(ModItems.HAMMER_OF_JUSTICE.get());
                        output.accept(ModItems.SPEAR_OF_JUSTICE.get());

                        if (creativeSpoilersUnlocked) {
                            output.accept(ModItems.TRUE_ANVIL_OF_JUSTICE.get());
                            output.accept(ModItems.TRIAL_TRUE_ANVIL.get());
                            output.accept(ModItems.TRIAL_SPEAR_OF_JUSTICE.get());
                            output.accept(ModItems.CREATIVE_SPACER.get());
                            output.accept(ModItems.CREATIVE_SPACER.get());
                            output.accept(ModItems.HIDE_SPOILERS.get());
                        } else {
                            output.accept(ModItems.CREATIVE_SPACER.get());
                            output.accept(ModItems.CREATIVE_SPACER.get());
                            output.accept(ModItems.UNLOCK_EVERYTHING.get());
                        }
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_TABS.register(eventBus);
    }
}

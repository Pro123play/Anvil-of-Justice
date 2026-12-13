package com.gerson.anvilofjustice;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AnvilOfJusticeMod.MODID);

    public static final RegistryObject<SoundEvent> ANVIL_OF_JUSTICE_ORIG =
            registerSound("anvil_of_justice_orig");

    public static final RegistryObject<SoundEvent> REQUIEM_MORE_JOJO =
            registerSound("requiem_more_jojo");

    public static final RegistryObject<SoundEvent> REQUIEM_EPIC =
            registerSound("requiem_epic");

    public static final RegistryObject<SoundEvent> ANVIL_OF_JUSTICE_ANCIENT =
            registerSound("anvil_of_justice_ancient");

    private static RegistryObject<SoundEvent> registerSound(String name) {
        return SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(
                        new ResourceLocation(AnvilOfJusticeMod.MODID, name)));
    }
}


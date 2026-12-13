package com.gerson.anvilofjustice.mixin;

import com.gerson.anvilofjustice.ModSoundSources;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;

@Mixin(SoundSource.class)
public class SoundSourceMixin {

    @Shadow
    @Final
    @Mutable
    private static SoundSource[] $VALUES;

    @Invoker("<init>")
    public static SoundSource anvilofjustice$invokeInit(String internalName, int internalId, String name) {
        throw new AssertionError();
    }

    @Unique
    private static SoundSource anvilofjustice$addVariant(String internalName, String soundName) {
        ArrayList<SoundSource> variants = new ArrayList<>(Arrays.asList($VALUES));
        SoundSource newSource = anvilofjustice$invokeInit(internalName, variants.get(variants.size() - 1).ordinal() + 1, soundName);
        variants.add(newSource);
        $VALUES = variants.toArray(new SoundSource[0]);
        return newSource;
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void anvilofjustice$injectCustomSource(CallbackInfo ci) {
        ModSoundSources.MUSIC_OF_JUSTICE = anvilofjustice$addVariant("MUSIC_OF_JUSTICE", "music_of_justice");
    }
}

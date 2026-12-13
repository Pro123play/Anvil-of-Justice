package com.gerson.anvilofjustice;

import net.minecraft.sounds.SoundSource;

public class ModSoundSources {
    public static SoundSource MUSIC_OF_JUSTICE;

    public static SoundSource getMusicOfJustice() {
        return MUSIC_OF_JUSTICE != null ? MUSIC_OF_JUSTICE : SoundSource.MUSIC;
    }
}

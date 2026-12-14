package com.gerson.anvilofjustice;

import com.mojang.blaze3d.audio.OggAudioStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Mod.EventBusSubscriber(modid = AnvilOfJusticeMod.MODID, value = Dist.CLIENT)
public class JusticeMusicHandler {

    private static GersonThemeInstance currentMusic = null;
    private static AnvilOfJusticeItem.AnvilTier currentTier = null;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null || mc.level == null) {
            stopMusic();
            return;
        }

        ItemStack heldAnvil = getHeldAnvil(player);

        if (!heldAnvil.isEmpty() && heldAnvil.getItem() instanceof AnvilOfJusticeItem anvilItem) {
            AnvilOfJusticeItem.AnvilTier tier = anvilItem.getEffectiveTier();

            if (currentMusic == null || !mc.getSoundManager().isActive(currentMusic) || currentTier != tier) {
                stopMusic();
                currentTier = tier;

                boolean useCustom = false;
                String customPath = "";
                SoundEvent builtInSound = ModSounds.ANVIL_OF_JUSTICE_ORIG.get();
                boolean isSpearPlaceholder = false;

                if (tier == AnvilOfJusticeItem.AnvilTier.NORMAL) {
                    AnvilConfig.NormalMusicMode mode = AnvilConfig.NORMAL_MUSIC_MODE.get();
                    useCustom = (mode == AnvilConfig.NormalMusicMode.CUSTOM);
                    customPath = AnvilConfig.CUSTOM_NORMAL_MUSIC_PATH.get().trim();
                    builtInSound = ModSounds.ANVIL_OF_JUSTICE_ORIG.get();
                } else if (tier == AnvilOfJusticeItem.AnvilTier.HAMMER) {
                    AnvilConfig.NormalMusicMode mode = AnvilConfig.HAMMER_MUSIC_MODE.get();
                    useCustom = (mode == AnvilConfig.NormalMusicMode.CUSTOM);
                    customPath = AnvilConfig.CUSTOM_HAMMER_MUSIC_PATH.get().trim();
                    builtInSound = ModSounds.ANVIL_OF_JUSTICE_ORIG.get();
                } else if (tier == AnvilOfJusticeItem.AnvilTier.REQUIEM) {
                    AnvilConfig.RequiemMusicMode mode = AnvilConfig.REQUIEM_MUSIC_MODE.get();
                    useCustom = (mode == AnvilConfig.RequiemMusicMode.CUSTOM);
                    customPath = AnvilConfig.CUSTOM_REQUIEM_MUSIC_PATH.get().trim();
                    builtInSound = (mode == AnvilConfig.RequiemMusicMode.EPIC)
                            ? ModSounds.REQUIEM_EPIC.get()
                            : ModSounds.REQUIEM_MORE_JOJO.get();
                } else if (tier == AnvilOfJusticeItem.AnvilTier.UNDYING) {
                    AnvilConfig.UndyingMusicMode mode = AnvilConfig.UNDYING_MUSIC_MODE.get();
                    useCustom = (mode == AnvilConfig.UndyingMusicMode.CUSTOM);
                    customPath = AnvilConfig.CUSTOM_UNDYING_MUSIC_PATH.get().trim();
                    builtInSound = (mode == AnvilConfig.UndyingMusicMode.MORE_JOJO)
                            ? ModSounds.REQUIEM_MORE_JOJO.get()
                            : ModSounds.REQUIEM_EPIC.get();
                } else if (tier == AnvilOfJusticeItem.AnvilTier.TRUE) {
                    AnvilConfig.SecretMusicMode mode = AnvilConfig.SECRET_MUSIC_MODE.get();
                    useCustom = (mode == AnvilConfig.SecretMusicMode.CUSTOM);
                    customPath = AnvilConfig.CUSTOM_SECRET_MUSIC_PATH.get().trim();
                    builtInSound = switch (mode) {
                        case JOJO -> ModSounds.REQUIEM_MORE_JOJO.get();
                        case EPIC -> ModSounds.REQUIEM_EPIC.get();
                        default -> ModSounds.ANVIL_OF_JUSTICE_ANCIENT.get();
                    };
                } else if (tier == AnvilOfJusticeItem.AnvilTier.SPEAR) {
                    AnvilConfig.SpearMusicMode mode = AnvilConfig.SPEAR_MUSIC_MODE.get();
                    useCustom = (mode == AnvilConfig.SpearMusicMode.CUSTOM);
                    customPath = AnvilConfig.CUSTOM_SPEAR_MUSIC_PATH.get().trim();
                    isSpearPlaceholder = !useCustom;
                }
                File customFile = null;
                if (useCustom && !customPath.isEmpty()) {
                    File f = new File(customPath);
                    if (f.exists() && f.getName().toLowerCase().endsWith(".ogg")) {
                        customFile = f;
                    }
                }

                if (isSpearPlaceholder || (tier == AnvilOfJusticeItem.AnvilTier.SPEAR && customFile == null)) {
                    return;
                }

                currentMusic = new GersonThemeInstance(builtInSound, customFile, tier.name().toLowerCase());
                mc.getSoundManager().play(currentMusic);
            }
        } else {
            stopMusic();
            currentTier = null;
        }
    }

    private static ItemStack getHeldAnvil(Player player) {
        if (player.getMainHandItem().getItem() instanceof AnvilOfJusticeItem) {
            return player.getMainHandItem();
        }
        if (player.getOffhandItem().getItem() instanceof AnvilOfJusticeItem) {
            return player.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }

    private static void stopMusic() {
        if (currentMusic != null) {
            currentMusic.fadeOut();
            currentMusic = null;
        }
    }

    public static class GersonThemeInstance extends AbstractTickableSoundInstance {
        private boolean stopping = false;
        private final File customFile;

        public GersonThemeInstance(SoundEvent defaultSound, File customFile, String tierName) {
            super(defaultSound, ModSoundSources.getMusicOfJustice(), SoundInstance.createUnseededRandom());
            this.customFile = customFile;
            this.looping = true;
            this.relative = true;
            this.volume = 0.85F;

            if (customFile != null) {
                this.sound = new Sound(
                        "anvilofjustice:custom_" + tierName + "_music",
                        ConstantFloat.of(1.0F),
                        ConstantFloat.of(1.0F),
                        1,
                        Sound.Type.FILE,
                        true,
                        false,
                        16
                );
            }
        }

        @Override
        public CompletableFuture<AudioStream> getStream(SoundBufferLibrary library, Sound sound, boolean looping) {
            if (customFile != null) {
                return CompletableFuture.supplyAsync(() -> {
                    try {
                        return new OggAudioStream(new FileInputStream(customFile));
                    } catch (IOException e) {
                        throw new CompletionException(e);
                    }
                });
            }
            return super.getStream(library, sound, looping);
        }

        public void fadeOut() {
            this.stopping = true;
        }

        @Override
        public void tick() {
            if (stopping) {
                this.volume -= 0.05F;
                if (this.volume <= 0.0F) {
                    this.stop();
                }
            }
        }
    }
}

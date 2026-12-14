package com.gerson.anvilofjustice;

import net.minecraftforge.common.ForgeConfigSpec;
import java.util.List;

public class AnvilConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public enum NormalMusicMode { ORIG, CUSTOM }
    public enum RequiemMusicMode { MORE_JOJO, EPIC, CUSTOM }
    public enum UndyingMusicMode { EPIC, MORE_JOJO, CUSTOM }
    public enum SecretMusicMode { ANTIENT, JOJO, EPIC, CUSTOM }
    public enum SpearMusicMode { PLACEHOLDER, CUSTOM }
    public enum StandType { WITH_HELMET, NO_HELMET }

    public static final ForgeConfigSpec.EnumValue<NormalMusicMode> NORMAL_MUSIC_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> CUSTOM_NORMAL_MUSIC_PATH;
    public static final ForgeConfigSpec.EnumValue<RequiemMusicMode> REQUIEM_MUSIC_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> CUSTOM_REQUIEM_MUSIC_PATH;
    public static final ForgeConfigSpec.EnumValue<UndyingMusicMode> UNDYING_MUSIC_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> CUSTOM_UNDYING_MUSIC_PATH;
    public static final ForgeConfigSpec.EnumValue<SecretMusicMode> SECRET_MUSIC_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> CUSTOM_SECRET_MUSIC_PATH;
    public static final ForgeConfigSpec.EnumValue<SpearMusicMode> SPEAR_MUSIC_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> CUSTOM_SPEAR_MUSIC_PATH;
    public static final ForgeConfigSpec.EnumValue<NormalMusicMode> HAMMER_MUSIC_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> CUSTOM_HAMMER_MUSIC_PATH;
    public static final ForgeConfigSpec.IntValue STAND_ANIM_DURATION_TICKS;

    public static final ForgeConfigSpec.EnumValue<StandType> STAND_TYPE;
    public static final ForgeConfigSpec.DoubleValue PARTICLE_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue COOLDOWN_TICKS;
    public static final ForgeConfigSpec.DoubleValue SPAWN_HEIGHT;
    public static final ForgeConfigSpec.DoubleValue THROW_SPEED;
    public static final ForgeConfigSpec.IntValue SPEAR_DESPAWN_TICKS;
    public static final ForgeConfigSpec.BooleanValue PROTECT_TAMED_PETS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> IGNORED_MOBS;
    public static final ForgeConfigSpec.IntValue OBTAIN_MESSAGE_SECONDS;
    public static final ForgeConfigSpec.BooleanValue PLAY_ANVIL_BREAK_SOUND;
    public static final ForgeConfigSpec.BooleanValue PLAY_ANVIL_LAND_SOUND;
    public static final ForgeConfigSpec.IntValue TIME_STOP_TICKS;
    public static final ForgeConfigSpec.DoubleValue TIME_STOP_RADIUS;
    public static final ForgeConfigSpec.BooleanValue FORCE_TIMESTOP_AUTOTARGET;
    public static final ForgeConfigSpec.IntValue BARRAGE_ANVIL_COUNT;
    public static final ForgeConfigSpec.DoubleValue PARRY_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue GREEN_SOUL_DOME_SECONDS;
    public static final ForgeConfigSpec.IntValue RING_ANVIL_COUNT;
    public static final ForgeConfigSpec.IntValue UNDYING_WILL_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.IntValue DEBUG_TRIAL_USES;
    static {
        BUILDER.push("Customisation");

        STAND_TYPE = BUILDER.comment("Внешний вид Стенда: WITH_HELMET или NO_HELMET.")
                .defineEnum("standType", StandType.WITH_HELMET);
        PARTICLE_MULTIPLIER = BUILDER.comment("Множитель частиц (0.0 = отключить, 1.0 = норма, до 3.0 = ярко).")
                .defineInRange("particleMultiplier", 1.0, 0.0, 3.0);
        PLAY_ANVIL_BREAK_SOUND = BUILDER.comment("Звук поломки наковальни при исчезновении.")
                .define("playAnvilBreakSound", true);
        PLAY_ANVIL_LAND_SOUND = BUILDER.comment("Звон приземления наковальни.")
                .define("playAnvilLandSound", true);
        OBTAIN_MESSAGE_SECONDS = BUILDER.comment("Время показа текста при первом получении (сек).")
                .defineInRange("obtainMessageDurationSeconds", 15, 3, 60);
        COOLDOWN_TICKS = BUILDER.comment("Перезарядка между атаками (в тиках).")
                .defineInRange("cooldownTicks", 10, 0, 200);
        SPAWN_HEIGHT = BUILDER.comment("Высота спавна наковальни над целью.")
                .defineInRange("spawnHeight", 12.0, 3.0, 50.0);
        THROW_SPEED = BUILDER.comment("Скорость полёта снарядов при броске по прямой.")
                .defineInRange("throwSpeed", 2.8, 0.5, 10.0);
        SPEAR_DESPAWN_TICKS = BUILDER.comment("Время жизни упавшего Копья до исчезновения (в тиках: 20 = 1 сек).")
                .defineInRange("spearDespawnTicks", 100, 10, 1200);
        PROTECT_TAMED_PETS = BUILDER.comment("Не атаковать прирученных питомцев.")
                .define("protectTamedPets", true);
        IGNORED_MOBS = BUILDER.comment("Список ID игнорируемых мобов.")
                .defineListAllowEmpty("ignoredMobs",
                        List.of("minecraft:villager", "minecraft:iron_golem", "minecraft:wandering_trader"),
                        obj -> obj instanceof String);
        TIME_STOP_TICKS = BUILDER.comment("Длительность остановки времени (в тиках).")
                .defineInRange("timeStopDurationTicks", 50, 10, 400);
        TIME_STOP_RADIUS = BUILDER.comment("Радиус остановки времени вокруг игрока (блоки).")
                .defineInRange("timeStopRadius", 8.0, 2.0, 30.0);
        FORCE_TIMESTOP_AUTOTARGET = BUILDER.comment("Принудительный авто-таргет во время THE WARUDO!.")
                .define("forceTimeStopAutoTarget", true);
        BARRAGE_ANVIL_COUNT = BUILDER.comment("Количество наковален в очереди 'Ярость Стенда'.")
                .defineInRange("barrageAnvilCount", 8, 2, 30);
        PARRY_DAMAGE_MULTIPLIER = BUILDER.comment("Множитель урона при парировании у Undying Anvil.")
                .defineInRange("parryDamageMultiplier", 3.0, 1.0, 20.0);
        GREEN_SOUL_DOME_SECONDS = BUILDER.comment("Длительность Купола Зелёной Души (сек).")
                .defineInRange("greenSoulDomeSeconds", 5, 1, 30);
        RING_ANVIL_COUNT = BUILDER.comment("Количество наковален в Кольце Правосудия.")
                .defineInRange("ringAnvilCount", 12, 4, 36);
        UNDYING_WILL_COOLDOWN_SECONDS = BUILDER.comment("Перезарядка спасения от смерти (сек).")
                .defineInRange("undyingWillCooldownSeconds", 60, 5, 600);
        STAND_ANIM_DURATION_TICKS = BUILDER
                .comment("Длительность анимации удара Стенда в тиках (меньше = быстрее удар: 5 = молниеносно, 8 = стандарт, 20 = медленно).")
                .defineInRange("standAnimationDurationTicks", 7, 3, 40);
        BUILDER.pop();

        BUILDER.push("Music Settings");
        NORMAL_MUSIC_MODE = BUILDER.defineEnum("normalMusicMode", NormalMusicMode.ORIG);
        CUSTOM_NORMAL_MUSIC_PATH = BUILDER.define("customNormalMusicPath", "");
        REQUIEM_MUSIC_MODE = BUILDER.defineEnum("requiemMusicMode", RequiemMusicMode.MORE_JOJO);
        CUSTOM_REQUIEM_MUSIC_PATH = BUILDER.define("customRequiemMusicPath", "");
        UNDYING_MUSIC_MODE = BUILDER.defineEnum("undyingMusicMode", UndyingMusicMode.EPIC);
        CUSTOM_UNDYING_MUSIC_PATH = BUILDER.define("customUndyingMusicPath", "");
        SECRET_MUSIC_MODE = BUILDER.defineEnum("secretMusicMode", SecretMusicMode.ANTIENT);
        CUSTOM_SECRET_MUSIC_PATH = BUILDER.define("customSecretMusicPath", "");
        SPEAR_MUSIC_MODE = BUILDER.comment("PLACEHOLDER (без музыки) или CUSTOM (свой .ogg).")
                .defineEnum("spearMusicMode", SpearMusicMode.PLACEHOLDER);
        CUSTOM_SPEAR_MUSIC_PATH = BUILDER.define("customSpearMusicPath", "");
        HAMMER_MUSIC_MODE = BUILDER.comment("Режим музыки для Hammer of Justice: ORIG или CUSTOM.")
                .defineEnum("hammerMusicMode", NormalMusicMode.ORIG);
        CUSTOM_HAMMER_MUSIC_PATH = BUILDER.define("customHammerMusicPath", "");

        BUILDER.pop();

        BUILDER.push("Debug (Danger Zone)");
        DEBUG_TRIAL_USES = BUILDER.comment("Отладочный буфер частиц при попадании.")
                .defineInRange("debugParticleHitBuffer", 12, 1, 100);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    public static void forceRegenerateConfig() {
        STAND_TYPE.set(StandType.WITH_HELMET);
        PARTICLE_MULTIPLIER.set(1.0);
        PLAY_ANVIL_BREAK_SOUND.set(true);
        PLAY_ANVIL_LAND_SOUND.set(true);
        OBTAIN_MESSAGE_SECONDS.set(15);
        COOLDOWN_TICKS.set(10);
        SPAWN_HEIGHT.set(12.0);
        THROW_SPEED.set(2.8);
        SPEAR_DESPAWN_TICKS.set(100);
        PROTECT_TAMED_PETS.set(true);
        IGNORED_MOBS.set(List.of("minecraft:villager", "minecraft:iron_golem", "minecraft:wandering_trader"));
        TIME_STOP_TICKS.set(50);
        TIME_STOP_RADIUS.set(8.0);
        FORCE_TIMESTOP_AUTOTARGET.set(true);
        BARRAGE_ANVIL_COUNT.set(8);
        PARRY_DAMAGE_MULTIPLIER.set(3.0);
        GREEN_SOUL_DOME_SECONDS.set(5);
        RING_ANVIL_COUNT.set(12);
        UNDYING_WILL_COOLDOWN_SECONDS.set(60);
        NORMAL_MUSIC_MODE.set(NormalMusicMode.ORIG);
        CUSTOM_NORMAL_MUSIC_PATH.set("");
        REQUIEM_MUSIC_MODE.set(RequiemMusicMode.MORE_JOJO);
        CUSTOM_REQUIEM_MUSIC_PATH.set("");
        UNDYING_MUSIC_MODE.set(UndyingMusicMode.EPIC);
        CUSTOM_UNDYING_MUSIC_PATH.set("");
        SECRET_MUSIC_MODE.set(SecretMusicMode.ANTIENT);
        CUSTOM_SECRET_MUSIC_PATH.set("");
        SPEAR_MUSIC_MODE.set(SpearMusicMode.PLACEHOLDER);
        CUSTOM_SPEAR_MUSIC_PATH.set("");
        DEBUG_TRIAL_USES.set(25);
        STAND_ANIM_DURATION_TICKS.set(7);
        HAMMER_MUSIC_MODE.set(NormalMusicMode.ORIG);
        CUSTOM_HAMMER_MUSIC_PATH.set("");
        SPEC.save();
    }
}

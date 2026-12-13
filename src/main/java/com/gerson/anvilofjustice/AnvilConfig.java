package com.gerson.anvilofjustice;

import net.minecraftforge.common.ForgeConfigSpec;
import java.util.List;

public class AnvilConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public enum NormalMusicMode {
        ORIG,
        CUSTOM
    }

    public enum RequiemMusicMode {
        MORE_JOJO,
        EPIC,
        CUSTOM
    }

    public enum UndyingMusicMode {
        EPIC,
        MORE_JOJO,
        CUSTOM
    }

    public enum SecretMusicMode {
        ANTIENT,
        JOJO,
        EPIC,
        CUSTOM
    }

    public enum StandType {
        WITH_HELMET,
        NO_HELMET
    }

    // 1. Музыка
    public static final ForgeConfigSpec.EnumValue<NormalMusicMode> NORMAL_MUSIC_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> CUSTOM_NORMAL_MUSIC_PATH;

    public static final ForgeConfigSpec.EnumValue<RequiemMusicMode> REQUIEM_MUSIC_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> CUSTOM_REQUIEM_MUSIC_PATH;

    public static final ForgeConfigSpec.EnumValue<UndyingMusicMode> UNDYING_MUSIC_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> CUSTOM_UNDYING_MUSIC_PATH;

    public static final ForgeConfigSpec.EnumValue<SecretMusicMode> SECRET_MUSIC_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> CUSTOM_SECRET_MUSIC_PATH;

    // 2. Кастомизация (внешний вид, способности, бой и интерфейс)
    public static final ForgeConfigSpec.EnumValue<StandType> STAND_TYPE;
    public static final ForgeConfigSpec.IntValue COOLDOWN_TICKS;
    public static final ForgeConfigSpec.DoubleValue SPAWN_HEIGHT;
    public static final ForgeConfigSpec.DoubleValue THROW_SPEED;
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

    static {
        // ==========================================
        // КНОПКА 1: CUSTOMISATION
        // ==========================================
        BUILDER.push("Customisation");

        STAND_TYPE = BUILDER
                .comment("Внешний вид Стенда у Requiem: WITH_HELMET (в шлеме-наковальне) или NO_HELMET (без шлема, черепаха).")
                .defineEnum("standType", StandType.WITH_HELMET);

        PLAY_ANVIL_BREAK_SOUND = BUILDER
                .comment("Проигрывать звук поломки наковальни при её исчезновении после атаки.")
                .define("playAnvilBreakSound", true);

        PLAY_ANVIL_LAND_SOUND = BUILDER
                .comment("Проигрывать звон приземления наковальни при попадании/падении.")
                .define("playAnvilLandSound", true);

        OBTAIN_MESSAGE_SECONDS = BUILDER
                .comment("Время отображения текста на экране при первом получении наковальни (в секундах).")
                .defineInRange("obtainMessageDurationSeconds", 15, 3, 60);

        COOLDOWN_TICKS = BUILDER
                .comment("Перезарядка между атаками (в тиках: 20 тиков = 1 сек).")
                .defineInRange("cooldownTicks", 10, 0, 200);

        SPAWN_HEIGHT = BUILDER
                .comment("Высота спавна наковальни над целью при обычной атаке.")
                .defineInRange("spawnHeight", 12.0, 3.0, 50.0);

        THROW_SPEED = BUILDER
                .comment("Скорость полёта наковальни при броске по прямой (Secondary Attack).")
                .defineInRange("throwSpeed", 2.8, 0.5, 10.0);

        PROTECT_TAMED_PETS = BUILDER
                .comment("Не атаковать и не наносить урон прирученным питомцам.")
                .define("protectTamedPets", true);

        IGNORED_MOBS = BUILDER
                .comment("Список ID мобов, которых наковальня игнорирует и не бьёт.")
                .defineListAllowEmpty("ignoredMobs",
                        List.of("minecraft:villager", "minecraft:iron_golem", "minecraft:wandering_trader"),
                        obj -> obj instanceof String);

        TIME_STOP_TICKS = BUILDER
                .comment("Длительность остановки времени (THE WARUDO!) у Requiem (в тиках: 20 тиков = 1 сек).")
                .defineInRange("timeStopDurationTicks", 50, 10, 400);

        TIME_STOP_RADIUS = BUILDER
                .comment("Радиус области остановки времени (THE WARUDO!) вокруг игрока (в блоках).")
                .defineInRange("timeStopRadius", 8.0, 2.0, 30.0);

        FORCE_TIMESTOP_AUTOTARGET = BUILDER
                .comment("Принудительный авто-таргет для наковален во время остановки времени THE WARUDO! (не затрагивает главный авто-таргет на клавишу R).")
                .define("forceTimeStopAutoTarget", true);

        BARRAGE_ANVIL_COUNT = BUILDER
                .comment("Количество наковален в очереди 'Ярость Стенда' у Requiem.")
                .defineInRange("barrageAnvilCount", 8, 2, 30);


        PARRY_DAMAGE_MULTIPLIER = BUILDER
                .comment("Множитель урона при успешном парировании у Undying Anvil.")
                .defineInRange("parryDamageMultiplier", 3.0, 1.0, 20.0);

        GREEN_SOUL_DOME_SECONDS = BUILDER
                .comment("Длительность Купола Зелёной Души у Secret Weapon (в секундах).")
                .defineInRange("greenSoulDomeSeconds", 5, 1, 30);

        RING_ANVIL_COUNT = BUILDER
                .comment("Количество наковален в Кольце Правосудия у Secret Weapon.")
                .defineInRange("ringAnvilCount", 12, 4, 36);

        UNDYING_WILL_COOLDOWN_SECONDS = BUILDER
                .comment("Перезарядка пассивного спасения от смерти 'Несгибаемая воля' у Secret Weapon (в секундах).")
                .defineInRange("undyingWillCooldownSeconds", 60, 5, 600);

        BUILDER.pop();

        // ==========================================
        // КНОПКА 2: MUSIC SETTINGS
        // ==========================================
        BUILDER.push("Music Settings");

        NORMAL_MUSIC_MODE = BUILDER
                .comment("Режим музыки для обычной Наковальни правосудия: ORIG (оригинальный трек) или CUSTOM (свой .ogg файл).")
                .defineEnum("normalMusicMode", NormalMusicMode.ORIG);

        CUSTOM_NORMAL_MUSIC_PATH = BUILDER
                .comment("Путь к своему .ogg файлу для обычной Наковальни правосудия (если normalMusicMode = CUSTOM).")
                .define("customNormalMusicPath", "");

        REQUIEM_MUSIC_MODE = BUILDER
                .comment("Режим музыки для Requiem: MORE_JOJO, EPIC или CUSTOM.")
                .defineEnum("requiemMusicMode", RequiemMusicMode.MORE_JOJO);

        CUSTOM_REQUIEM_MUSIC_PATH = BUILDER
                .comment("Путь к своему .ogg файлу для Requiem.")
                .define("customRequiemMusicPath", "");

        UNDYING_MUSIC_MODE = BUILDER
                .comment("Режим музыки для Undying Anvil: EPIC (эпик-ремикс), MORE_JOJO или CUSTOM.")
                .defineEnum("undyingMusicMode", UndyingMusicMode.EPIC);

        CUSTOM_UNDYING_MUSIC_PATH = BUILDER
                .comment("Путь к своему .ogg файлу для Undying Anvil.")
                .define("customUndyingMusicPath", "");

        SECRET_MUSIC_MODE = BUILDER
                .comment("Выбор трека для Secret Weapon: ANTIENT, JOJO, EPIC или CUSTOM (свой .ogg файл).")
                .defineEnum("secretMusicMode", SecretMusicMode.ANTIENT);

        CUSTOM_SECRET_MUSIC_PATH = BUILDER
                .comment("Путь к своему .ogg файлу для Secret Weapon.")
                .define("customSecretMusicPath", "");

        BUILDER.pop();
        SPEC = BUILDER.build();
    }
    public static void forceRegenerateConfig() throws java.io.IOException {
        java.nio.file.Path configPath = net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().resolve("anvilofjustice-common.toml");
        java.nio.file.Files.deleteIfExists(configPath);

        com.electronwill.nightconfig.core.file.CommentedFileConfig configData = com.electronwill.nightconfig.core.file.CommentedFileConfig.builder(configPath)
                .sync()
                .autosave()
                .writingMode(com.electronwill.nightconfig.core.io.WritingMode.REPLACE)
                .build();

        configData.load();
        SPEC.setConfig(configData);
        SPEC.correct(configData);
        configData.save();
    }
}

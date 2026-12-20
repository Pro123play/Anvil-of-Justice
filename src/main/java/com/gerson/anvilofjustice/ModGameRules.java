package com.gerson.anvilofjustice;

import net.minecraft.world.level.GameRules;

public class ModGameRules {
    public static GameRules.Key<GameRules.IntegerValue> ANVIL_DAMAGE;
    public static GameRules.Key<GameRules.IntegerValue> SPEAR_DAMAGE;
    public static GameRules.Key<GameRules.IntegerValue> KILL_STAY_TICKS;
    public static GameRules.Key<GameRules.IntegerValue> MISS_STAY_TICKS;
    public static GameRules.Key<GameRules.BooleanValue> PLACE_ON_MISS;

    public static void register() {
        ANVIL_DAMAGE = GameRules.register(
                "anvilOfJusticeDamage",
                GameRules.Category.MOBS,
                GameRules.IntegerValue.create(20)
        );

        SPEAR_DAMAGE = GameRules.register(
                "spearOfJusticeDamage",
                GameRules.Category.MOBS,
                GameRules.IntegerValue.create(20)
        );

        KILL_STAY_TICKS = GameRules.register(
                "anvilOfJusticeKillStayTicks",
                GameRules.Category.MISC,
                GameRules.IntegerValue.create(40)
        );

        MISS_STAY_TICKS = GameRules.register(
                "anvilOfJusticeMissStayTicks",
                GameRules.Category.MISC,
                GameRules.IntegerValue.create(15)
        );

        PLACE_ON_MISS = GameRules.register(
                "anvilOfJusticePlaceOnMiss",
                GameRules.Category.MISC,
                GameRules.BooleanValue.create(true)
        );
    }
}

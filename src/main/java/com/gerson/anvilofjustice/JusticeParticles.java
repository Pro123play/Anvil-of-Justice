package com.gerson.anvilofjustice;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;

public class JusticeParticles {

    public static void spawn(ServerLevel level, ParticleOptions type, double x, double y, double z,
                             int baseCount, double dx, double dy, double dz, double speed) {
        double mult = AnvilConfig.PARTICLE_MULTIPLIER.get();
        if (mult <= 0.001D) {
            return;
        }

        int finalCount = Math.max(1, (int) Math.round(baseCount * mult));
        double spreadScale = mult > 1.0D ? (1.0D + (mult - 1.0D) * 0.25D) : 1.0D;

        level.sendParticles(type, x, y, z, finalCount, dx * spreadScale, dy * spreadScale, dz * spreadScale, speed);
    }
}

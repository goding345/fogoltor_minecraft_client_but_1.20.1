package com.fogoltor.modules.visuals;

import com.fogoltor.core.Quality;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ModeSetting;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

/** Косметичні частинки навколо персонажа: німб, орбіта або шлейф. */
public final class AuraModule extends Module {
    private final ModeSetting mode = add(new ModeSetting("Mode", "Halo", "Halo", "Orbit", "Trail"));
    private final ModeSetting particle = add(new ModeSetting("Particle", "End Rod",
            "End Rod", "Soul Fire", "Flame", "Hearts", "Notes", "Cloud", "Glow", "Spark"));
    private final NumberSetting density = add(new NumberSetting("Density", 2, 1, 6, 1));
    private final BooleanSetting thirdPersonOnly = add(new BooleanSetting("Third person only", true));

    private int ticks;

    public AuraModule() {
        super("Aura", "Halo, orbit or trail particles around you", Category.VISUALS);
    }

    private ParticleOptions type() {
        if (particle.is("Soul Fire")) {
            return ParticleTypes.SOUL_FIRE_FLAME;
        }
        if (particle.is("Flame")) {
            return ParticleTypes.FLAME;
        }
        if (particle.is("Hearts")) {
            return ParticleTypes.HEART;
        }
        if (particle.is("Notes")) {
            return ParticleTypes.NOTE;
        }
        if (particle.is("Cloud")) {
            return ParticleTypes.CLOUD;
        }
        if (particle.is("Glow")) {
            return ParticleTypes.GLOW;
        }
        if (particle.is("Spark")) {
            return ParticleTypes.ELECTRIC_SPARK;
        }
        return ParticleTypes.END_ROD;
    }

    @Override
    public void onTick() {
        LocalPlayer player = mc.player;
        if (player.isSpectator() || player.isInvisible()
                || (thirdPersonOnly.isEnabled() && mc.options.getCameraType().isFirstPerson())) {
            return;
        }
        ticks++;
        if (Quality.low() && (ticks & 1) == 1) {
            return;
        }
        int n = Math.max(1, Math.round(density.getInt() * Quality.scale()));
        ParticleOptions type = type();
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        RandomSource random = mc.level.random;

        if (mode.is("Halo")) {
            double top = y + player.getBbHeight() + 0.28;
            for (int k = 0; k < n; k++) {
                double angle = ticks * 0.22 + k * Math.PI * 2.0 / n;
                mc.level.addParticle(type, x + Math.cos(angle) * 0.36, top, z + Math.sin(angle) * 0.36, 0.0, 0.0, 0.0);
            }
        } else if (mode.is("Orbit")) {
            for (int k = 0; k < n; k++) {
                double angle = ticks * 0.16 + k * Math.PI * 2.0 / n;
                double height = 0.25 + (k % 3) * 0.55;
                mc.level.addParticle(type, x + Math.cos(angle) * 0.75, y + height + Math.sin(ticks * 0.08 + k) * 0.1,
                        z + Math.sin(angle) * 0.75, 0.0, 0.0, 0.0);
            }
        } else if (player.getDeltaMovement().horizontalDistanceSqr() > 0.0009) {
            for (int k = 0; k < n; k++) {
                mc.level.addParticle(type, x + random.nextGaussian() * 0.15, y + 0.1 + random.nextDouble() * 0.3,
                        z + random.nextGaussian() * 0.15, 0.0, 0.01, 0.0);
            }
        }
    }
}

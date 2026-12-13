package com.fogoltor.modules.visuals;

import com.fogoltor.core.Fogoltor;
import com.fogoltor.core.Quality;
import com.fogoltor.gui.Draw;
import com.fogoltor.gui.Theme;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ColorSetting;
import com.fogoltor.setting.ModeSetting;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.fogoltor.render.DancerRenderer;
import com.fogoltor.render.Dances;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Візуальні ефекти при вбивстві цілі, по якій ви щойно вдарили: частинки, спалах екрана,
 * спливаюче повідомлення з серією вбивств і звук. Усе відбувається лише на вашому клієнті.
 */
public final class KillEffectsModule extends Module {
    private static final String[] RANDOM_POOL = {"Soul Rise", "Fireworks", "Totem", "Rings", "Spiral", "Hearts"};
    private static final long TRACK_MS = 8000L;
    private static final long STREAK_MS = 6000L;

    private final ModeSetting effect = add(new ModeSetting("Effect", "None",
            "Soul Rise", "Fireworks", "Totem", "Rings", "Spiral", "Hearts", "Lightning", "Random", "None"));
    private final NumberSetting amount = add(new NumberSetting("Particles", 40, 10, 120, 5));
    private final ModeSetting dancer = add(new ModeSetting("Dancer", "Cossack",
            "Cossack", "Steve", "Tsundere", "Teto", "Femboy", "Companion", "Off"));
    private final ModeSetting dance = add(new ModeSetting("Dance", "Hopak",
            "Hopak", "Disco", "Robot", "Twirl", "Shuffle", "Wave", "Swing", "Random"));
    private final NumberSetting dancerSize = add(new NumberSetting("Dancer size", 1.0, 0.4, 1.5, 0.1));
    private final NumberSetting danceSeconds = add(new NumberSetting("Dance seconds", 5, 3, 10, 1));
    private final BooleanSetting shoulderDance = add(new BooleanSetting("Shoulder character dances", true));
    private final BooleanSetting popup = add(new BooleanSetting("Kill popup", true));
    private final BooleanSetting flash = add(new BooleanSetting("Screen flash", true));
    private final ColorSetting flashColor = add(new ColorSetting("Flash color", 0.603F, 0.76F, 0.96F));
    private final ModeSetting sound = add(new ModeSetting("Sound", "Level Up", "Off", "Orb", "Level Up", "Ding"));
    private final BooleanSetting playersOnly = add(new BooleanSetting("Players only", false));

    private static final class Scheduled {
        final String mode;
        final double x;
        final double y;
        final double z;
        int delay;
        int age;

        Scheduled(String mode, double x, double y, double z, int delay) {
            this.mode = mode;
            this.x = x;
            this.y = y;
            this.z = z;
            this.delay = delay;
        }
    }

    private final List<Scheduled> scheduled = new ArrayList<>();
    private LivingEntity target;
    private String targetName = "";
    private long targetTime;
    private double lastX;
    private double lastY;
    private double lastZ;
    private float lastHeight = 1.8F;
    private int kills;
    private int streak;
    private long lastKill;
    private long popupTime = -100000L;
    private long flashTime = -100000L;
    private String popupName = "";

    public KillEffectsModule() {
        super("Kill Effects", "Particles, flash and popup when you kill a target", Category.VISUALS);
    }

    @Override
    public void onAttack(AttackEntityEvent event) {
        Entity hit = event.getTarget();
        if (hit instanceof LivingEntity living && living != mc.player && (!playersOnly.isEnabled() || living instanceof Player)) {
            target = living;
            targetName = living.getDisplayName().getString();
            targetTime = System.currentTimeMillis();
        }
    }

    @Override
    public void onTick() {
        long now = System.currentTimeMillis();
        if (target != null) {
            lastX = target.getX();
            lastY = target.getY();
            lastZ = target.getZ();
            lastHeight = target.getBbHeight();
            boolean dead = target.isDeadOrDying()
                    || (target.isRemoved() && target.getRemovalReason() == Entity.RemovalReason.KILLED);
            if (dead) {
                if (now - targetTime <= TRACK_MS) {
                    onKill(now);
                }
                target = null;
            } else if (now - targetTime > TRACK_MS) {
                target = null;
            }
        }
        tickScheduled();
    }

    @Override
    protected void onDisable() {
        target = null;
        scheduled.clear();
        DancerRenderer.clear();
    }

    // ------------------------------------------------------------------ вбивство

    private void onKill(long now) {
        kills++;
        streak = now - lastKill <= STREAK_MS ? streak + 1 : 1;
        lastKill = now;
        popupTime = now;
        flashTime = now;
        popupName = targetName;

        if (sound.is("Orb")) {
            play(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F);
        } else if (sound.is("Level Up")) {
            play(SoundEvents.PLAYER_LEVELUP, 1.2F);
        } else if (sound.is("Ding")) {
            play(SoundEvents.ARROW_HIT_PLAYER, 1.0F);
        }

        String mode = effect.getValue();
        if (effect.is("Random")) {
            mode = RANDOM_POOL[mc.level.random.nextInt(RANDOM_POOL.length)];
        }
        spawn(mode, lastX, lastY, lastZ, lastHeight);
        startDance();
    }

    /** Танцюрист на місці вбивства та (за бажанням) танець персонажа на плечі. */
    private void startDance() {
        CompanionsModule companions = Fogoltor.getInstance().getModules().get(CompanionsModule.class);
        String companion = companions == null ? "Off" : companions.character();
        String danceName = Dances.pick(dance.getValue());

        if (!dancer.is("Off")) {
            String who = dancer.getValue();
            if (who.equals("Companion")) {
                who = companion.equals("Off") ? "Steve" : companion;
            }
            DancerRenderer.spawn(who, danceName, lastX, lastY, lastZ, danceSeconds.getFloat(), dancerSize.getFloat());
        }
        if (shoulderDance.isEnabled() && !companion.equals("Off")) {
            Dances.startShoulder(danceName, danceSeconds.getFloat());
        }
    }

    @Override
    public void onRenderWorld(RenderLevelStageEvent event) {
        DancerRenderer.render(event);
    }

    private void play(SoundEvent event, float pitch) {
        mc.getSoundManager().play(SimpleSoundInstance.forUI(event, pitch));
    }

    private void particle(ParticleOptions type, double x, double y, double z, double vx, double vy, double vz) {
        mc.level.addParticle(type, x, y, z, vx, vy, vz);
    }

    private void spawn(String mode, double x, double y, double z, float height) {
        RandomSource random = mc.level.random;
        int n = Math.max(6, Math.round(amount.getInt() * Quality.scale()));
        double cy = y + height * 0.5;
        switch (mode) {
            case "Soul Rise" -> {
                for (int i = 0; i < n; i++) {
                    particle(ParticleTypes.SOUL, x + random.nextGaussian() * 0.25, y + random.nextDouble() * height,
                            z + random.nextGaussian() * 0.25, 0.0, 0.05 + random.nextDouble() * 0.07, 0.0);
                }
                for (int i = 0; i < n / 3; i++) {
                    particle(ParticleTypes.SOUL_FIRE_FLAME, x + random.nextGaussian() * 0.2, y + random.nextDouble() * 0.4,
                            z + random.nextGaussian() * 0.2, 0.0, 0.08 + random.nextDouble() * 0.06, 0.0);
                }
            }
            case "Fireworks" -> {
                for (int i = 0; i < n; i++) {
                    double[] dir = randomDirection(random);
                    particle(ParticleTypes.FIREWORK, x, cy, z, dir[0] * 0.28, dir[1] * 0.28, dir[2] * 0.28);
                }
                particle(ParticleTypes.FLASH, x, cy, z, 0.0, 0.0, 0.0);
            }
            case "Totem" -> {
                for (int i = 0; i < n; i++) {
                    double[] dir = randomDirection(random);
                    particle(ParticleTypes.TOTEM_OF_UNDYING, x, cy, z, dir[0] * 0.5, Math.abs(dir[1]) * 0.6 + 0.1, dir[2] * 0.5);
                }
            }
            case "Rings" -> {
                scheduled.add(new Scheduled("ring", x, y + 0.1, z, 0));
                scheduled.add(new Scheduled("ring", x, y + 0.6, z, 3));
                scheduled.add(new Scheduled("ring", x, y + 1.1, z, 6));
            }
            case "Spiral" -> scheduled.add(new Scheduled("spiral", x, y, z, 0));
            case "Hearts" -> {
                for (int i = 0; i < Math.max(6, n / 4); i++) {
                    particle(ParticleTypes.HEART, x + random.nextGaussian() * 0.4, y + random.nextDouble() * height,
                            z + random.nextGaussian() * 0.4, 0.0, 0.05, 0.0);
                }
            }
            case "Lightning" -> {
                // зигзагоподібна «блискавка» з частинок згори донизу
                double bx = x + random.nextGaussian() * 0.3;
                double bz = z + random.nextGaussian() * 0.3;
                for (double by = y + 14.0; by >= y; by -= 0.35) {
                    bx += random.nextGaussian() * 0.18;
                    bz += random.nextGaussian() * 0.18;
                    particle(ParticleTypes.END_ROD, bx, by, bz, 0.0, 0.0, 0.0);
                    particle(ParticleTypes.ELECTRIC_SPARK, bx, by, bz, 0.0, 0.0, 0.0);
                }
                particle(ParticleTypes.FLASH, x, y + 1.0, z, 0.0, 0.0, 0.0);
                for (int i = 0; i < n / 2; i++) {
                    double[] dir = randomDirection(random);
                    particle(ParticleTypes.ELECTRIC_SPARK, x, cy, z, dir[0] * 0.4, dir[1] * 0.4, dir[2] * 0.4);
                }
                play(SoundEvents.LIGHTNING_BOLT_THUNDER, 1.0F);
            }
            default -> {
                // невідомий режим: нічого не робимо
            }
        }
    }

    private static double[] randomDirection(RandomSource random) {
        double x = random.nextGaussian();
        double y = random.nextGaussian();
        double z = random.nextGaussian();
        double len = Math.max(1.0E-4, Math.sqrt(x * x + y * y + z * z));
        return new double[]{x / len, y / len, z / len};
    }

    private void tickScheduled() {
        if (scheduled.isEmpty() || mc.level == null) {
            return;
        }
        for (int i = scheduled.size() - 1; i >= 0; i--) {
            Scheduled s = scheduled.get(i);
            if (s.delay > 0) {
                s.delay--;
                continue;
            }
            if (s.mode.equals("ring")) {
                int points = Quality.low() ? 18 : 36;
                for (int k = 0; k < points; k++) {
                    double angle = k * Math.PI * 2.0 / points;
                    particle(ParticleTypes.END_ROD, s.x, s.y, s.z, Math.cos(angle) * 0.16, 0.01, Math.sin(angle) * 0.16);
                }
                scheduled.remove(i);
            } else {
                for (int k = 0; k < 3; k++) {
                    double angle = s.age * 0.55 + k * Math.PI * 2.0 / 3.0;
                    double radius = 0.9 - s.age * 0.015;
                    particle(ParticleTypes.END_ROD, s.x + Math.cos(angle) * radius, s.y + s.age * 0.08,
                            s.z + Math.sin(angle) * radius, 0.0, 0.0, 0.0);
                }
                s.age++;
                if (s.age > 28) {
                    scheduled.remove(i);
                }
            }
        }
    }

    // ------------------------------------------------------------------ HUD

    @Override
    public void onRenderHud(GuiGraphics g, int width, int height) {
        long now = System.currentTimeMillis();
        int accent = Theme.accent();

        if (flash.isEnabled()) {
            float t = (now - flashTime) / 550.0F;
            if (t >= 0.0F && t < 1.0F) {
                float fade = (1.0F - t) * (1.0F - t);
                int rgb = flashColor.getRgb();
                Draw.edgeGlow(g, width, height, rgb, 0.55F * fade, 90);
                g.fill(0, 0, width, height, Theme.col(rgb, 0.10F * fade));
            }
        }

        if (popup.isEnabled()) {
            float age = (now - popupTime) / 2200.0F;
            if (age >= 0.0F && age < 1.0F) {
                float alpha = age < 0.1F ? age / 0.1F : (age > 0.75F ? (1.0F - age) / 0.25F : 1.0F);
                float scale = 1.0F + 0.35F * Math.max(0.0F, 1.0F - age / 0.12F);
                String title = streak > 1 ? "KILL STREAK x" + streak : "ELIMINATED";
                String sub = popupName + "   #" + kills;
                int w = Math.max(Draw.width(title), Draw.width(sub)) + 34;
                g.pose().pushPose();
                g.pose().translate(width / 2.0F, height * 0.2F, 0.0F);
                g.pose().scale(scale, scale, 1.0F);
                Draw.round(g, -w / 2 - 1, -17, w + 2, 36, 6, Theme.col(accent, 0.9F * alpha));
                Draw.round(g, -w / 2, -16, w, 34, 5, Theme.col(0x0B0C0E, 0.88F * alpha));
                Draw.centered(g, title, 0, -9, Theme.col(accent, alpha));
                Draw.centered(g, sub, 0, 3, Theme.col(Theme.TEXT, alpha));
                g.pose().popPose();
            }
        }
    }
}

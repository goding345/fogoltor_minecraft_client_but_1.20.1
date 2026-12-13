package com.fogoltor.modules.client;

import com.fogoltor.FogoltorMod;
import com.fogoltor.core.FpsTracker;
import com.fogoltor.core.Quality;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ModeSetting;
import com.fogoltor.setting.NumberSetting;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Підвищення FPS: пресети відео-налаштувань, адаптивна якість власних ефектів клієнта,
 * динамічна дальність прорисовки та обмеження FPS у фоні. При вимкненні все повертається.
 * Початкові значення додатково пишуться у файл і відновлюються навіть після аварійного закриття гри.
 */
public final class PerformanceModule extends Module {
    private final ModeSetting preset = add(new ModeSetting("Preset", "Balanced", "Custom", "Balanced", "Max FPS", "Potato"));

    // Параметри нижче діють лише з пресетом Custom
    private final NumberSetting renderDistance = add(new NumberSetting("Max render distance", 10, 2, 32, 1));
    private final NumberSetting simulationDistance = add(new NumberSetting("Max simulation distance", 8, 5, 32, 1));
    private final BooleanSetting fastGraphics = add(new BooleanSetting("Fast graphics", true));
    private final BooleanSetting noSmoothLighting = add(new BooleanSetting("Disable smooth lighting", true));
    private final BooleanSetting noClouds = add(new BooleanSetting("Disable clouds", true));
    private final ModeSetting particles = add(new ModeSetting("Particles", "Decreased", "Keep", "Decreased", "Minimal"));
    private final BooleanSetting noShadows = add(new BooleanSetting("Disable entity shadows", true));
    private final NumberSetting biomeBlend = add(new NumberSetting("Max biome blend", 1, 0, 7, 1));
    private final NumberSetting entityDistance = add(new NumberSetting("Max entity distance", 1.0, 0.5, 5.0, 0.5));

    private final BooleanSetting disableVsync = add(new BooleanSetting("Disable VSync", false));
    private final BooleanSetting limitUnfocused = add(new BooleanSetting("Limit FPS when unfocused", true));
    private final NumberSetting unfocusedFps = add(new NumberSetting("Unfocused FPS", 15, 10, 60, 5));
    private final BooleanSetting adaptive = add(new BooleanSetting("Adaptive quality", true));
    private final NumberSetting targetFps = add(new NumberSetting("Target FPS", 60, 30, 240, 10));
    private final BooleanSetting dynamicDistance = add(new BooleanSetting("Dynamic render distance", false));
    private final NumberSetting minDistance = add(new NumberSetting("Min render distance", 6, 2, 16, 1));

    private static final class Profile {
        int renderDistance;
        int simulationDistance;
        int biomeBlend;
        boolean fast;
        boolean noAmbientOcclusion;
        boolean noClouds;
        boolean noShadows;
        boolean noVsync;
        String particles;
        double entityDistance;
    }

    private JsonObject original;
    private boolean unfocusedLimited;
    private int fpsBeforeUnfocus;
    private int lowTicks;
    private int highTicks;
    private int cooldown;

    public PerformanceModule() {
        super("Performance", "FPS boost: presets, adaptive quality, dynamic distance (restored on disable)", Category.CLIENT);
    }

    private Path backupFile() {
        return FMLPaths.GAMEDIR.get().resolve("fogoltor").resolve("1.20.1").resolve("performance-backup.json");
    }

    private Profile profile() {
        Profile p = new Profile();
        if (preset.is("Balanced")) {
            fill(p, 12, 10, 2, true, false, true, true, false, "Decreased", 1.0);
        } else if (preset.is("Max FPS")) {
            fill(p, 8, 6, 0, true, true, true, true, true, "Minimal", 0.75);
        } else if (preset.is("Potato")) {
            fill(p, 6, 5, 0, true, true, true, true, true, "Minimal", 0.5);
        } else {
            fill(p, renderDistance.getInt(), simulationDistance.getInt(), biomeBlend.getInt(), fastGraphics.isEnabled(),
                    noSmoothLighting.isEnabled(), noClouds.isEnabled(), noShadows.isEnabled(), false,
                    particles.getValue(), entityDistance.getValue());
        }
        if (disableVsync.isEnabled()) {
            p.noVsync = true;
        }
        return p;
    }

    private static void fill(Profile p, int renderDistance, int simulationDistance, int biomeBlend, boolean fast,
                             boolean noAmbientOcclusion, boolean noClouds, boolean noShadows, boolean noVsync,
                             String particles, double entityDistance) {
        p.renderDistance = renderDistance;
        p.simulationDistance = simulationDistance;
        p.biomeBlend = biomeBlend;
        p.fast = fast;
        p.noAmbientOcclusion = noAmbientOcclusion;
        p.noClouds = noClouds;
        p.noShadows = noShadows;
        p.noVsync = noVsync;
        p.particles = particles;
        p.entityDistance = entityDistance;
    }

    @Override
    public void onClientReady() {
        if (!isEnabled()) {
            JsonObject stale = readBackup();
            if (stale != null) {
                restore(stale);
                deleteBackup();
            }
        }
    }

    @Override
    protected void onEnable() {
        JsonObject saved = readBackup();
        if (saved != null) {
            restore(saved);
            original = saved;
        } else {
            original = capture();
        }
        writeBackup(original);
        apply(profile());
        lowTicks = 0;
        highTicks = 0;
        cooldown = 0;
    }

    @Override
    protected void onDisable() {
        Quality.configure(false, 60);
        if (unfocusedLimited) {
            mc.options.framerateLimit().set(fpsBeforeUnfocus);
            unfocusedLimited = false;
        }
        if (original != null) {
            restore(original);
            original = null;
        }
        deleteBackup();
    }

    @Override
    public void onTick() {
        Options options = mc.options;
        boolean focused = mc.isWindowActive();

        // адаптивна якість працює лише поки вікно активне (у фоні FPS штучно занижений)
        Quality.configure(adaptive.isEnabled() && focused, targetFps.getInt());

        if (limitUnfocused.isEnabled()) {
            if (!focused && !unfocusedLimited) {
                fpsBeforeUnfocus = options.framerateLimit().get();
                options.framerateLimit().set(Math.min(fpsBeforeUnfocus, unfocusedFps.getInt()));
                unfocusedLimited = true;
            } else if (focused && unfocusedLimited) {
                options.framerateLimit().set(fpsBeforeUnfocus);
                unfocusedLimited = false;
            }
        }

        if (dynamicDistance.isEnabled() && focused) {
            adjustDistance(options);
        }
    }

    /** Повільно знижує дальність прорисовки при низькому FPS і повертає її, коли FPS знову високий. */
    private void adjustDistance(Options options) {
        int fps = FpsTracker.get();
        int target = targetFps.getInt();
        if (cooldown > 0) {
            cooldown--;
        }
        if (fps > 0 && fps < target * 0.8F) {
            lowTicks++;
            highTicks = 0;
        } else if (fps > target * 1.4F) {
            highTicks++;
            lowTicks = 0;
        } else {
            lowTicks = 0;
            highTicks = 0;
        }
        int current = options.renderDistance().get();
        if (lowTicks >= 100 && cooldown == 0 && current > minDistance.getInt()) {
            options.renderDistance().set(current - 1);
            cooldown = 300;
            lowTicks = 0;
        } else if (highTicks >= 200 && cooldown == 0) {
            int cap = profile().renderDistance;
            if (original != null) {
                cap = Math.min(cap, original.get("renderDistance").getAsInt());
            }
            if (current < cap) {
                options.renderDistance().set(current + 1);
                cooldown = 300;
                highTicks = 0;
            }
        }
    }

    // ------------------------------------------------------------------ застосування

    private void apply(Profile p) {
        Options o = mc.options;
        o.renderDistance().set(Math.min(o.renderDistance().get(), p.renderDistance));
        o.simulationDistance().set(Math.min(o.simulationDistance().get(), p.simulationDistance));
        if (p.fast) {
            o.graphicsMode().set(GraphicsStatus.FAST);
        }
        if (p.noAmbientOcclusion) {
            o.ambientOcclusion().set(false);
        }
        if (p.noClouds) {
            o.cloudStatus().set(CloudStatus.OFF);
        }
        if (p.particles.equals("Decreased")) {
            o.particles().set(ParticleStatus.DECREASED);
        } else if (p.particles.equals("Minimal")) {
            o.particles().set(ParticleStatus.MINIMAL);
        }
        if (p.noShadows) {
            o.entityShadows().set(false);
        }
        o.biomeBlendRadius().set(Math.min(o.biomeBlendRadius().get(), p.biomeBlend));
        o.entityDistanceScaling().set(Math.min(o.entityDistanceScaling().get(), p.entityDistance));
        if (p.noVsync) {
            o.enableVsync().set(false);
        }
    }

    private JsonObject capture() {
        Options o = mc.options;
        JsonObject json = new JsonObject();
        json.addProperty("renderDistance", o.renderDistance().get());
        json.addProperty("simulationDistance", o.simulationDistance().get());
        json.addProperty("graphics", o.graphicsMode().get().name());
        json.addProperty("ao", o.ambientOcclusion().get());
        json.addProperty("clouds", o.cloudStatus().get().name());
        json.addProperty("particles", o.particles().get().name());
        json.addProperty("shadows", o.entityShadows().get());
        json.addProperty("blend", o.biomeBlendRadius().get());
        json.addProperty("entityScale", o.entityDistanceScaling().get());
        json.addProperty("fps", o.framerateLimit().get());
        json.addProperty("vsync", o.enableVsync().get());
        return json;
    }

    private void restore(JsonObject json) {
        Options o = mc.options;
        try {
            o.renderDistance().set(json.get("renderDistance").getAsInt());
            o.simulationDistance().set(json.get("simulationDistance").getAsInt());
            o.graphicsMode().set(GraphicsStatus.valueOf(json.get("graphics").getAsString()));
            o.ambientOcclusion().set(json.get("ao").getAsBoolean());
            o.cloudStatus().set(CloudStatus.valueOf(json.get("clouds").getAsString()));
            o.particles().set(ParticleStatus.valueOf(json.get("particles").getAsString()));
            o.entityShadows().set(json.get("shadows").getAsBoolean());
            o.biomeBlendRadius().set(json.get("blend").getAsInt());
            o.entityDistanceScaling().set(json.get("entityScale").getAsDouble());
            o.framerateLimit().set(json.get("fps").getAsInt());
            if (json.has("vsync")) {
                o.enableVsync().set(json.get("vsync").getAsBoolean());
            }
        } catch (RuntimeException ex) {
            FogoltorMod.LOGGER.warn("Cannot restore video options: {}", ex.toString());
        }
    }

    // ------------------------------------------------------------------ резервна копія

    private JsonObject readBackup() {
        Path path = backupFile();
        if (!Files.isRegularFile(path)) {
            return null;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException | RuntimeException ex) {
            FogoltorMod.LOGGER.warn("Cannot read performance backup: {}", ex.toString());
            return null;
        }
    }

    private void writeBackup(JsonObject json) {
        Path path = backupFile();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                writer.write(json.toString());
            }
        } catch (IOException ex) {
            FogoltorMod.LOGGER.warn("Cannot write performance backup: {}", ex.toString());
        }
    }

    private void deleteBackup() {
        try {
            Files.deleteIfExists(backupFile());
        } catch (IOException ex) {
            FogoltorMod.LOGGER.warn("Cannot delete performance backup: {}", ex.toString());
        }
    }
}


package com.fogoltor.modules.client;

import com.fogoltor.FogoltorMod;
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
 * Оптимізація FPS через стандартні налаштування відео гри. При вимкненні модуля все повертається.
 * Початкові значення додатково пишуться у файл, щоб відновитися, якщо гру закрили при увімкненому модулі.
 */
public final class PerformanceModule extends Module {
    private final NumberSetting renderDistance = add(new NumberSetting("Max render distance", 10, 2, 32, 1));
    private final NumberSetting simulationDistance = add(new NumberSetting("Max simulation distance", 8, 5, 32, 1));
    private final BooleanSetting fastGraphics = add(new BooleanSetting("Fast graphics", true));
    private final BooleanSetting noSmoothLighting = add(new BooleanSetting("Disable smooth lighting", true));
    private final BooleanSetting noClouds = add(new BooleanSetting("Disable clouds", true));
    private final ModeSetting particles = add(new ModeSetting("Particles", "Decreased", "Keep", "Decreased", "Minimal"));
    private final BooleanSetting noShadows = add(new BooleanSetting("Disable entity shadows", true));
    private final NumberSetting biomeBlend = add(new NumberSetting("Max biome blend", 1, 0, 7, 1));
    private final NumberSetting entityDistance = add(new NumberSetting("Max entity distance", 1.0, 0.5, 5.0, 0.5));
    private final BooleanSetting limitUnfocused = add(new BooleanSetting("Limit FPS when unfocused", true));
    private final NumberSetting unfocusedFps = add(new NumberSetting("Unfocused FPS", 15, 10, 60, 5));

    private JsonObject original;
    private boolean unfocusedLimited;
    private int fpsBeforeUnfocus;

    public PerformanceModule() {
        super("Performance", "Raises FPS by lowering heavy video options (restored on disable)", Category.CLIENT);
    }

    private Path backupFile() {
        return FMLPaths.GAMEDIR.get().resolve("fogoltor").resolve("1.20.1").resolve("performance-backup.json");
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
        apply();
    }

    @Override
    protected void onDisable() {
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
        if (!limitUnfocused.isEnabled()) {
            return;
        }
        Options options = mc.options;
        boolean focused = mc.isWindowActive();
        if (!focused && !unfocusedLimited) {
            fpsBeforeUnfocus = options.framerateLimit().get();
            options.framerateLimit().set(Math.min(fpsBeforeUnfocus, unfocusedFps.getInt()));
            unfocusedLimited = true;
        } else if (focused && unfocusedLimited) {
            options.framerateLimit().set(fpsBeforeUnfocus);
            unfocusedLimited = false;
        }
    }

    // ------------------------------------------------------------------ застосування

    private void apply() {
        Options o = mc.options;
        o.renderDistance().set(Math.min(o.renderDistance().get(), renderDistance.getInt()));
        o.simulationDistance().set(Math.min(o.simulationDistance().get(), simulationDistance.getInt()));

        if (fastGraphics.isEnabled()) {
            o.graphicsMode().set(GraphicsStatus.FAST);
        }
        if (noSmoothLighting.isEnabled()) {
            o.ambientOcclusion().set(false);
        }
        if (noClouds.isEnabled()) {
            o.cloudStatus().set(CloudStatus.OFF);
        }
        if (particles.is("Decreased")) {
            o.particles().set(ParticleStatus.DECREASED);
        } else if (particles.is("Minimal")) {
            o.particles().set(ParticleStatus.MINIMAL);
        }

        if (noShadows.isEnabled()) {
            o.entityShadows().set(false);
        }

        o.biomeBlendRadius().set(Math.min(o.biomeBlendRadius().get(), biomeBlend.getInt()));
        o.entityDistanceScaling().set(Math.min(o.entityDistanceScaling().get(), entityDistance.getValue()));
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

        return json;
    }

    private void restore(JsonObject json) {
        Options o = mc.options;

        try {
            o.renderDistance().set(json.get("renderDistance").getAsInt());
            o.simulationDistance().set(json.get("simulationDistance").getAsInt());
            o.graphicsMode().set(GraphicsStatus.valueOf(json.get("graphics").getAsString()));

            String aoValue = json.get("ao").getAsString();
            o.ambientOcclusion().set(
                    !"OFF".equalsIgnoreCase(aoValue)
                            && !"false".equalsIgnoreCase(aoValue)
            );

            o.cloudStatus().set(CloudStatus.valueOf(json.get("clouds").getAsString()));
            o.particles().set(ParticleStatus.valueOf(json.get("particles").getAsString()));
            o.entityShadows().set(json.get("shadows").getAsBoolean());
            o.biomeBlendRadius().set(json.get("blend").getAsInt());
            o.entityDistanceScaling().set(json.get("entityScale").getAsDouble());
            o.framerateLimit().set(json.get("fps").getAsInt());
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

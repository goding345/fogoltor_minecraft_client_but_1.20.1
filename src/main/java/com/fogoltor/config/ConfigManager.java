package com.fogoltor.config;

import com.fogoltor.FogoltorMod;
import com.fogoltor.core.Fogoltor;
import com.fogoltor.module.Module;
import com.fogoltor.module.ModuleManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Конфіги лежать у <gamedir>/fogoltor/1.20.1/configs/*.json (окремо від версії 1.8.9). */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String EXTENSION = ".json";

    private final Path dir;

    public ConfigManager(Path gameDir) {
        this.dir = gameDir.resolve("fogoltor").resolve("1.20.1").resolve("configs");
        try {
            Files.createDirectories(dir);
        } catch (IOException ex) {
            FogoltorMod.LOGGER.warn("Cannot create config directory {}: {}", dir, ex.toString());
        }
    }

    public static String sanitize(String name) {
        return name == null ? "" : name.replaceAll("[^A-Za-z0-9_-]", "");
    }

    private Path file(String name) {
        return dir.resolve(sanitize(name) + EXTENSION);
    }

    public boolean save(String name, ModuleManager modules) {
        if (sanitize(name).isEmpty()) {
            return false;
        }
        JsonObject root = new JsonObject();
        root.addProperty("client", Fogoltor.NAME);
        root.addProperty("version", Fogoltor.VERSION);
        JsonObject moduleObject = new JsonObject();
        for (Module module : modules.getAll()) {
            moduleObject.add(module.getName(), module.toJson());
        }
        root.add("modules", moduleObject);
        try (Writer writer = Files.newBufferedWriter(file(name), StandardCharsets.UTF_8)) {
            GSON.toJson(root, writer);
            return true;
        } catch (IOException | RuntimeException ex) {
            FogoltorMod.LOGGER.warn("Cannot save config {}: {}", name, ex.toString());
            return false;
        }
    }

    public boolean load(String name, ModuleManager modules) {
        Path path = file(name);
        if (!Files.isRegularFile(path)) {
            return false;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (!element.isJsonObject() || !element.getAsJsonObject().has("modules")) {
                return false;
            }
            JsonObject moduleObject = element.getAsJsonObject().getAsJsonObject("modules");
            for (Module module : modules.getAll()) {
                if (moduleObject.has(module.getName()) && moduleObject.get(module.getName()).isJsonObject()) {
                    module.fromJson(moduleObject.getAsJsonObject(module.getName()));
                }
            }
            return true;
        } catch (IOException | RuntimeException ex) {
            FogoltorMod.LOGGER.warn("Cannot load config {}: {}", name, ex.toString());
            return false;
        }
    }

    public boolean delete(String name) {
        try {
            return Files.deleteIfExists(file(name));
        } catch (IOException ex) {
            FogoltorMod.LOGGER.warn("Cannot delete config {}: {}", name, ex.toString());
            return false;
        }
    }

    public List<String> list() {
        List<String> names = new ArrayList<>();
        try (Stream<Path> stream = Files.list(dir)) {
            stream.map(path -> path.getFileName().toString())
                    .filter(fileName -> fileName.endsWith(EXTENSION))
                    .forEach(fileName -> names.add(fileName.substring(0, fileName.length() - EXTENSION.length())));
        } catch (IOException ex) {
            FogoltorMod.LOGGER.warn("Cannot list configs: {}", ex.toString());
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }
}

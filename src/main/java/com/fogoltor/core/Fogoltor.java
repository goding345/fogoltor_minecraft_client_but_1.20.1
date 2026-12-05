package com.fogoltor.core;

import com.fogoltor.FogoltorMod;
import com.fogoltor.config.ConfigManager;
import com.fogoltor.event.ClientEvents;
import com.fogoltor.gui.ClickGuiScreen;
import com.fogoltor.module.Module;
import com.fogoltor.module.ModuleManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.loading.FMLPaths;

/** Центральна точка клієнта. */
public final class Fogoltor {
    public static final String NAME = "fogoltor";
    public static final String VERSION = "1.0.0";
    public static final String DEFAULT_CONFIG = "default";

    private static final Fogoltor INSTANCE = new Fogoltor();

    private final ModuleManager modules = new ModuleManager();
    private ConfigManager configs;
    private ClickGuiScreen clickGui;
    private boolean initialized;

    private Fogoltor() {
    }

    public static Fogoltor getInstance() {
        return INSTANCE;
    }

    public void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        modules.registerDefaults();
        configs = new ConfigManager(FMLPaths.GAMEDIR.get());
        configs.load(DEFAULT_CONFIG, modules);
        for (Module module : modules.getAll()) {
            module.onClientReady();
        }
        MinecraftForge.EVENT_BUS.register(new ClientEvents(modules));

        Runtime.getRuntime().addShutdownHook(new Thread(
                () -> configs.save(DEFAULT_CONFIG, modules), "fogoltor-config-save"));

        FogoltorMod.LOGGER.info("{} {} loaded: {} modules", NAME, VERSION, modules.getAll().size());
    }

    public void openGui() {
        if (clickGui == null) {
            clickGui = new ClickGuiScreen();
        }
        clickGui.open();
    }

    public ModuleManager getModules() {
        return modules;
    }

    public ConfigManager getConfigs() {
        return configs;
    }
}

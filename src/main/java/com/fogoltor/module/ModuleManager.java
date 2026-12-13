package com.fogoltor.module;

import com.fogoltor.modules.client.ChatTimestampsModule;
import com.fogoltor.modules.client.InterfaceModule;
import com.fogoltor.modules.client.PerformanceModule;
import com.fogoltor.modules.hud.ArmorHudModule;
import com.fogoltor.modules.hud.ClockModule;
import com.fogoltor.modules.hud.CoordinatesModule;
import com.fogoltor.modules.hud.CpsModule;
import com.fogoltor.modules.hud.FpsModule;
import com.fogoltor.modules.hud.HealthBarModule;
import com.fogoltor.modules.hud.HudModule;
import com.fogoltor.modules.hud.ItemCounterModule;
import com.fogoltor.modules.hud.KeystrokesModule;
import com.fogoltor.modules.hud.PingModule;
import com.fogoltor.modules.hud.PotionHudModule;
import com.fogoltor.modules.hud.SpeedModule;
import com.fogoltor.modules.visuals.AuraModule;
import com.fogoltor.modules.visuals.BlockOutlineModule;
import com.fogoltor.modules.visuals.CompanionsModule;
import com.fogoltor.modules.visuals.CrosshairModule;
import com.fogoltor.modules.visuals.DamageFlashModule;
import com.fogoltor.modules.visuals.KillEffectsModule;
import com.fogoltor.modules.visuals.ViewModelModule;
import com.fogoltor.modules.visuals.VignetteModule;
import com.fogoltor.modules.visuals.ZoomModule;
import com.fogoltor.modules.world.FastPlaceModule;
import com.fogoltor.modules.world.FogColorModule;
import com.fogoltor.modules.world.TimeChangerModule;
import com.fogoltor.modules.world.WeatherChangerModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final Map<Class<? extends Module>, Module> byClass = new HashMap<>();
    private final Map<Category, List<Module>> byCategory = new EnumMap<>(Category.class);
    private Module[] active = new Module[0];
    private int activeVersion = -1;

    public ModuleManager() {
        for (Category category : Category.values()) {
            byCategory.put(category, new ArrayList<>());
        }
    }

    /** Єдине місце реєстрації модулів: новий модуль = один рядок. */
    public void registerDefaults() {
        // HUD
        register(new HudModule());
        register(new FpsModule());
        register(new PingModule());
        register(new CoordinatesModule());
        register(new SpeedModule());
        register(new ClockModule());
        register(new CpsModule());
        register(new KeystrokesModule());
        register(new ArmorHudModule());
        register(new PotionHudModule());
        register(new ItemCounterModule());
        register(new HealthBarModule());
        // Visuals
        register(new ZoomModule());
        register(new CrosshairModule());
        register(new ViewModelModule());
        register(new BlockOutlineModule());
        register(new VignetteModule());
        register(new KillEffectsModule());
        register(new CompanionsModule());
        register(new AuraModule());
        register(new DamageFlashModule());
        // World
        register(new TimeChangerModule());
        register(new WeatherChangerModule());
        register(new FogColorModule());
        register(new FastPlaceModule());
        // Client
        register(new InterfaceModule());
        register(new ChatTimestampsModule());
        register(new PerformanceModule());
    }

    public void register(Module module) {
        modules.add(module);
        byClass.put(module.getClass(), module);
        byCategory.get(module.getCategory()).add(module);
    }

    /** Кешований масив увімкнених модулів (перебудовується лише при зміні стану). */
    public Module[] active() {
        if (activeVersion != Module.getStateVersion()) {
            List<Module> list = new ArrayList<>();
            for (Module module : modules) {
                if (module.isEnabled()) {
                    list.add(module);
                }
            }
            active = list.toArray(new Module[0]);
            activeVersion = Module.getStateVersion();
        }
        return active;
    }

    public List<Module> getAll() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> getByCategory(Category category) {
        return Collections.unmodifiableList(byCategory.get(category));
    }

    public <T extends Module> T get(Class<T> type) {
        return type.cast(byClass.get(type));
    }
}

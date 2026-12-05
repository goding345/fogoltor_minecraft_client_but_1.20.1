package com.fogoltor.modules.world;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.ModeSetting;

/** Змінює погоду лише візуально на вашому клієнті. */
public final class WeatherChangerModule extends Module {
    private final ModeSetting weather = add(new ModeSetting("Weather", "Clear", "Clear", "Rain", "Storm"));

    public WeatherChangerModule() {
        super("Weather Changer", "Client-side weather", Category.WORLD);
    }

    @Override
    public void onTick() {
        boolean rain = !weather.is("Clear");
        mc.level.setRainLevel(rain ? 1.0F : 0.0F);
        mc.level.setThunderLevel(weather.is("Storm") ? 1.0F : 0.0F);
    }
}

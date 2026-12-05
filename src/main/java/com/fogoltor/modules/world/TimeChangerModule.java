package com.fogoltor.modules.world;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.ModeSetting;
import com.fogoltor.setting.NumberSetting;

/** Змінює час доби лише візуально на вашому клієнті. */
public final class TimeChangerModule extends Module {
    private final ModeSetting time = add(new ModeSetting("Time", "Sunset", "Sunrise", "Day", "Noon", "Sunset", "Night", "Midnight", "Cycle"));
    private final NumberSetting cycleSpeed = add(new NumberSetting("Cycle speed", 8, 1, 40, 1));

    public TimeChangerModule() {
        super("Time Changer", "Client-side time of day", Category.WORLD);
    }

    @Override
    public void onTick() {
        long value;
        if (time.is("Sunrise")) {
            value = 23000L;
        } else if (time.is("Day")) {
            value = 1000L;
        } else if (time.is("Noon")) {
            value = 6000L;
        } else if (time.is("Sunset")) {
            value = 12500L;
        } else if (time.is("Night")) {
            value = 14500L;
        } else if (time.is("Midnight")) {
            value = 18000L;
        } else {
            value = (mc.level.getGameTime() * cycleSpeed.getInt()) % 24000L;
        }
        mc.level.setDayTime(value);
    }
}

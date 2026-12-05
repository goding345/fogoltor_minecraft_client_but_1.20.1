package com.fogoltor.modules.hud;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class ClockModule extends Module {
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final BooleanSetting seconds = add(new BooleanSetting("Seconds", false));

    public ClockModule() {
        super("Clock", "Shows your real-world time", Category.HUD);
    }

    @Override
    public boolean showInList() {
        return false;
    }

    @Override
    public String getHudText() {
        return "Time: " + LocalTime.now().format(seconds.isEnabled() ? LONG : SHORT);
    }
}

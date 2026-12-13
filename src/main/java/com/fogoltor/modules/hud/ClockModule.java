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
    private long lastKey = -1L;
    private boolean lastSeconds;
    private String text;

    public ClockModule() {
        super("Clock", "Shows your real-world time", Category.HUD);
    }

    @Override
    public boolean showInList() {
        return false;
    }

    /** Рядок перебудовується лише коли змінилась секунда (або хвилина). */
    @Override
    public String getHudText() {
        boolean withSeconds = seconds.isEnabled();
        long key = System.currentTimeMillis() / (withSeconds ? 1000L : 60000L);
        if (text == null || key != lastKey || withSeconds != lastSeconds) {
            lastKey = key;
            lastSeconds = withSeconds;
            text = "Time: " + LocalTime.now().format(withSeconds ? LONG : SHORT);
        }
        return text;
    }
}

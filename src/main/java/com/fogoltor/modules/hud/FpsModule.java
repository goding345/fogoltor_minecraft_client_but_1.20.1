package com.fogoltor.modules.hud;

import com.fogoltor.core.FpsTracker;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;

public final class FpsModule extends Module {
    private int last = -1;
    private String text = "FPS: 0";

    public FpsModule() {
        super("FPS", "Shows frames per second", Category.HUD);
        enableByDefault();
    }

    @Override
    public boolean showInList() {
        return false;
    }

    /** Новий рядок створюється лише коли змінилось значення FPS (раз на секунду). */
    @Override
    public String getHudText() {
        int fps = FpsTracker.get();
        if (fps != last) {
            last = fps;
            text = "FPS: " + fps;
        }
        return text;
    }
}

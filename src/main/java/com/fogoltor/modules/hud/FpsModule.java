package com.fogoltor.modules.hud;

import com.fogoltor.core.FpsTracker;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;

public final class FpsModule extends Module {
    public FpsModule() {
        super("FPS", "Shows frames per second", Category.HUD);
        enableByDefault();
    }

    @Override
    public boolean showInList() {
        return false;
    }

    @Override
    public String getHudText() {
        return "FPS: " + FpsTracker.get();
    }
}

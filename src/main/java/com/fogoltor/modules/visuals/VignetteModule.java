package com.fogoltor.modules.visuals;

import com.fogoltor.gui.Draw;
import com.fogoltor.gui.Theme;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ColorSetting;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;

/** Кольорова м'яка рамка по краях екрана. */
public final class VignetteModule extends Module {
    private final ColorSetting color = add(new ColorSetting("Color", 0.603F, 0.76F, 0.96F));
    private final BooleanSetting rainbow = add(new BooleanSetting("Rainbow", false));
    private final NumberSetting intensity = add(new NumberSetting("Intensity", 45, 10, 90, 5));
    private final NumberSetting size = add(new NumberSetting("Size", 60, 20, 140, 5));

    public VignetteModule() {
        super("Vignette", "Soft colored glow around the screen edges", Category.VISUALS);
    }

    @Override
    public void onRenderHud(GuiGraphics g, int width, int height) {
        int rgb = rainbow.isEnabled() ? Theme.rainbow(0.0F) : color.getRgb();
        Draw.edgeGlow(g, width, height, rgb, intensity.getFloat() / 100.0F, size.getInt());
    }
}

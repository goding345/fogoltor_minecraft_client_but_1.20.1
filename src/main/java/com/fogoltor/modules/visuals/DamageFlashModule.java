package com.fogoltor.modules.visuals;

import com.fogoltor.gui.Draw;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.ColorSetting;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;

/** Червоне світіння по краях екрана, коли ви отримуєте шкоду. */
public final class DamageFlashModule extends Module {
    private final ColorSetting color = add(new ColorSetting("Color", 0.0F, 0.78F, 0.9F));
    private final NumberSetting intensity = add(new NumberSetting("Intensity", 60, 10, 100, 5));

    public DamageFlashModule() {
        super("Damage Flash", "Edge glow when you take damage", Category.VISUALS);
    }

    @Override
    public void onRenderHud(GuiGraphics g, int width, int height) {
        int hurt = mc.player.hurtTime;
        if (hurt <= 0) {
            return;
        }
        float t = Math.min(1.0F, hurt / 10.0F);
        Draw.edgeGlow(g, width, height, color.getRgb(), intensity.getFloat() / 100.0F * t, 80);
    }
}

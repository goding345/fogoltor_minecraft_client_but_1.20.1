package com.fogoltor.modules.world;

import com.fogoltor.gui.Theme;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ColorSetting;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.client.event.ViewportEvent;

/** Змінює колір туману/горизонту (не діє під водою та в лаві). */
public final class FogColorModule extends Module {
    private final ColorSetting color = add(new ColorSetting("Color", 0.75F, 0.55F, 0.9F));
    private final BooleanSetting rainbow = add(new BooleanSetting("Rainbow", false));
    private final NumberSetting strength = add(new NumberSetting("Strength", 70, 10, 100, 5));

    public FogColorModule() {
        super("Fog Color", "Custom color of the horizon fog", Category.WORLD);
    }

    @Override
    public void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (event.getCamera().getFluidInCamera() != FogType.NONE) {
            return;
        }
        int rgb = rainbow.isEnabled() ? Theme.rainbow(0.0F) : color.getRgb();
        float k = strength.getFloat() / 100.0F;
        event.setRed(event.getRed() + (((rgb >> 16) & 255) / 255.0F - event.getRed()) * k);
        event.setGreen(event.getGreen() + (((rgb >> 8) & 255) / 255.0F - event.getGreen()) * k);
        event.setBlue(event.getBlue() + ((rgb & 255) / 255.0F - event.getBlue()) * k);
    }
}

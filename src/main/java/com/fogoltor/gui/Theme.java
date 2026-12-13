package com.fogoltor.gui;

import com.fogoltor.core.Fogoltor;
import com.fogoltor.modules.client.InterfaceModule;
import net.minecraft.util.Mth;

/** Палітра: чорний, темно-сірий, синій акцент (змінюється в модулі Interface). */
public final class Theme {
    public static final int BG = 0x111215;
    public static final int SIDEBAR = 0x0B0C0E;
    public static final int ROW = 0x1B1D22;
    public static final int HOVER = 0x262930;
    public static final int OFF = 0x383B43;
    public static final int TEXT = 0xE6E8EB;
    public static final int MUTED = 0x8A8F99;
    public static final int DANGER = 0xE5534B;

    /** Множник прозорості для анімації появи вікна. */
    public static float alphaMul = 1.0F;

    private Theme() {
    }

    private static InterfaceModule cachedUi;

    private static InterfaceModule ui() {
        if (cachedUi == null) {
            cachedUi = Fogoltor.getInstance().getModules().get(InterfaceModule.class);
        }
        return cachedUi;
    }

    /** ARGB з RGB та прозорістю 0..1 (з урахуванням alphaMul). */
    public static int col(int rgb, float alpha) {
        int a = Math.round(Mth.clamp(alpha * alphaMul, 0.0F, 1.0F) * 255.0F);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    public static int mix(int rgbA, int rgbB, float t) {
        float k = Mth.clamp(t, 0.0F, 1.0F);
        int r = Math.round(((rgbA >> 16) & 255) * (1 - k) + ((rgbB >> 16) & 255) * k);
        int g = Math.round(((rgbA >> 8) & 255) * (1 - k) + ((rgbB >> 8) & 255) * k);
        int b = Math.round((rgbA & 255) * (1 - k) + (rgbB & 255) * k);
        return (r << 16) | (g << 8) | b;
    }

    public static int rainbow(float offset) {
        float hue = ((System.currentTimeMillis() % 6000L) / 6000.0F + offset) % 1.0F;
        if (hue < 0) {
            hue += 1.0F;
        }
        return Mth.hsvToRgb(hue, 0.65F, 1.0F) & 0xFFFFFF;
    }

    public static int accent() {
        InterfaceModule ui = ui();
        return ui.rainbowAccent.isEnabled() ? rainbow(0.0F) : ui.accent.getRgb();
    }

    public static int radius() {
        return ui().rounding.getInt();
    }

    public static float opacity() {
        return ui().opacity.getFloat() / 100.0F;
    }

    public static boolean animations() {
        return ui().animations.isEnabled();
    }

    public static boolean dim() {
        return ui().dimBackground.isEnabled();
    }
}

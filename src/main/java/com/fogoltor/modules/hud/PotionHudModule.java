package com.fogoltor.modules.hud;

import com.fogoltor.gui.Draw;
import com.fogoltor.gui.Theme;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;

/** Активні ефекти зіллів із таймером. */
public final class PotionHudModule extends Module {
    private final NumberSetting posX = add(new NumberSetting("X position %", 2, 0, 90, 1));
    private final NumberSetting posY = add(new NumberSetting("Y position %", 25, 0, 90, 1));

    public PotionHudModule() {
        super("Potion HUD", "Shows active potion effects with timers", Category.HUD);
    }

    @Override
    public void onRenderHud(GuiGraphics g, int width, int height) {
        int x = width * posX.getInt() / 100;
        int y = height * posY.getInt() / 100;
        for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            String name = effect.getEffect().getDisplayName().getString();
            if (effect.getAmplifier() > 0) {
                name += " " + (effect.getAmplifier() + 1);
            }
            String time = formatDuration(effect.getDuration());
            int w = Draw.width(name) + Draw.width(time) + 28;
            Draw.hudRound(g, x, y, w, 16, 4, Theme.col(0x000000, 0.5F));
            Draw.hudRound(g, x + 5, y + 5, 6, 6, 3, Theme.col(effect.getEffect().getColor(), 1.0F));
            Draw.textShadow(g, name, x + 16, y + 4, Theme.col(Theme.TEXT, 1.0F));
            Draw.textShadow(g, time, x + w - Draw.width(time) - 6, y + 4, Theme.col(Theme.MUTED, 1.0F));
            y += 19;
        }
    }

    private static String formatDuration(int ticks) {
        if (ticks < 0) {
            return "inf";
        }
        int seconds = ticks / 20;
        int rest = seconds % 60;
        return (seconds / 60) + ":" + (rest < 10 ? "0" : "") + rest;
    }
}

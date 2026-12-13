package com.fogoltor.modules.hud;

import com.fogoltor.gui.Draw;
import com.fogoltor.gui.Theme;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/** Смужка здоров'я з плавною зміною кольору та числом (текст перебудовується лише при зміні значення). */
public final class HealthBarModule extends Module {
    private final NumberSetting posX = add(new NumberSetting("X position %", 50, 0, 95, 1));
    private final NumberSetting posY = add(new NumberSetting("Y position %", 86, 0, 95, 1));
    private final NumberSetting barWidth = add(new NumberSetting("Width", 110, 60, 200, 5));

    private float shown = -1.0F;
    private int lastTenths = -1;
    private String text = "";

    public HealthBarModule() {
        super("Health Bar", "Smooth health bar", Category.HUD);
    }

    @Override
    public void onRenderHud(GuiGraphics g, int width, int height) {
        float max = Math.max(1.0F, mc.player.getMaxHealth());
        float health = Mth.clamp(mc.player.getHealth(), 0.0F, max);
        shown = shown < 0.0F ? health : shown + (health - shown) * 0.2F;

        int tenths = Math.round(health * 10.0F);
        if (tenths != lastTenths) {
            lastTenths = tenths;
            text = (tenths / 10) + "." + (tenths % 10);
        }

        int w = barWidth.getInt();
        int x = (width - w) * posX.getInt() / 100;
        int y = height * posY.getInt() / 100;
        float ratio = shown / max;
        int rgb = Theme.mix(Theme.DANGER, 0x4ADE80, Mth.clamp((ratio - 0.2F) / 0.5F, 0.0F, 1.0F));

        Draw.hudRound(g, x - 2, y - 2, w + 4, 16, 5, Theme.col(0x000000, 0.55F));
        Draw.hudRound(g, x, y, w, 12, 4, Theme.col(Theme.OFF, 0.9F));
        int fill = Math.round(w * ratio);
        if (fill > 0) {
            Draw.hudRound(g, x, y, Math.max(fill, 4), 12, 4, Theme.col(rgb, 1.0F));
        }
        float absorption = mc.player.getAbsorptionAmount();
        if (absorption > 0.0F) {
            Draw.hudRound(g, x, y + 9, Math.min(w, Math.round(w * absorption / max)), 3, 1, Theme.col(0xFACC15, 1.0F));
        }
        Draw.centered(g, text, x + w / 2, y + 2, Theme.col(0xFFFFFF, 1.0F));
    }
}

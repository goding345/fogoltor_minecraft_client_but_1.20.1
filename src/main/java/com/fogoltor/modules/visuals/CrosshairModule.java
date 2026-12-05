package com.fogoltor.modules.visuals;

import com.fogoltor.gui.Draw;
import com.fogoltor.gui.Theme;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ColorSetting;
import com.fogoltor.setting.ModeSetting;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

import java.util.ArrayList;
import java.util.List;

/** Власний приціл замість ванільного (лише візуально). */
public final class CrosshairModule extends Module {
    private final ModeSetting style = add(new ModeSetting("Style", "Cross", "Cross", "Solid", "Dot", "Ring"));
    private final ColorSetting color = add(new ColorSetting("Color", 0.0F, 0.0F, 1.0F));
    private final BooleanSetting rainbow = add(new BooleanSetting("Rainbow", false));
    private final NumberSetting size = add(new NumberSetting("Size", 5, 1, 15, 1));
    private final NumberSetting gap = add(new NumberSetting("Gap", 2, 0, 10, 1));
    private final NumberSetting thickness = add(new NumberSetting("Thickness", 1, 1, 4, 1));
    private final BooleanSetting dynamic = add(new BooleanSetting("Dynamic gap", true));
    private final BooleanSetting outline = add(new BooleanSetting("Outline", true));

    public CrosshairModule() {
        super("Crosshair", "Custom crosshair: style, size, color", Category.VISUALS);
    }

    private boolean firstPerson() {
        return mc.options.getCameraType().isFirstPerson();
    }

    @Override
    public void onOverlayPre(RenderGuiOverlayEvent.Pre event) {
        if (VanillaGuiOverlay.CROSSHAIR.id().equals(event.getOverlay().id()) && firstPerson()) {
            event.setCanceled(true);
        }
    }

    @Override
    public void onRenderHud(GuiGraphics g, int width, int height) {
        if (mc.screen != null || !firstPerson()) {
            return;
        }
        int cx = width / 2;
        int cy = height / 2;
        int t = thickness.getInt();
        int a = t / 2;
        int b = t - a;
        int s = size.getInt();
        int gp = style.is("Solid") ? 0 : gap.getInt();
        if (dynamic.isEnabled() && !style.is("Solid")) {
            gp += (int) Math.min(6.0, mc.player.getDeltaMovement().horizontalDistance() * 20.0);
        }

        List<int[]> rects = new ArrayList<>();
        if (style.is("Dot")) {
            int d = Math.max(2, t + 1);
            rects.add(new int[]{cx - d / 2, cy - d / 2, cx - d / 2 + d, cy - d / 2 + d});
        } else if (style.is("Ring")) {
            int radius = s + 2;
            for (int i = 0; i < 32; i++) {
                double angle = i * Math.PI * 2.0 / 32.0;
                int px = cx + (int) Math.round(Math.cos(angle) * radius);
                int py = cy + (int) Math.round(Math.sin(angle) * radius);
                rects.add(new int[]{px - a, py - a, px + b, py + b});
            }
        } else {
            rects.add(new int[]{cx - gp - s, cy - a, cx - gp, cy + b});
            rects.add(new int[]{cx + gp, cy - a, cx + gp + s, cy + b});
            rects.add(new int[]{cx - a, cy - gp - s, cx + b, cy - gp});
            rects.add(new int[]{cx - a, cy + gp, cx + b, cy + gp + s});
        }

        if (outline.isEnabled()) {
            int dark = Theme.col(0x000000, 0.9F);
            for (int[] r : rects) {
                Draw.rect(g, r[0] - 1, r[1] - 1, r[2] - r[0] + 2, r[3] - r[1] + 2, dark);
            }
        }
        int argb = Theme.col(rainbow.isEnabled() ? Theme.rainbow(0.0F) : color.getRgb(), 1.0F);
        for (int[] r : rects) {
            Draw.rect(g, r[0], r[1], r[2] - r[0], r[3] - r[1], argb);
        }
    }
}

package com.fogoltor.modules.hud;

import com.fogoltor.core.Fogoltor;
import com.fogoltor.gui.Draw;
import com.fogoltor.gui.Theme;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ModeSetting;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Основний HUD: назва клієнта, інформаційні рядки модулів і список активних модулів. */
public final class HudModule extends Module {
    private final BooleanSetting watermark = add(new BooleanSetting("Watermark", true));
    private final BooleanSetting info = add(new BooleanSetting("Info lines", true));
    private final BooleanSetting list = add(new BooleanSetting("Module list", true));
    private final ModeSetting listSide = add(new ModeSetting("List side", "Right", "Right", "Left"));
    private final BooleanSetting rainbow = add(new BooleanSetting("Rainbow list", false));
    private final BooleanSetting background = add(new BooleanSetting("Background", true));
    private final BooleanSetting bars = add(new BooleanSetting("Accent bar", true));

    public HudModule() {
        super("HUD", "Client name, info lines and active module list", Category.HUD);
        enableByDefault();
    }

    @Override
    public boolean showInList() {
        return false;
    }

    @Override
    public void onRenderHud(GuiGraphics g, int width, int height) {
        if (mc.options.renderDebug) {
            return;
        }
        int lineHeight = mc.font.lineHeight + 6;
        int y = 8;

        if (watermark.isEnabled()) {
            entry(g, Fogoltor.NAME, 9, y, Theme.accent(), false);
            y += lineHeight;
        }
        if (info.isEnabled()) {
            for (Module module : Fogoltor.getInstance().getModules().getAll()) {
                if (!module.isEnabled()) {
                    continue;
                }
                String text = module.getHudText();
                if (text != null) {
                    entry(g, text, 9, y, Theme.TEXT, false);
                    y += lineHeight;
                }
            }
        }

        if (list.isEnabled()) {
            List<String> names = new ArrayList<>();
            for (Module module : Fogoltor.getInstance().getModules().getAll()) {
                if (module.isEnabled() && module.showInList()) {
                    names.add(module.getName());
                }
            }
            names.sort((a, b) -> Draw.width(b) - Draw.width(a));
            boolean right = listSide.is("Right");
            int listY = right ? 8 : y + 4;
            int index = 0;
            for (String name : names) {
                int x = right ? width - Draw.width(name) - 10 : 9;
                int color = rainbow.isEnabled() ? Theme.rainbow(index * 0.06F) : Theme.accent();
                entry(g, name, x, listY, color, right);
                listY += lineHeight;
                index++;
            }
        }
    }

    private void entry(GuiGraphics g, String text, int x, int y, int rgb, boolean barRight) {
        int textWidth = Draw.width(text);
        int h = mc.font.lineHeight + 4;
        if (background.isEnabled()) {
            Draw.round(g, x - 4, y - 2, textWidth + 8, h, 3, Theme.col(0x000000, 0.5F));
        }
        if (bars.isEnabled()) {
            int barX = barRight ? x + textWidth + 4 : x - 7;
            Draw.round(g, barX, y - 2, 2, h, 1, Theme.col(rgb, 1.0F));
        }
        Draw.textShadow(g, text, x, y, Theme.col(rgb, 1.0F));
    }
}

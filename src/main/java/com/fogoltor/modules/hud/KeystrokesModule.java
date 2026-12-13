package com.fogoltor.modules.hud;

import com.fogoltor.gui.Draw;
import com.fogoltor.gui.Theme;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;

/** WASD, пробіл і кнопки миші. */
public final class KeystrokesModule extends Module {
    private static final int KEY = 22;
    private static final int GAP = 3;

    private final NumberSetting posX = add(new NumberSetting("X position %", 2, 0, 95, 1));
    private final NumberSetting posY = add(new NumberSetting("Y position %", 55, 0, 85, 1));

    public KeystrokesModule() {
        super("Keystrokes", "Shows WASD, space and mouse buttons", Category.HUD);
    }

    @Override
    public void onRenderHud(GuiGraphics g, int width, int height) {
        int x = width * posX.getInt() / 100;
        int y = height * posY.getInt() / 100;
        int step = KEY + GAP;
        int total = KEY * 3 + GAP * 2;
        int half = (total - GAP) / 2;

        key(g, "W", x + step, y, KEY, KEY, mc.options.keyUp.isDown());
        key(g, "A", x, y + step, KEY, KEY, mc.options.keyLeft.isDown());
        key(g, "S", x + step, y + step, KEY, KEY, mc.options.keyDown.isDown());
        key(g, "D", x + step * 2, y + step, KEY, KEY, mc.options.keyRight.isDown());
        key(g, "LMB", x, y + step * 2, half, KEY, mc.mouseHandler.isLeftPressed());
        key(g, "RMB", x + half + GAP, y + step * 2, half, KEY, mc.mouseHandler.isRightPressed());
        key(g, "SPACE", x, y + step * 3, total, 14, mc.options.keyJump.isDown());
    }

    private void key(GuiGraphics g, String label, int x, int y, int w, int h, boolean down) {
        int fill = down ? Theme.accent() : 0x000000;
        Draw.hudRound(g, x, y, w, h, 4, Theme.col(fill, down ? 0.95F : 0.5F));
        int textColor = down ? Theme.col(0x0B0C0E, 1.0F) : Theme.col(Theme.TEXT, 1.0F);
        Draw.centered(g, label, x + w / 2, y + (h - mc.font.lineHeight) / 2 + 1, textColor);
    }
}

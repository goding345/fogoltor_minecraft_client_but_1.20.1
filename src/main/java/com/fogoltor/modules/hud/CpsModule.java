package com.fogoltor.modules.hud;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayDeque;
import java.util.Deque;

/** Показує, скільки разів за секунду ви натискаєте кнопки миші (лише відображення). */
public final class CpsModule extends Module {
    private final BooleanSetting showRight = add(new BooleanSetting("Show right button", true));
    private final Deque<Long> left = new ArrayDeque<>();
    private final Deque<Long> right = new ArrayDeque<>();
    private boolean wasLeft;
    private boolean wasRight;

    public CpsModule() {
        super("CPS", "Shows your clicks per second", Category.HUD);
    }

    @Override
    public boolean showInList() {
        return false;
    }

    @Override
    public void onRenderHud(GuiGraphics g, int width, int height) {
        boolean isLeft = mc.screen == null && mc.mouseHandler.isLeftPressed();
        boolean isRight = mc.screen == null && mc.mouseHandler.isRightPressed();
        long now = System.currentTimeMillis();
        if (isLeft && !wasLeft) {
            left.addLast(now);
        }
        if (isRight && !wasRight) {
            right.addLast(now);
        }
        wasLeft = isLeft;
        wasRight = isRight;
    }

    private static int count(Deque<Long> clicks) {
        long limit = System.currentTimeMillis() - 1000L;
        while (!clicks.isEmpty() && clicks.peekFirst() < limit) {
            clicks.pollFirst();
        }
        return clicks.size();
    }

    @Override
    protected void onDisable() {
        left.clear();
        right.clear();
    }

    @Override
    public String getHudText() {
        String text = "CPS: " + count(left);
        return showRight.isEnabled() ? text + " | " + count(right) : text;
    }
}

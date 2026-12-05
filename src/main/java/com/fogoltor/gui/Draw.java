package com.fogoltor.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Прості примітиви: заокруглені прямокутники, текст, градієнтні смуги. */
public final class Draw {
    private Draw() {
    }

    /** Колір смуги в точці t (0..1). */
    public interface ColorAt {
        int at(float t);
    }

    public static void rect(GuiGraphics g, int x, int y, int w, int h, int argb) {
        g.fill(x, y, x + w, y + h, argb);
    }

    public static void round(GuiGraphics g, int x, int y, int w, int h, int radius, int argb) {
        int r = Math.min(radius, Math.min(w, h) / 2);
        if (r <= 0) {
            rect(g, x, y, w, h, argb);
            return;
        }
        g.fill(x, y + r, x + w, y + h - r, argb);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, argb);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, argb);
        }
    }

    public static int width(String text) {
        return Minecraft.getInstance().font.width(text);
    }

    public static void text(GuiGraphics g, String text, int x, int y, int argb) {
        g.drawString(Minecraft.getInstance().font, text, x, y, argb, false);
    }

    public static void textShadow(GuiGraphics g, String text, int x, int y, int argb) {
        g.drawString(Minecraft.getInstance().font, text, x, y, argb, true);
    }

    public static void centered(GuiGraphics g, String text, int centerX, int y, int argb) {
        text(g, text, centerX - width(text) / 2, y, argb);
    }

    /** Горизонтальна смуга з кольоровою функцією (кроком у 2 пікселі). */
    public static void bar(GuiGraphics g, int x, int y, int w, int h, ColorAt colors) {
        for (int i = 0; i < w; i += 2) {
            int step = Math.min(2, w - i);
            int rgb = colors.at((i + step / 2.0F) / w);
            g.fill(x + i, y, x + i + step, y + h, Theme.col(rgb, 1.0F));
        }
    }

    /** М'яке світіння по краях екрана. */
    public static void edgeGlow(GuiGraphics g, int width, int height, int rgb, float alpha, int size) {
        g.fillGradient(0, 0, width, size, Theme.col(rgb, alpha), Theme.col(rgb, 0.0F));
        g.fillGradient(0, height - size, width, height, Theme.col(rgb, 0.0F), Theme.col(rgb, alpha));
        for (int i = 0; i < size; i += 2) {
            float t = 1.0F - i / (float) size;
            int c = Theme.col(rgb, alpha * t * t);
            g.fill(i, 0, i + 2, height, c);
            g.fill(width - i - 2, 0, width - i, height, c);
        }
    }
}

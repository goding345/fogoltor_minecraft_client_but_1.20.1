package com.fogoltor.gui;

import com.fogoltor.core.Quality;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.HashMap;
import java.util.Map;

/** Прості примітиви: заокруглені прямокутники, текст, градієнтні смуги (з кешами для швидкості). */
public final class Draw {
    private static final int MAX_CACHED_RADIUS = 16;
    private static final int[][] INSETS = new int[MAX_CACHED_RADIUS + 1][];
    private static final Map<String, Integer> WIDTHS = new HashMap<>();

    private Draw() {
    }

    /** Колір смуги в точці t (0..1). */
    public interface ColorAt {
        int at(float t);
    }

    /** Відступи рядків заокруглення для радіуса (обчислюються один раз). */
    private static int[] insets(int r) {
        int[] cached = r <= MAX_CACHED_RADIUS ? INSETS[r] : null;
        if (cached != null) {
            return cached;
        }
        int[] result = new int[r];
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            result[i] = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
        }
        if (r <= MAX_CACHED_RADIUS) {
            INSETS[r] = result;
        }
        return result;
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
        int[] in = insets(r);
        g.fill(x, y + r, x + w, y + h - r, argb);
        for (int i = 0; i < r; i++) {
            g.fill(x + in[i], y + i, x + w - in[i], y + i + 1, argb);
            g.fill(x + in[i], y + h - i - 1, x + w - in[i], y + h - i, argb);
        }
    }

    /** Заокруглення для HUD: при низькій якості малює звичайний прямокутник (набагато менше викликів). */
    public static void hudRound(GuiGraphics g, int x, int y, int w, int h, int radius, int argb) {
        if (Quality.low()) {
            rect(g, x, y, w, h, argb);
        } else {
            round(g, x, y, w, h, radius, argb);
        }
    }

    /** Ширина тексту з кешем (вимірювання шрифту щокадру коштує дорого). */
    public static int width(String text) {
        Integer cached = WIDTHS.get(text);
        if (cached != null) {
            return cached;
        }
        int w = Minecraft.getInstance().font.width(text);
        if (WIDTHS.size() > 1024) {
            WIDTHS.clear();
        }
        WIDTHS.put(text, w);
        return w;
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

    /** М'яке світіння по краях екрана; крок смуг росте при низькій якості. */
    public static void edgeGlow(GuiGraphics g, int width, int height, int rgb, float alpha, int size) {
        int step = Quality.low() ? 8 : (Quality.medium() ? 4 : 2);
        g.fillGradient(0, 0, width, size, Theme.col(rgb, alpha), Theme.col(rgb, 0.0F));
        g.fillGradient(0, height - size, width, height, Theme.col(rgb, 0.0F), Theme.col(rgb, alpha));
        for (int i = 0; i < size; i += step) {
            float t = 1.0F - i / (float) size;
            int c = Theme.col(rgb, alpha * t * t);
            g.fill(i, 0, i + step, height, c);
            g.fill(width - i - step, 0, width - i, height, c);
        }
    }
}

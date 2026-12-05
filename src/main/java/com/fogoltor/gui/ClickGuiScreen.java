package com.fogoltor.gui;

import com.fogoltor.config.ConfigManager;
import com.fogoltor.core.Fogoltor;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.module.ModuleManager;
import com.fogoltor.modules.client.InterfaceModule;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ColorSetting;
import com.fogoltor.setting.KeySetting;
import com.fogoltor.setting.ModeSetting;
import com.fogoltor.setting.NumberSetting;
import com.fogoltor.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Сучасне меню: ліворуч вкладки, посередині картки модулів, праворуч налаштування вибраного модуля.
 * ЛКМ по перемикачу вмикає модуль, по картці - вибирає її. Колесо миші прокручує колонку під курсором.
 */
public final class ClickGuiScreen extends Screen {

    private static final Object CONFIG_TAB = new Object();

    private enum HitKind {
        TAB, MODULE_SELECT, MODULE_TOGGLE, BOOL, NUMBER, MODE_PREV, MODE_NEXT, KEY,
        COLOR_H, COLOR_S, COLOR_B, CFG_LOAD, CFG_SAVE, CFG_DELETE, CFG_NEW
    }

    private static final class Hit {
        final HitKind kind;
        final int x;
        final int y;
        final int w;
        final int h;
        final Object ref;
        final int clipX1;
        final int clipY1;
        final int clipX2;
        final int clipY2;

        Hit(HitKind kind, int x, int y, int w, int h, Object ref, int clipX1, int clipY1, int clipX2, int clipY2) {
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.ref = ref;
            this.clipX1 = clipX1;
            this.clipY1 = clipY1;
            this.clipX2 = clipX2;
            this.clipY2 = clipY2;
        }

        boolean at(int mx, int my) {
            return mx >= x && mx < x + w && my >= y && my < y + h
                    && mx >= clipX1 && mx < clipX2 && my >= clipY1 && my < clipY2;
        }
    }

    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> anims = new HashMap<>();
    private final List<String> configNames = new ArrayList<>();
    private final StringBuilder nameBuffer = new StringBuilder();

    private Object selectedTab = Category.HUD;
    private Module selected;
    private float midScroll;
    private float setScroll;
    private float midMax;
    private float setMax;
    private Hit drag;
    private KeySetting listening;
    private long openTime = System.nanoTime();
    private long openedAt = System.currentTimeMillis();
    private long lastFrame = System.nanoTime();
    private float dt;

    private int wx;
    private int wy;
    private int ww;
    private int wh;
    private final int sideW = 110;
    private int midW;

    public ClickGuiScreen() {
        super(Component.literal("fogoltor"));
    }

    public void open() {
        openTime = System.nanoTime();
        openedAt = System.currentTimeMillis();
        Minecraft.getInstance().setScreen(this);
    }

    @Override
    protected void init() {
        configNames.clear();
        configNames.addAll(Fogoltor.getInstance().getConfigs().list());
    }

    @Override
    public void removed() {
        drag = null;
        listening = null;
        Fogoltor fogoltor = Fogoltor.getInstance();
        fogoltor.getConfigs().save(Fogoltor.DEFAULT_CONFIG, fogoltor.getModules());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------------ допоміжне

    private float smooth(String key, float target) {
        Float current = anims.get(key);
        if (current == null || !Theme.animations()) {
            anims.put(key, target);
            return target;
        }
        float next = current + (target - current) * Math.min(1.0F, dt * 14.0F);
        anims.put(key, next);
        return next;
    }

    private boolean over(int mx, int my, int x, int y, int w, int h, int clipTop, int clipBottom) {
        return mx >= x && mx < x + w && my >= y && my < y + h && my >= clipTop && my < clipBottom;
    }

    private void hit(HitKind kind, int x, int y, int w, int h, Object ref) {
        hits.add(new Hit(kind, x, y, w, h, ref, wx, wy, wx + ww, wy + wh));
    }

    private void hit(HitKind kind, int x, int y, int w, int h, Object ref, int cx1, int cy1, int cx2, int cy2) {
        hits.add(new Hit(kind, x, y, w, h, ref, cx1, cy1, cx2, cy2));
    }

    private static int text(int rgb) {
        return Theme.col(rgb, 1.0F);
    }

    // ------------------------------------------------------------------ відмальовування

    @Override
    public void render(GuiGraphics g, int mx, int my, float partialTick) {
        long now = System.nanoTime();
        dt = Math.min(0.1F, (now - lastFrame) / 1.0E9F);
        lastFrame = now;

        float open = Theme.animations() ? Math.min(1.0F, (now - openTime) / 200_000_000.0F) : 1.0F;
        open = 1.0F - (1.0F - open) * (1.0F - open);
        Theme.alphaMul = open;

        if (Theme.dim()) {
            g.fill(0, 0, width, height, Theme.col(0x000000, 0.5F));
        }

        hits.clear();
        ww = Math.min(580, width - 16);
        wh = Math.min(350, height - 16);
        wx = (width - ww) / 2;
        wy = (height - wh) / 2;
        midW = Math.max(150, (ww - sideW) * 45 / 100);

        int r = Theme.radius();
        Draw.round(g, wx - 2, wy - 2, ww + 4, wh + 4, r + 2, Theme.col(0x000000, 0.35F));
        Draw.round(g, wx, wy, ww, wh, r + 1, Theme.col(Theme.BG, Theme.opacity()));

        drawSidebar(g, mx, my);
        if (selectedTab == CONFIG_TAB) {
            drawConfigs(g, mx, my);
        } else {
            Draw.rect(g, wx + sideW + midW - 2, wy + 16, 1, wh - 32, Theme.col(0xFFFFFF, 0.06F));
            drawModules(g, mx, my);
            drawSettings(g, mx, my);
        }
        Theme.alphaMul = 1.0F;
    }

    private void drawSidebar(GuiGraphics g, int mx, int my) {
        int r = Theme.radius();
        int accent = Theme.accent();
        Draw.round(g, wx + 6, wy + 6, sideW - 6, wh - 12, r, Theme.col(Theme.SIDEBAR, 0.9F));

        g.pose().pushPose();
        g.pose().translate(wx + 18, wy + 17, 0);
        g.pose().scale(1.4F, 1.4F, 1.0F);
        g.drawString(font, Fogoltor.NAME, 0, 0, text(accent), false);
        g.pose().popPose();
        Draw.text(g, "visual client  v" + Fogoltor.VERSION, wx + 18, wy + 32, text(Theme.MUTED));

        int tx = wx + 12;
        int tw = sideW - 18;
        int ty = wy + 52;
        for (Category category : Category.values()) {
            drawTab(g, mx, my, category.getDisplayName(), category, tx, ty, tw);
            ty += 28;
        }
        drawTab(g, mx, my, "Configs", CONFIG_TAB, tx, wy + wh - 42, tw);
    }

    private void drawTab(GuiGraphics g, int mx, int my, String name, Object ref, int x, int y, int w) {
        float sel = smooth("tab:" + name, selectedTab == ref ? 1.0F : 0.0F);
        boolean hover = over(mx, my, x, y, w, 22, wy, wy + wh);
        int accent = Theme.accent();
        if (sel > 0.01F) {
            Draw.round(g, x, y, w, 22, Theme.radius(), Theme.col(accent, 0.18F * sel));
        } else if (hover) {
            Draw.round(g, x, y, w, 22, Theme.radius(), Theme.col(Theme.HOVER, 0.6F));
        }
        Draw.round(g, x, y + 5, 2, 12, 1, Theme.col(accent, sel));
        Draw.text(g, name, x + 12, y + 7, text(Theme.mix(Theme.MUTED, Theme.TEXT, Math.max(sel, hover ? 0.7F : 0.0F))));
        hit(HitKind.TAB, x, y, w, 22, ref);
    }

    private void drawModules(GuiGraphics g, int mx, int my) {
        Category category = (Category) selectedTab;
        List<Module> list = Fogoltor.getInstance().getModules().getByCategory(category);
        int x = wx + sideW + 10;
        int w = midW - 20;
        int top = wy + 44;
        int bottom = wy + wh - 10;
        int cardH = 34;
        int gap = 5;

        Draw.text(g, category.getDisplayName(), x, wy + 18, text(Theme.TEXT));
        String count = list.size() + " modules";
        Draw.text(g, count, x + w - Draw.width(count), wy + 18, text(Theme.MUTED));

        midMax = Math.max(0.0F, list.size() * (cardH + gap) - gap - (bottom - top));
        midScroll = Mth.clamp(midScroll, 0.0F, midMax);

        g.enableScissor(x - 3, top, x + w + 3, bottom);
        int y = top - Math.round(midScroll);
        for (Module module : list) {
            drawModuleCard(g, mx, my, module, x, y, w, cardH, top, bottom);
            y += cardH + gap;
        }
        g.disableScissor();
    }

    private void drawModuleCard(GuiGraphics g, int mx, int my, Module module, int x, int y, int w, int h, int top, int bottom) {
        int accent = Theme.accent();
        int radius = Theme.radius();
        boolean hover = over(mx, my, x, y, w, h, top, bottom);
        float hov = smooth("mh:" + module.getName(), hover ? 1.0F : 0.0F);
        float sel = smooth("ms:" + module.getName(), module == selected ? 1.0F : 0.0F);
        float on = smooth("mo:" + module.getName(), module.isEnabled() || !module.isToggleable() ? 1.0F : 0.0F);

        if (sel > 0.01F) {
            Draw.round(g, x - 1, y - 1, w + 2, h + 2, radius + 1, Theme.col(accent, 0.85F * sel));
        }
        Draw.round(g, x, y, w, h, radius, Theme.col(Theme.mix(Theme.ROW, Theme.HOVER, hov), 1.0F));

        int nameColor = Theme.mix(Theme.MUTED, Theme.TEXT, Math.max(on, 0.55F));
        Draw.text(g, module.getName(), x + 10, y + 7, text(nameColor));
        String desc = font.plainSubstrByWidth(module.getDescription(), w - 56);
        Draw.text(g, desc, x + 10, y + 19, text(Theme.MUTED));

        if (module.isToggleable()) {
            drawSwitch(g, x + w - 36, y + (h - 12) / 2, on);
            hit(HitKind.MODULE_TOGGLE, x + w - 44, y, 44, h, module, x - 3, top, x + w + 3, bottom);
            hit(HitKind.MODULE_SELECT, x, y, w - 44, h, module, x - 3, top, x + w + 3, bottom);
        } else {
            hit(HitKind.MODULE_SELECT, x, y, w, h, module, x - 3, top, x + w + 3, bottom);
        }
    }

    private void drawSwitch(GuiGraphics g, int x, int y, float on) {
        Draw.round(g, x, y, 26, 12, 6, Theme.col(Theme.mix(Theme.OFF, Theme.accent(), on), 1.0F));
        Draw.round(g, x + 2 + Math.round(on * 14), y + 2, 8, 8, 4, Theme.col(0xFFFFFF, 1.0F));
    }

    private void drawSettings(GuiGraphics g, int mx, int my) {
        int x = wx + sideW + midW + 6;
        int w = wx + ww - x - 16;
        int top = wy + 52;
        int bottom = wy + wh - 10;

        if (selected == null) {
            Draw.centered(g, "Select a module", x + w / 2, wy + wh / 2 - 4, text(Theme.MUTED));
            return;
        }

        g.pose().pushPose();
        g.pose().translate(x, wy + 16, 0);
        g.pose().scale(1.15F, 1.15F, 1.0F);
        g.drawString(font, selected.getName(), 0, 0, text(Theme.TEXT), false);
        g.pose().popPose();
        Draw.text(g, font.plainSubstrByWidth(selected.getDescription(), w), x, wy + 31, text(Theme.MUTED));

        int startY = top - Math.round(setScroll);
        int y = startY;
        g.enableScissor(x - 3, top, x + w + 3, bottom);
        for (Setting<?> setting : selected.getSettings()) {
            if (setting instanceof BooleanSetting) {
                y = drawBool(g, mx, my, (BooleanSetting) setting, x, y, w, top, bottom);
            } else if (setting instanceof NumberSetting) {
                y = drawNumber(g, mx, my, (NumberSetting) setting, x, y, w, top, bottom);
            } else if (setting instanceof ModeSetting) {
                y = drawMode(g, mx, my, (ModeSetting) setting, x, y, w, top, bottom);
            } else if (setting instanceof ColorSetting) {
                y = drawColor(g, (ColorSetting) setting, x, y, w, top, bottom);
            } else if (setting instanceof KeySetting) {
                y = drawKey(g, mx, my, (KeySetting) setting, x, y, w, top, bottom);
            }
        }
        g.disableScissor();
        setMax = Math.max(0.0F, (y - startY) - (bottom - top));
        setScroll = Mth.clamp(setScroll, 0.0F, setMax);
    }

    private int drawBool(GuiGraphics g, int mx, int my, BooleanSetting s, int x, int y, int w, int top, int bottom) {
        int h = 24;
        if (over(mx, my, x, y, w, h, top, bottom)) {
            Draw.round(g, x - 2, y + 1, w + 4, h - 2, 4, Theme.col(Theme.HOVER, 0.55F));
        }
        float on = smooth("b:" + System.identityHashCode(s), s.isEnabled() ? 1.0F : 0.0F);
        Draw.text(g, s.getName(), x + 4, y + 8, text(Theme.TEXT));
        drawSwitch(g, x + w - 30, y + 6, on);
        hit(HitKind.BOOL, x, y, w, h, s, x - 3, top, x + w + 3, bottom);
        return y + h;
    }

    private int drawNumber(GuiGraphics g, int mx, int my, NumberSetting s, int x, int y, int w, int top, int bottom) {
        int h = 34;
        Draw.text(g, s.getName(), x + 4, y + 4, text(Theme.TEXT));
        String value = String.format(Locale.ROOT, s.getStep() >= 1.0 ? "%.0f" : "%.2f", s.getValue());
        Draw.text(g, value, x + w - 4 - Draw.width(value), y + 4, text(Theme.accent()));

        int barX = x + 4;
        int barW = w - 8;
        int barY = y + 21;
        int fill = Math.max(0, Math.round(barW * (float) s.getRatio()));
        Draw.round(g, barX, barY, barW, 4, 2, Theme.col(Theme.OFF, 1.0F));
        if (fill > 0) {
            Draw.round(g, barX, barY, fill, 4, 2, Theme.col(Theme.accent(), 1.0F));
        }
        boolean hover = over(mx, my, barX, y + 14, barW, 16, top, bottom);
        int knob = hover || drag != null && drag.ref == s ? 10 : 8;
        Draw.round(g, barX + fill - knob / 2, barY + 2 - knob / 2, knob, knob, knob / 2, Theme.col(0xFFFFFF, 1.0F));
        hit(HitKind.NUMBER, barX, y + 14, barW, 16, s, x - 3, top, x + w + 3, bottom);
        return y + h;
    }

    private int drawMode(GuiGraphics g, int mx, int my, ModeSetting s, int x, int y, int w, int top, int bottom) {
        int h = 28;
        Draw.text(g, s.getName(), x + 4, y + 10, text(Theme.TEXT));
        String value = s.getValue();
        int pw = Draw.width(value) + 28;
        int px = x + w - pw - 2;
        int py = y + 4;
        boolean hover = over(mx, my, px, py, pw, 20, top, bottom);
        Draw.round(g, px, py, pw, 20, Theme.radius(), Theme.col(hover ? Theme.HOVER : Theme.ROW, 1.0F));
        Draw.text(g, "<", px + 6, py + 6, text(Theme.MUTED));
        Draw.text(g, ">", px + pw - 12, py + 6, text(Theme.MUTED));
        Draw.centered(g, value, px + pw / 2, py + 6, text(Theme.accent()));
        hit(HitKind.MODE_PREV, px, py, pw / 2, 20, s, x - 3, top, x + w + 3, bottom);
        hit(HitKind.MODE_NEXT, px + pw / 2, py, pw - pw / 2, 20, s, x - 3, top, x + w + 3, bottom);
        return y + h;
    }

    private int drawKey(GuiGraphics g, int mx, int my, KeySetting s, int x, int y, int w, int top, int bottom) {
        int h = 28;
        Draw.text(g, s.getName(), x + 4, y + 10, text(Theme.TEXT));
        boolean waiting = listening == s;
        String value = waiting ? "..." : s.getKeyName();
        int pw = Draw.width(value) + 20;
        int px = x + w - pw - 2;
        int py = y + 4;
        boolean hover = over(mx, my, px, py, pw, 20, top, bottom);
        Draw.round(g, px, py, pw, 20, Theme.radius(), Theme.col(hover || waiting ? Theme.HOVER : Theme.ROW, 1.0F));
        Draw.centered(g, value, px + pw / 2, py + 6, text(waiting ? Theme.accent() : Theme.MUTED));
        hit(HitKind.KEY, px, py, pw, 20, s, x - 3, top, x + w + 3, bottom);
        return y + h;
    }

    private int drawColor(GuiGraphics g, ColorSetting s, int x, int y, int w, int top, int bottom) {
        int h = 62;
        Draw.text(g, s.getName(), x + 4, y + 4, text(Theme.TEXT));
        Draw.round(g, x + w - 26, y + 3, 22, 10, 3, Theme.col(s.getRgb(), 1.0F));

        int barX = x + 4;
        int barW = w - 8;
        final float hue = s.getHue();
        final float sat = s.getSaturation();
        final float bri = s.getBrightness();

        int hueY = y + 20;
        Draw.bar(g, barX, hueY, barW, 8, t -> Mth.hsvToRgb(t, 1.0F, 1.0F));
        marker(g, barX, hueY, barW, hue);
        int satY = y + 33;
        Draw.bar(g, barX, satY, barW, 8, t -> Mth.hsvToRgb(hue, t, bri));
        marker(g, barX, satY, barW, sat);
        int briY = y + 46;
        Draw.bar(g, barX, briY, barW, 8, t -> Mth.hsvToRgb(hue, sat, t));
        marker(g, barX, briY, barW, bri);

        hit(HitKind.COLOR_H, barX, hueY - 2, barW, 12, s, x - 3, top, x + w + 3, bottom);
        hit(HitKind.COLOR_S, barX, satY - 2, barW, 12, s, x - 3, top, x + w + 3, bottom);
        hit(HitKind.COLOR_B, barX, briY - 2, barW, 12, s, x - 3, top, x + w + 3, bottom);
        return y + h;
    }

    private void marker(GuiGraphics g, int barX, int barY, int barW, float value) {
        int mx = barX + Math.round(barW * value);
        Draw.rect(g, mx - 1, barY - 2, 3, 12, Theme.col(0xFFFFFF, 1.0F));
    }

    // ------------------------------------------------------------------ конфіги

    private void drawConfigs(GuiGraphics g, int mx, int my) {
        int x = wx + sideW + 12;
        int w = ww - sideW - 26;
        int top = wy + 44;
        int listTop = top + 40;
        int listBottom = wy + wh - 30;
        int accent = Theme.accent();

        Draw.text(g, "Configs", x, wy + 18, text(Theme.TEXT));

        Draw.round(g, x, top, w, 30, Theme.radius(), Theme.col(Theme.ROW, 1.0F));
        boolean blink = (System.currentTimeMillis() / 500L) % 2L == 0L;
        Draw.text(g, "Name: " + nameBuffer + (blink ? "_" : " "), x + 10, top + 11, text(accent));
        button(g, mx, my, "Save new", x + w - 66, top + 5, 58, 20, HitKind.CFG_NEW, null, accent, wy, wy + wh);

        int rowH = 28;
        int gap = 4;
        midMax = Math.max(0.0F, configNames.size() * (rowH + gap) - gap - (listBottom - listTop));
        midScroll = Mth.clamp(midScroll, 0.0F, midMax);

        g.enableScissor(x - 3, listTop, x + w + 3, listBottom);
        int y = listTop - Math.round(midScroll);
        for (String name : configNames) {
            Draw.round(g, x, y, w, rowH, Theme.radius(), Theme.col(Theme.ROW, 1.0F));
            Draw.text(g, name, x + 10, y + 10, text(Theme.TEXT));
            int bx = x + w - 8;
            bx -= 38;
            button(g, mx, my, "Del", bx, y + 4, 38, 20, HitKind.CFG_DELETE, name, Theme.DANGER, listTop, listBottom);
            bx -= 42;
            button(g, mx, my, "Save", bx, y + 4, 38, 20, HitKind.CFG_SAVE, name, accent, listTop, listBottom);
            bx -= 42;
            button(g, mx, my, "Load", bx, y + 4, 38, 20, HitKind.CFG_LOAD, name, accent, listTop, listBottom);
            y += rowH + gap;
        }
        g.disableScissor();

        Draw.text(g, "Type a name and press Enter. The default config is saved automatically.",
                x, wy + wh - 20, text(Theme.MUTED));
    }

    private void button(GuiGraphics g, int mx, int my, String label, int x, int y, int w, int h,
                        HitKind kind, Object ref, int rgb, int clipTop, int clipBottom) {
        boolean hover = over(mx, my, x, y, w, h, clipTop, clipBottom);
        Draw.round(g, x, y, w, h, Theme.radius(), Theme.col(hover ? rgb : Theme.HOVER, hover ? 0.28F : 1.0F));
        Draw.centered(g, label, x + w / 2, y + (h - font.lineHeight) / 2 + 1, text(hover ? Theme.TEXT : rgb));
        hit(kind, x, y, w, h, ref, wx, clipTop, wx + ww, clipBottom);
    }

    // ------------------------------------------------------------------ ввід

    private void applyDrag(int mx) {
        double ratio = (mx - drag.x) / (double) Math.max(1, drag.w);
        switch (drag.kind) {
            case NUMBER -> ((NumberSetting) drag.ref).setRatio(ratio);
            case COLOR_H -> ((ColorSetting) drag.ref).setHue((float) ratio);
            case COLOR_S -> ((ColorSetting) drag.ref).setSaturation((float) ratio);
            case COLOR_B -> ((ColorSetting) drag.ref).setBrightness((float) ratio);
            default -> {
                // інші елементи не перетягуються
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (listening != null) {
            listening = null;
            return true;
        }
        int mx = (int) mouseX;
        int my = (int) mouseY;
        Fogoltor fogoltor = Fogoltor.getInstance();
        ConfigManager configs = fogoltor.getConfigs();
        ModuleManager modules = fogoltor.getModules();

        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit hit = hits.get(i);
            if (!hit.at(mx, my)) {
                continue;
            }
            switch (hit.kind) {
                case TAB -> {
                    selectedTab = hit.ref;
                    selected = null;
                    midScroll = 0.0F;
                    setScroll = 0.0F;
                }
                case MODULE_SELECT -> {
                    selected = (Module) hit.ref;
                    setScroll = 0.0F;
                }
                case MODULE_TOGGLE -> ((Module) hit.ref).toggle();
                case BOOL -> ((BooleanSetting) hit.ref).toggle();
                case NUMBER, COLOR_H, COLOR_S, COLOR_B -> {
                    drag = hit;
                    applyDrag(mx);
                }
                case MODE_PREV -> ((ModeSetting) hit.ref).previous();
                case MODE_NEXT -> ((ModeSetting) hit.ref).next();
                case KEY -> listening = (KeySetting) hit.ref;
                case CFG_NEW -> saveNewConfig();
                case CFG_LOAD -> configs.load((String) hit.ref, modules);
                case CFG_SAVE -> configs.save((String) hit.ref, modules);
                case CFG_DELETE -> {
                    configs.delete((String) hit.ref);
                    refreshConfigs();
                }
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (drag != null && button == 0) {
            applyDrag((int) mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        drag = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        float amount = (float) (-delta * 18.0);
        boolean inSettings = selectedTab != CONFIG_TAB && mouseX > wx + sideW + midW;
        if (inSettings) {
            setScroll = Mth.clamp(setScroll + amount, 0.0F, setMax);
        } else {
            midScroll = Mth.clamp(midScroll + amount, 0.0F, midMax);
        }
        return true;
    }

    private void refreshConfigs() {
        configNames.clear();
        configNames.addAll(Fogoltor.getInstance().getConfigs().list());
    }

    private void saveNewConfig() {
        if (nameBuffer.length() == 0) {
            return;
        }
        Fogoltor fogoltor = Fogoltor.getInstance();
        fogoltor.getConfigs().save(nameBuffer.toString(), fogoltor.getModules());
        nameBuffer.setLength(0);
        refreshConfigs();
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (listening != null) {
            if (key != GLFW.GLFW_KEY_ESCAPE) {
                boolean clear = key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE;
                listening.setValue(clear ? KeySetting.NONE : key);
            }
            listening = null;
            return true;
        }
        if (selectedTab == CONFIG_TAB) {
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (nameBuffer.length() > 0) {
                    nameBuffer.setLength(nameBuffer.length() - 1);
                }
                return true;
            }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                saveNewConfig();
                return true;
            }
        }
        InterfaceModule ui = Fogoltor.getInstance().getModules().get(InterfaceModule.class);
        if (ui.getKey() >= 0 && key == ui.getKey() && System.currentTimeMillis() - openedAt > 350L) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (selectedTab == CONFIG_TAB && listening == null && nameBuffer.length() < 16 && codePoint < 128
                && (Character.isLetterOrDigit(codePoint) || codePoint == '_' || codePoint == '-')) {
            nameBuffer.append(codePoint);
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }
}

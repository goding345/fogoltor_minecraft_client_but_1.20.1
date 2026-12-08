package com.fogoltor.module;

import com.fogoltor.FogoltorMod;
import com.fogoltor.setting.KeySetting;
import com.fogoltor.setting.Setting;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Базовий клас модуля. Новий модуль: успадкуйте клас, додайте налаштування через add(...),
 * перевизначте потрібні хуки та зареєструйте у ModuleManager.registerDefaults().
 */
public abstract class Module {
    protected static final Minecraft mc = Minecraft.getInstance();

    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private final KeySetting bind = new KeySetting("Bind", KeySetting.NONE);
    private static int stateVersion;
    private boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
        settings.add(bind);
    }

    protected final <T extends Setting<?>> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    protected final void enableByDefault() {
        enabled = true;
    }

    protected final void setDefaultKey(int key) {
        bind.setValue(key);
    }

    /** Лічильник змін стану модулів: за ним ModuleManager перебудовує кеш активних модулів. */
    public static int getStateVersion() {
        return stateVersion;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    public int getKey() {
        return bind.getKey();
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean state) {
        if (!isToggleable() || enabled == state) {
            return;
        }
        enabled = state;
        stateVersion++;
        if (state) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    /** false - модуль завжди активний (наприклад, Interface). */
    public boolean isToggleable() {
        return true;
    }

    public boolean showInList() {
        return true;
    }

    public JsonObject toJson() {
        JsonObject object = new JsonObject();
        object.addProperty("enabled", enabled);
        JsonObject values = new JsonObject();
        for (Setting<?> setting : settings) {
            values.add(setting.getName(), setting.toJson());
        }
        object.add("settings", values);
        return object;
    }

    public void fromJson(JsonObject object) {
        if (object.has("settings") && object.get("settings").isJsonObject()) {
            JsonObject values = object.getAsJsonObject("settings");
            for (Setting<?> setting : settings) {
                if (!values.has(setting.getName())) {
                    continue;
                }
                try {
                    setting.fromJson(values.get(setting.getName()));
                } catch (RuntimeException ex) {
                    FogoltorMod.LOGGER.warn("Invalid value for {}.{}", name, setting.getName());
                }
            }
        }
        if (object.has("enabled")) {
            try {
                setEnabled(object.get("enabled").getAsBoolean());
            } catch (RuntimeException ex) {
                FogoltorMod.LOGGER.warn("Invalid enabled flag for {}", name);
            }
        }
    }

    // ---- Хуки (типова поведінка - нічого не робити) ----

    public void onKeyPress() {
        toggle();
    }

    protected void onEnable() {
        // за замовчуванням нічого не робить
    }

    protected void onDisable() {
        // за замовчуванням нічого не робить
    }

    /** Викликається один раз після завантаження конфіга. */
    public void onClientReady() {
        // за замовчуванням нічого не робить
    }

    public void onAttack(AttackEntityEvent event) {
        // за замовчуванням нічого не робить
    }

    public void onTick() {
        // за замовчуванням нічого не робить
    }

    public void onRenderHud(GuiGraphics graphics, int width, int height) {
        // за замовчуванням нічого не робить
    }

    public void onOverlayPre(RenderGuiOverlayEvent.Pre event) {
        // за замовчуванням нічого не робить
    }

    public void onChat(ClientChatReceivedEvent event) {
        // за замовчуванням нічого не робить
    }

    public void onComputeFov(ViewportEvent.ComputeFov event) {
        // за замовчуванням нічого не робить
    }

    public void onFogColor(ViewportEvent.ComputeFogColor event) {
        // за замовчуванням нічого не робить
    }

    public void onRenderHand(RenderHandEvent event) {
        // за замовчуванням нічого не робить
    }

    public void onRenderWorld(RenderLevelStageEvent event) {
        // за замовчуванням нічого не робить
    }

    public void onBlockHighlight(RenderHighlightEvent.Block event) {
        // за замовчуванням нічого не робить
    }

    /** Рядок для інформаційного блоку HUD; null - нічого не показувати. */
    public String getHudText() {
        return null;
    }
}

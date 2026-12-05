package com.fogoltor.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.util.Mth;

/** Колір у форматі HSB; значення (Integer) - це RGB без альфа-каналу. */
public class ColorSetting extends Setting<Integer> {
    private float hue;
    private float saturation;
    private float brightness;

    public ColorSetting(String name, float hue, float saturation, float brightness) {
        super(name, 0);
        this.hue = clamp(hue);
        this.saturation = clamp(saturation);
        this.brightness = clamp(brightness);
        refresh();
    }

    private static float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    private void refresh() {
        value = Mth.hsvToRgb(hue, saturation, brightness) & 0xFFFFFF;
    }

    public float getHue() {
        return hue;
    }

    public float getSaturation() {
        return saturation;
    }

    public float getBrightness() {
        return brightness;
    }

    public void setHue(float hue) {
        this.hue = clamp(hue);
        refresh();
    }

    public void setSaturation(float saturation) {
        this.saturation = clamp(saturation);
        refresh();
    }

    public void setBrightness(float brightness) {
        this.brightness = clamp(brightness);
        refresh();
    }

    public int getRgb() {
        return value;
    }

    @Override
    public JsonElement toJson() {
        JsonObject object = new JsonObject();
        object.addProperty("h", hue);
        object.addProperty("s", saturation);
        object.addProperty("b", brightness);
        return object;
    }

    @Override
    public void fromJson(JsonElement element) {
        JsonObject object = element.getAsJsonObject();
        hue = clamp(object.get("h").getAsFloat());
        saturation = clamp(object.get("s").getAsFloat());
        brightness = clamp(object.get("b").getAsFloat());
        refresh();
    }
}

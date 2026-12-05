package com.fogoltor.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.mojang.blaze3d.platform.InputConstants;

/** Клавіша (GLFW key code). -1 означає «не призначено». */
public class KeySetting extends Setting<Integer> {
    public static final int NONE = -1;

    public KeySetting(String name, int key) {
        super(name, key);
    }

    public int getKey() {
        return value;
    }

    public String getKeyName() {
        if (value < 0) {
            return "None";
        }
        return InputConstants.Type.KEYSYM.getOrCreate(value).getDisplayName().getString();
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement element) {
        value = element.getAsInt();
    }
}

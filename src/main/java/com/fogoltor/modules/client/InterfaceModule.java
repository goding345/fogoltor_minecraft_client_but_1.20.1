package com.fogoltor.modules.client;

import com.fogoltor.core.Fogoltor;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ColorSetting;
import com.fogoltor.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

/** Вигляд ClickGUI. Клавіша Bind цього модуля відкриває меню (за замовчуванням Right Shift). */
public final class InterfaceModule extends Module {
    public final ColorSetting accent = add(new ColorSetting("Accent color", 0.603F, 0.76F, 0.96F));
    public final BooleanSetting rainbowAccent = add(new BooleanSetting("Rainbow accent", false));
    public final NumberSetting rounding = add(new NumberSetting("Rounding", 5, 0, 8, 1));
    public final NumberSetting opacity = add(new NumberSetting("Window opacity", 96, 60, 100, 2));
    public final BooleanSetting animations = add(new BooleanSetting("Animations", true));
    public final BooleanSetting dimBackground = add(new BooleanSetting("Dim background", true));

    public InterfaceModule() {
        super("Interface", "Look of this menu and the key that opens it", Category.CLIENT);
        setDefaultKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
        enableByDefault();
    }

    @Override
    public boolean isToggleable() {
        return false;
    }

    @Override
    public boolean showInList() {
        return false;
    }

    @Override
    public void onKeyPress() {
        Fogoltor.getInstance().openGui();
    }
}

package com.fogoltor.modules.visuals;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ModeSetting;
import com.fogoltor.setting.NumberSetting;

/**
 * Налаштування 3D-компаньйонів. Самі моделі малює CompanionLayer
 * (шар рендера гравця), який читає ці значення.
 */
public final class CompanionsModule extends Module {
    private final BooleanSetting can = add(new BooleanSetting("Lit Energy can", true));
    private final NumberSetting canScale = add(new NumberSetting("Can size", 1.0, 0.5, 1.8, 0.05));
    private final BooleanSetting steve = add(new BooleanSetting("Steve on shoulder", true));
    private final ModeSetting steveSide = add(new ModeSetting("Steve side", "Left", "Left", "Right"));
    private final NumberSetting steveScale = add(new NumberSetting("Steve size", 0.35, 0.2, 0.6, 0.05));
    private final BooleanSetting crystal = add(new BooleanSetting("Crystal companion", true));
    private final ModeSetting crystalSide = add(new ModeSetting("Crystal side", "Right", "Left", "Right"));
    private final BooleanSetting crystalRainbow = add(new BooleanSetting("Crystal rainbow", false));
    private final NumberSetting crystalScale = add(new NumberSetting("Crystal size", 1.0, 0.5, 2.0, 0.1));

    public CompanionsModule() {
        super("Companions", "3D models on your character: can, Steve, crystal", Category.VISUALS);
    }

    public boolean showCan() {
        return can.isEnabled();
    }

    public float canScale() {
        return canScale.getFloat();
    }

    public boolean showSteve() {
        return steve.isEnabled();
    }

    public boolean steveOnLeft() {
        return steveSide.is("Left");
    }

    public float steveScale() {
        return steveScale.getFloat();
    }

    public boolean showCrystal() {
        return crystal.isEnabled();
    }

    public boolean crystalOnLeft() {
        return crystalSide.is("Left");
    }

    public boolean crystalRainbow() {
        return crystalRainbow.isEnabled();
    }

    public float crystalScale() {
        return crystalScale.getFloat();
    }
}

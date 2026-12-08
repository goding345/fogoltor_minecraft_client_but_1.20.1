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
    private final ModeSetting canPosition = add(new ModeSetting("Can position", "Back",
            "Back", "Left shoulder", "Right shoulder", "Off"));
    private final NumberSetting canScale = add(new NumberSetting("Can size", 1.0, 0.5, 1.8, 0.05));
    private final ModeSetting character = add(new ModeSetting("Character", "Steve",
            "Steve", "Tsundere", "Teto", "Femboy", "Cossack", "Off"));
    private final ModeSetting characterSide = add(new ModeSetting("Character side", "Left", "Left", "Right"));
    private final NumberSetting characterScale = add(new NumberSetting("Character size", 0.35, 0.2, 0.6, 0.05));
    private final BooleanSetting crystal = add(new BooleanSetting("Crystal companion", true));
    private final ModeSetting crystalSide = add(new ModeSetting("Crystal side", "Right", "Left", "Right"));
    private final BooleanSetting crystalRainbow = add(new BooleanSetting("Crystal rainbow", false));
    private final NumberSetting crystalScale = add(new NumberSetting("Crystal size", 1.0, 0.5, 2.0, 0.1));

    public CompanionsModule() {
        super("Companions", "3D models on your character: can, characters, crystal", Category.VISUALS);
    }

    /** Back / Left shoulder / Right shoulder / Off. */
    public String canPosition() {
        return canPosition.getValue();
    }

    public float canScale() {
        return canScale.getFloat();
    }

    /** Steve / Tsundere / Teto / Femboy / Cossack / Off. */
    public String character() {
        return character.getValue();
    }

    public boolean characterOnLeft() {
        return characterSide.is("Left");
    }

    public float characterScale() {
        return characterScale.getFloat();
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

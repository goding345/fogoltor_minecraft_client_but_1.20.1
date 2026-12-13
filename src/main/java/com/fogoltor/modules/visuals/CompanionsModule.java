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
    private final NumberSetting canX = add(new NumberSetting("Can offset X", 0.0, -0.4, 0.4, 0.01));
    private final NumberSetting canY = add(new NumberSetting("Can offset Y", 0.0, -0.4, 0.4, 0.01));
    private final NumberSetting canZ = add(new NumberSetting("Can offset Z", 0.0, -0.4, 0.4, 0.01));
    private final ModeSetting character = add(new ModeSetting("Character", "Steve",
            "Steve", "Tsundere", "Teto", "Femboy", "Cossack", "Off"));
    private final ModeSetting characterSide = add(new ModeSetting("Character side", "Left", "Left", "Right"));
    private final NumberSetting characterScale = add(new NumberSetting("Character size", 0.45, 0.2, 0.8, 0.05));
    private final NumberSetting characterX = add(new NumberSetting("Character offset X", 0.0, -0.4, 0.4, 0.01));
    private final NumberSetting characterY = add(new NumberSetting("Character offset Y", 0.0, -0.4, 0.4, 0.01));
    private final NumberSetting characterZ = add(new NumberSetting("Character offset Z", 0.0, -0.4, 0.4, 0.01));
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

    /** Додатне X - від центру тіла назовні, Y - вниз, Z - назад (до спини). */
    public float canOffsetX() {
        return canX.getFloat();
    }

    public float canOffsetY() {
        return canY.getFloat();
    }

    public float canOffsetZ() {
        return canZ.getFloat();
    }

    public float characterOffsetX() {
        return characterX.getFloat();
    }

    public float characterOffsetY() {
        return characterY.getFloat();
    }

    public float characterOffsetZ() {
        return characterZ.getFloat();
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

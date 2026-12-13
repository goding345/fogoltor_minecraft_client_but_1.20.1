package com.fogoltor.modules.hud;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;

import java.util.Locale;

/** Координати та напрямок. Текст оновлюється 20 разів за секунду, а не щокадру. */
public final class CoordinatesModule extends Module {
    private final NumberSetting decimals = add(new NumberSetting("Decimals", 1, 0, 2, 1));
    private final BooleanSetting direction = add(new BooleanSetting("Direction", true));
    private String text;

    public CoordinatesModule() {
        super("Coordinates", "Shows XYZ and facing direction", Category.HUD);
    }

    @Override
    public boolean showInList() {
        return false;
    }

    @Override
    public void onTick() {
        LocalPlayer player = mc.player;
        String part = "%." + decimals.getInt() + "f";
        String result = String.format(Locale.ROOT, "XYZ: " + part + " " + part + " " + part,
                player.getX(), player.getY(), player.getZ());
        if (direction.isEnabled()) {
            String facing = player.getDirection().getName();
            result += " (" + Character.toUpperCase(facing.charAt(0)) + facing.substring(1) + ")";
        }
        text = result;
    }

    @Override
    public String getHudText() {
        return text;
    }
}

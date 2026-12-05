package com.fogoltor.modules.hud;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;

import java.util.Locale;

public final class CoordinatesModule extends Module {
    private final NumberSetting decimals = add(new NumberSetting("Decimals", 1, 0, 2, 1));
    private final BooleanSetting direction = add(new BooleanSetting("Direction", true));

    public CoordinatesModule() {
        super("Coordinates", "Shows XYZ and facing direction", Category.HUD);
    }

    @Override
    public boolean showInList() {
        return false;
    }

    @Override
    public String getHudText() {
        LocalPlayer player = mc.player;
        if (player == null) {
            return null;
        }
        String part = "%." + decimals.getInt() + "f";
        String text = String.format(Locale.ROOT, "XYZ: " + part + " " + part + " " + part,
                player.getX(), player.getY(), player.getZ());
        if (direction.isEnabled()) {
            String facing = player.getDirection().getName();
            text += " (" + Character.toUpperCase(facing.charAt(0)) + facing.substring(1) + ")";
        }
        return text;
    }
}

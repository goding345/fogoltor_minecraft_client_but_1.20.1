package com.fogoltor.modules.hud;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import net.minecraft.client.player.LocalPlayer;

import java.util.Locale;

/** Показує поточну швидкість у блоках за секунду. */
public final class SpeedModule extends Module {
    private final BooleanSetting vertical = add(new BooleanSetting("Include vertical", false));
    private double speed;

    public SpeedModule() {
        super("Speed", "Shows your movement speed in blocks per second", Category.HUD);
    }

    @Override
    public boolean showInList() {
        return false;
    }

    @Override
    public void onTick() {
        LocalPlayer player = mc.player;
        double dx = player.getX() - player.xo;
        double dy = vertical.isEnabled() ? player.getY() - player.yo : 0.0;
        double dz = player.getZ() - player.zo;
        speed = Math.sqrt(dx * dx + dy * dy + dz * dz) * 20.0;
    }

    @Override
    public String getHudText() {
        return mc.player == null ? null : String.format(Locale.ROOT, "Speed: %.2f b/s", speed);
    }
}

package com.fogoltor.modules.hud;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import net.minecraft.client.player.LocalPlayer;

import java.util.Locale;

/** Показує поточну швидкість у блоках за секунду (текст оновлюється раз на тік). */
public final class SpeedModule extends Module {
    private final BooleanSetting vertical = add(new BooleanSetting("Include vertical", false));
    private String text;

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
        double speed = Math.sqrt(dx * dx + dy * dy + dz * dz) * 20.0;
        text = String.format(Locale.ROOT, "Speed: %.2f b/s", speed);
    }

    @Override
    public String getHudText() {
        return text;
    }
}

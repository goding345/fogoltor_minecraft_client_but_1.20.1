package com.fogoltor.modules.visuals;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.KeySetting;
import com.fogoltor.setting.NumberSetting;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraftforge.client.event.ViewportEvent;
import org.lwjgl.glfw.GLFW;

/** Плавне наближення камери, поки утримується клавіша. */
public final class ZoomModule extends Module {
    private final KeySetting zoomKey = add(new KeySetting("Zoom key", GLFW.GLFW_KEY_C));
    private final NumberSetting factor = add(new NumberSetting("Factor", 4, 1.5, 10, 0.5));
    private final NumberSetting speed = add(new NumberSetting("Smoothness", 12, 4, 30, 1));
    private final BooleanSetting cinematic = add(new BooleanSetting("Smooth camera", true));

    private float current = 1.0F;
    private long lastFrame = System.nanoTime();
    private boolean zooming;
    private boolean previousSmooth;

    public ZoomModule() {
        super("Zoom", "Hold the zoom key to magnify the view", Category.VISUALS);
    }

    private boolean keyHeld() {
        int key = zoomKey.getKey();
        return mc.screen == null && key >= 0 && InputConstants.isKeyDown(mc.getWindow().getWindow(), key);
    }

    @Override
    public void onTick() {
        boolean wanted = keyHeld();
        if (wanted == zooming) {
            return;
        }
        zooming = wanted;
        if (cinematic.isEnabled()) {
            if (wanted) {
                previousSmooth = mc.options.smoothCamera;
                mc.options.smoothCamera = true;
            } else {
                mc.options.smoothCamera = previousSmooth;
            }
        }
    }

    @Override
    public void onComputeFov(ViewportEvent.ComputeFov event) {
        long now = System.nanoTime();
        float dt = Math.min(0.1F, (now - lastFrame) / 1.0E9F);
        lastFrame = now;
        float target = zooming ? factor.getFloat() : 1.0F;
        current += (target - current) * Math.min(1.0F, dt * speed.getFloat());
        if (current > 1.001F) {
            event.setFOV(event.getFOV() / current);
        }
    }

    @Override
    protected void onDisable() {
        if (zooming && cinematic.isEnabled()) {
            mc.options.smoothCamera = previousSmooth;
        }
        zooming = false;
        current = 1.0F;
    }
}

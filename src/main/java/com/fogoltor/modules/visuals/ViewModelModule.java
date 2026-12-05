package com.fogoltor.modules.visuals;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.NumberSetting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.client.event.RenderHandEvent;

/** Положення і розмір рук/предметів від першої особи. */
public final class ViewModelModule extends Module {
    private final NumberSetting x = add(new NumberSetting("Offset X", 0, -0.6, 0.6, 0.05));
    private final NumberSetting y = add(new NumberSetting("Offset Y", 0, -0.6, 0.6, 0.05));
    private final NumberSetting z = add(new NumberSetting("Offset Z", 0, -0.6, 0.6, 0.05));
    private final NumberSetting scale = add(new NumberSetting("Scale", 1.0, 0.4, 1.4, 0.05));

    public ViewModelModule() {
        super("View Model", "Move and scale your hands and held items", Category.VISUALS);
    }

    @Override
    public void onRenderHand(RenderHandEvent event) {
        // Подія викликається для кожної руки з одним PoseStack: достатньо застосувати зсув один раз.
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        PoseStack stack = event.getPoseStack();
        stack.translate(x.getFloat(), y.getFloat(), z.getFloat());
        float s = scale.getFloat();
        stack.scale(s, s, s);
    }
}

package com.fogoltor.modules.world;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Швидке розміщення блоків при затиснутій ПКМ. Працює лише в одиночній грі
 * (на чужих серверах це нечесна перевага, тому модуль там не активується).
 */
public final class FastPlaceModule extends Module {
    private final NumberSetting delay = add(new NumberSetting("Delay (ticks)", 0, 0, 4, 1));
    private int cooldown;

    public FastPlaceModule() {
        super("Fast Place", "Singleplayer only: place blocks faster while holding right mouse", Category.WORLD);
    }

    @Override
    public void onTick() {
        if (!mc.hasSingleplayerServer() || mc.screen != null || mc.gameMode == null) {
            return;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (!mc.options.keyUse.isDown() || mc.player.isUsingItem()) {
            return;
        }
        if (!(mc.player.getMainHandItem().getItem() instanceof BlockItem)) {
            return;
        }
        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        InteractionResult result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, blockHit);
        if (result.consumesAction()) {
            mc.player.swing(InteractionHand.MAIN_HAND);
            cooldown = delay.getInt();
        }
    }
}

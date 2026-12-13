package com.fogoltor.modules.hud;

import com.fogoltor.gui.Draw;
import com.fogoltor.gui.Theme;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/** Броня гравця з міцністю у відсотках. */
public final class ArmorHudModule extends Module {
    private final NumberSetting posX = add(new NumberSetting("X position %", 88, 0, 95, 1));
    private final NumberSetting posY = add(new NumberSetting("Y position %", 45, 0, 85, 1));
    private final BooleanSetting percent = add(new BooleanSetting("Durability %", true));

    public ArmorHudModule() {
        super("Armor HUD", "Shows worn armor and its durability", Category.HUD);
    }

    @Override
    public void onRenderHud(GuiGraphics g, int width, int height) {
        int x = width * posX.getInt() / 100;
        int y = height * posY.getInt() / 100;
        int row = 0;
        for (int slot = 3; slot >= 0; slot--) {
            ItemStack stack = mc.player.getInventory().getArmor(slot);
            if (stack.isEmpty()) {
                continue;
            }
            int rowY = y + row * 22;
            Draw.hudRound(g, x - 3, rowY - 2, percent.isEnabled() ? 62 : 24, 22, 4, Theme.col(0x000000, 0.5F));
            g.renderItem(stack, x, rowY);
            g.renderItemDecorations(mc.font, stack, x, rowY);
            if (percent.isEnabled() && stack.isDamageableItem()) {
                int max = stack.getMaxDamage();
                float ratio = max <= 0 ? 1.0F : (float) (max - stack.getDamageValue()) / max;
                int rgb = ratio > 0.5F ? 0x4ADE80 : (ratio > 0.2F ? 0xFACC15 : Theme.DANGER);
                Draw.textShadow(g, Math.round(ratio * 100) + "%", x + 20, rowY + 4, Theme.col(rgb, 1.0F));
            }
            row++;
        }
    }
}

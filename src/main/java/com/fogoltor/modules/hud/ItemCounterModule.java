package com.fogoltor.modules.hud;

import com.fogoltor.gui.Draw;
import com.fogoltor.gui.Theme;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.ModeSetting;
import com.fogoltor.setting.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Лічильник вибраного предмета. Інвентар сканується раз на пів секунди, а не щокадру. */
public final class ItemCounterModule extends Module {
    private final ModeSetting item = add(new ModeSetting("Item", "Totem", "Totem", "Golden Apple", "Ender Pearl", "Arrow", "Firework"));
    private final NumberSetting posX = add(new NumberSetting("X position %", 50, 0, 95, 1));
    private final NumberSetting posY = add(new NumberSetting("Y position %", 80, 0, 95, 1));

    private int count = -1;
    private int shownCount = -1;
    private int tick;
    private String text = "x0";
    private ItemStack icon = ItemStack.EMPTY;
    private Item iconItem;

    public ItemCounterModule() {
        super("Item Counter", "Counts a chosen item in your inventory", Category.HUD);
    }

    private Item resolve() {
        if (item.is("Golden Apple")) {
            return Items.GOLDEN_APPLE;
        }
        if (item.is("Ender Pearl")) {
            return Items.ENDER_PEARL;
        }
        if (item.is("Arrow")) {
            return Items.ARROW;
        }
        if (item.is("Firework")) {
            return Items.FIREWORK_ROCKET;
        }
        return Items.TOTEM_OF_UNDYING;
    }

    @Override
    public void onTick() {
        if (++tick % 10 == 0) {
            count = -1;
        }
    }

    private int countItems(Item target) {
        Inventory inventory = mc.player.getInventory();
        int total = 0;
        for (ItemStack stack : inventory.items) {
            if (stack.is(target)) {
                total += stack.getCount();
            }
        }
        for (ItemStack stack : inventory.offhand) {
            if (stack.is(target)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    @Override
    public void onRenderHud(GuiGraphics g, int width, int height) {
        Item target = resolve();
        if (target != iconItem) {
            iconItem = target;
            icon = new ItemStack(target);
            count = -1;
        }
        if (count < 0) {
            count = countItems(target);
        }
        if (count != shownCount) {
            shownCount = count;
            text = "x" + count;
        }
        int x = width * posX.getInt() / 100;
        int y = height * posY.getInt() / 100;
        int w = Draw.width(text) + 30;
        Draw.hudRound(g, x, y, w, 22, 5, Theme.col(0x000000, 0.5F));
        g.renderItem(icon, x + 3, y + 3);
        Draw.textShadow(g, text, x + 24, y + 7, Theme.col(count == 0 ? Theme.DANGER : Theme.TEXT, 1.0F));
    }
}

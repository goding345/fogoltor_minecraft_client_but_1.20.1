package com.fogoltor.modules.visuals;

import com.fogoltor.gui.Theme;
import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ColorSetting;
import com.fogoltor.setting.NumberSetting;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.event.RenderHighlightEvent;

/** Кольоровий контур блока, на який ви дивитесь. */
public final class BlockOutlineModule extends Module {
    private final ColorSetting color = add(new ColorSetting("Color", 0.603F, 0.76F, 0.96F));
    private final BooleanSetting rainbow = add(new BooleanSetting("Rainbow", false));
    private final BooleanSetting pulse = add(new BooleanSetting("Pulse", true));
    private final NumberSetting alpha = add(new NumberSetting("Opacity", 90, 20, 100, 5));

    public BlockOutlineModule() {
        super("Block Outline", "Custom color for the targeted block outline", Category.VISUALS);
    }

    @Override
    public void onBlockHighlight(RenderHighlightEvent.Block event) {
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        BlockPos pos = event.getTarget().getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || !level.getWorldBorder().isWithinBounds(pos)) {
            return;
        }

        int rgb = rainbow.isEnabled() ? Theme.rainbow(0.0F) : color.getRgb();
        float a = alpha.getFloat() / 100.0F;
        if (pulse.isEnabled()) {
            a *= 0.65F + 0.35F * (float) Math.sin(System.currentTimeMillis() / 300.0);
        }
        float r = ((rgb >> 16) & 255) / 255.0F;
        float g = ((rgb >> 8) & 255) / 255.0F;
        float b = (rgb & 255) / 255.0F;

        Vec3 cam = event.getCamera().getPosition();
        VoxelShape shape = state.getShape(level, pos, CollisionContext.of(event.getCamera().getEntity()));
        VertexConsumer buffer = event.getMultiBufferSource().getBuffer(RenderType.lines());
        for (AABB box : shape.toAabbs()) {
            AABB moved = box.move(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
            LevelRenderer.renderLineBox(event.getPoseStack(), buffer, moved, r, g, b, a);
        }
        event.setCanceled(true);
    }
}

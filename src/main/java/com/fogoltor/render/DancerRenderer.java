package com.fogoltor.render;

import com.fogoltor.core.Quality;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Малює танцюристів у світі (лише на вашому клієнті) на місці вбивства. */
public final class DancerRenderer {
    private static final class Dancer {
        final String character;
        final String dance;
        final double x;
        final double y;
        final double z;
        final long start;
        final float seconds;
        final float scale;

        Dancer(String character, String dance, double x, double y, double z, float seconds, float scale) {
            this.character = character;
            this.dance = dance;
            this.x = x;
            this.y = y;
            this.z = z;
            this.start = System.currentTimeMillis();
            this.seconds = seconds;
            this.scale = scale;
        }
    }

    private static final List<Dancer> ACTIVE = new ArrayList<>();
    private static final Dances.Frame FRAME = new Dances.Frame();
    private static PlayerModel<AbstractClientPlayer> model;

    private DancerRenderer() {
    }

    public static void spawn(String character, String dance, double x, double y, double z, float seconds, float scale) {
        int max = Quality.low() ? 2 : (Quality.medium() ? 4 : 6);
        while (ACTIVE.size() >= max) {
            ACTIVE.remove(0);
        }
        ACTIVE.add(new Dancer(character, dance, x, y, z, seconds, scale));
    }

    public static void clear() {
        ACTIVE.clear();
    }

    private static float easeOutBack(float t) {
        float c1 = 1.70158F;
        float c3 = c1 + 1.0F;
        float p = t - 1.0F;
        return 1.0F + c3 * p * p * p + c1 * p * p;
    }

    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || ACTIVE.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        if (model == null) {
            model = new PlayerModel<>(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
        }

        PoseStack ps = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        long now = System.currentTimeMillis();

        Iterator<Dancer> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Dancer d = it.next();
            float age = (now - d.start) / 1000.0F;
            if (age >= d.seconds) {
                it.remove();
                continue;
            }
            float grow = easeOutBack(Math.min(1.0F, age / 0.35F));
            float shrink = Mth.clamp((d.seconds - age) / 0.4F, 0.0F, 1.0F);
            float scale = d.scale * 0.9375F * Math.max(0.0F, grow) * shrink;

            double toPlayerX = mc.player.getX() - d.x;
            double toPlayerZ = mc.player.getZ() - d.z;
            float yawDeg = (float) Math.toDegrees(Math.atan2(-toPlayerX, toPlayerZ));

            ps.pushPose();
            ps.translate(d.x - cam.x, d.y - cam.y, d.z - cam.z);
            ps.mulPose(Axis.YP.rotationDegrees(180.0F - yawDeg));
            ps.scale(-1.0F, -1.0F, 1.0F);
            ps.scale(scale, scale, scale);
            ps.translate(0.0F, -1.501F, 0.0F);

            CompanionLayer.styleVisibility(model, d.character);
            Dances.apply(model, d.dance, age, FRAME);
            ps.translate(FRAME.dx, FRAME.dy, 0.0F);
            ps.mulPose(Axis.YP.rotation(FRAME.yaw));
            model.hat.copyFrom(model.head);
            model.jacket.copyFrom(model.body);
            model.leftPants.copyFrom(model.leftLeg);
            model.rightPants.copyFrom(model.rightLeg);
            model.leftSleeve.copyFrom(model.leftArm);
            model.rightSleeve.copyFrom(model.rightArm);

            int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(d.x, d.y + 1.0, d.z));
            VertexConsumer body = buffers.getBuffer(RenderType.entityCutoutNoCull(CompanionLayer.textureFor(d.character)));
            model.renderToBuffer(ps, body, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

            ps.pushPose();
            model.head.translateAndRotate(ps);
            VertexConsumer solid = buffers.getBuffer(RenderType.entityCutoutNoCull(CompanionLayer.WHITE_TEXTURE));
            CompanionLayer.renderHairExtras(ps.last(), solid, d.character, light);
            ps.popPose();
            ps.popPose();
        }
        buffers.endBatch();
    }
}

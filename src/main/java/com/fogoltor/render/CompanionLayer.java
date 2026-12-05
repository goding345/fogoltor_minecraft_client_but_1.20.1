package com.fogoltor.render;

import com.fogoltor.core.Fogoltor;
import com.fogoltor.gui.Theme;
import com.fogoltor.modules.visuals.CompanionsModule;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Шар рендера гравця: банка Lit Energy на спині, міні-Стів на плечі та кристал-компаньйон.
 * Малюється лише на вашому персонажі (вид від третьої особи).
 * Система координат моделі: початок - рівень шиї, +y вниз, спина гравця - це +z, ліва сторона - +x.
 */
public final class CompanionLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation CAN_TEXTURE = new ResourceLocation("fogoltor", "textures/entity/lit_energy.png");
    private static final ResourceLocation WHITE_TEXTURE = new ResourceLocation("fogoltor", "textures/entity/white.png");
    private static final ResourceLocation STEVE_TEXTURE = new ResourceLocation("textures/entity/player/wide/steve.png");

    private static final int SEGMENTS = 28;
    private static final float CAN_RADIUS = 0.15F;
    private static final float CAN_HEIGHT = 0.62F;
    private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);

    private final PlayerModel<AbstractClientPlayer> steve;

    public CompanionLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet models) {
        super(parent);
        this.steve = new PlayerModel<>(models.bakeLayer(ModelLayers.PLAYER), false);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player != Minecraft.getInstance().player || player.isInvisible() || player.isSpectator()) {
            return;
        }
        CompanionsModule module = Fogoltor.getInstance().getModules().get(CompanionsModule.class);
        if (module == null || !module.isEnabled()) {
            return;
        }

        poseStack.pushPose();
        if (player.isCrouching()) {
            poseStack.translate(0.0F, 0.2F, 0.0F);
            poseStack.mulPose(Axis.XP.rotation(0.5F));
        }
        if (module.showCan()) {
            renderCan(poseStack, buffer, light, module.canScale(), limbSwing, limbSwingAmount);
        }
        if (module.showSteve()) {
            renderSteve(poseStack, buffer, light, module, netHeadYaw, headPitch, ageInTicks);
        }
        if (module.showCrystal()) {
            renderCrystal(poseStack, buffer, module, ageInTicks);
        }
        poseStack.popPose();
    }

    // ------------------------------------------------------------------ банка Lit Energy

    private void renderCan(PoseStack ps, MultiBufferSource buffer, int light, float scale, float limbSwing, float limbSwingAmount) {
        ps.pushPose();
        ps.translate(0.0F, 0.33F, 0.125F + CAN_RADIUS * scale + 0.02F);
        ps.mulPose(Axis.ZP.rotationDegrees(Mth.cos(limbSwing * 0.6662F) * limbSwingAmount * 4.0F));
        ps.scale(scale, scale, scale);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(CAN_TEXTURE));
        PoseStack.Pose pose = ps.last();
        Matrix4f mat = pose.pose();
        Matrix3f nrm = pose.normal();
        float top = -CAN_HEIGHT / 2.0F;
        float bottom = CAN_HEIGHT / 2.0F;

        for (int i = 0; i < SEGMENTS; i++) {
            float a0 = i / (float) SEGMENTS * Mth.TWO_PI - Mth.PI;
            float a1 = (i + 1) / (float) SEGMENTS * Mth.TWO_PI - Mth.PI;
            float x0 = -CAN_RADIUS * Mth.sin(a0);
            float z0 = CAN_RADIUS * Mth.cos(a0);
            float x1 = -CAN_RADIUS * Mth.sin(a1);
            float z1 = CAN_RADIUS * Mth.cos(a1);
            float u0 = i / (float) SEGMENTS * 0.75F;
            float u1 = (i + 1) / (float) SEGMENTS * 0.75F;
            float am = (a0 + a1) * 0.5F;
            float nx = -Mth.sin(am);
            float nz = Mth.cos(am);

            vert(vc, mat, nrm, x0, top, z0, u0, 0.0F, 255, 255, 255, 255, light, nx, 0.0F, nz);
            vert(vc, mat, nrm, x0, bottom, z0, u0, 1.0F, 255, 255, 255, 255, light, nx, 0.0F, nz);
            vert(vc, mat, nrm, x1, bottom, z1, u1, 1.0F, 255, 255, 255, 255, light, nx, 0.0F, nz);
            vert(vc, mat, nrm, x1, top, z1, u1, 0.0F, 255, 255, 255, 255, light, nx, 0.0F, nz);

            // кришки: верхня (v 0..0.5) і нижня (v 0.5..1)
            float c0 = 0.875F + Mth.cos(a0) * 0.125F;
            float d0 = Mth.sin(a0);
            float c1 = 0.875F + Mth.cos(a1) * 0.125F;
            float d1 = Mth.sin(a1);
            vert(vc, mat, nrm, 0.0F, top, 0.0F, 0.875F, 0.25F, 255, 255, 255, 255, light, 0.0F, -1.0F, 0.0F);
            vert(vc, mat, nrm, x0, top, z0, c0, 0.25F + d0 * 0.25F, 255, 255, 255, 255, light, 0.0F, -1.0F, 0.0F);
            vert(vc, mat, nrm, x1, top, z1, c1, 0.25F + d1 * 0.25F, 255, 255, 255, 255, light, 0.0F, -1.0F, 0.0F);
            vert(vc, mat, nrm, 0.0F, top, 0.0F, 0.875F, 0.25F, 255, 255, 255, 255, light, 0.0F, -1.0F, 0.0F);

            vert(vc, mat, nrm, 0.0F, bottom, 0.0F, 0.875F, 0.75F, 255, 255, 255, 255, light, 0.0F, 1.0F, 0.0F);
            vert(vc, mat, nrm, x1, bottom, z1, c1, 0.75F + d1 * 0.25F, 255, 255, 255, 255, light, 0.0F, 1.0F, 0.0F);
            vert(vc, mat, nrm, x0, bottom, z0, c0, 0.75F + d0 * 0.25F, 255, 255, 255, 255, light, 0.0F, 1.0F, 0.0F);
            vert(vc, mat, nrm, 0.0F, bottom, 0.0F, 0.875F, 0.75F, 255, 255, 255, 255, light, 0.0F, 1.0F, 0.0F);
        }
        ps.popPose();
    }

    // ------------------------------------------------------------------ Стів на плечі

    private void renderSteve(PoseStack ps, MultiBufferSource buffer, int light, CompanionsModule module,
                             float netHeadYaw, float headPitch, float ageInTicks) {
        float s = module.steveScale();
        float side = module.steveOnLeft() ? 1.0F : -1.0F;

        ps.pushPose();
        ps.translate(side * 0.38F, -0.75F * s + 0.03F, 0.0F);
        ps.mulPose(Axis.YP.rotationDegrees(side * -20.0F));
        ps.scale(s, s, s);

        steve.setAllVisible(true);
        steve.head.yRot = netHeadYaw * DEG_TO_RAD * 0.4F;
        steve.head.xRot = headPitch * DEG_TO_RAD * 0.4F;
        steve.body.xRot = 0.0F;
        steve.rightLeg.xRot = -1.4F;
        steve.leftLeg.xRot = -1.4F;
        steve.rightLeg.yRot = 0.2F;
        steve.leftLeg.yRot = -0.2F;
        steve.rightArm.xRot = Mth.sin(ageInTicks * 0.1F) * 0.12F;
        steve.leftArm.xRot = -Mth.sin(ageInTicks * 0.1F) * 0.12F;
        steve.hat.copyFrom(steve.head);
        steve.jacket.copyFrom(steve.body);
        steve.leftPants.copyFrom(steve.leftLeg);
        steve.rightPants.copyFrom(steve.rightLeg);
        steve.leftSleeve.copyFrom(steve.leftArm);
        steve.rightSleeve.copyFrom(steve.rightArm);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(STEVE_TEXTURE));
        steve.renderToBuffer(ps, vc, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        ps.popPose();
    }

    // ------------------------------------------------------------------ кристал

    private void renderCrystal(PoseStack ps, MultiBufferSource buffer, CompanionsModule module, float ageInTicks) {
        float scale = module.crystalScale();
        float side = module.crystalOnLeft() ? 1.0F : -1.0F;
        int rgb = module.crystalRainbow() ? Theme.rainbow(0.0F) : Theme.accent();
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;

        ps.pushPose();
        ps.translate(side * 0.42F, -0.42F + Mth.sin(ageInTicks * 0.1F) * 0.03F, 0.0F);
        ps.scale(scale, scale, scale);
        ps.mulPose(Axis.YP.rotationDegrees(ageInTicks * 4.0F));

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEXTURE));
        PoseStack.Pose pose = ps.last();
        octahedron(vc, pose.pose(), pose.normal(), 0.0F, 0.0F, 0.0F, 0.07F, 0.12F, r, g, b, LightTexture.FULL_BRIGHT);
        for (int k = 0; k < 3; k++) {
            float angle = ageInTicks * 0.12F + k * Mth.TWO_PI / 3.0F;
            octahedron(vc, pose.pose(), pose.normal(), Mth.cos(angle) * 0.17F, Mth.sin(ageInTicks * 0.15F + k) * 0.05F,
                    Mth.sin(angle) * 0.17F, 0.025F, 0.04F, r, g, b, LightTexture.FULL_BRIGHT);
        }
        ps.popPose();
    }

    private static void octahedron(VertexConsumer vc, Matrix4f mat, Matrix3f nrm, float cx, float cy, float cz,
                                   float radius, float halfHeight, int r, int g, int b, int light) {
        float[][] p = {
                {cx, cy - halfHeight, cz},
                {cx, cy + halfHeight, cz},
                {cx + radius, cy, cz},
                {cx, cy, cz + radius},
                {cx - radius, cy, cz},
                {cx, cy, cz - radius}
        };
        for (int i = 0; i < 4; i++) {
            int a = 2 + i;
            int c = 2 + (i + 1) % 4;
            triangle(vc, mat, nrm, p[0], p[a], p[c], cx, cy, cz, r, g, b, light);
            triangle(vc, mat, nrm, p[1], p[c], p[a], cx, cy, cz, r, g, b, light);
        }
    }

    private static void triangle(VertexConsumer vc, Matrix4f mat, Matrix3f nrm, float[] a, float[] b, float[] c,
                                 float cx, float cy, float cz, int r, int g, int bl, int light) {
        float ux = b[0] - a[0];
        float uy = b[1] - a[1];
        float uz = b[2] - a[2];
        float vx = c[0] - a[0];
        float vy = c[1] - a[1];
        float vz = c[2] - a[2];
        float nx = uy * vz - uz * vy;
        float ny = uz * vx - ux * vz;
        float nz = ux * vy - uy * vx;
        float len = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-6F) {
            return;
        }
        nx /= len;
        ny /= len;
        nz /= len;
        float mx = (a[0] + b[0] + c[0]) / 3.0F - cx;
        float my = (a[1] + b[1] + c[1]) / 3.0F - cy;
        float mz = (a[2] + b[2] + c[2]) / 3.0F - cz;
        if (nx * mx + ny * my + nz * mz < 0.0F) {
            nx = -nx;
            ny = -ny;
            nz = -nz;
        }
        vert(vc, mat, nrm, a[0], a[1], a[2], 0.5F, 0.5F, r, g, bl, 255, light, nx, ny, nz);
        vert(vc, mat, nrm, b[0], b[1], b[2], 0.5F, 0.5F, r, g, bl, 255, light, nx, ny, nz);
        vert(vc, mat, nrm, c[0], c[1], c[2], 0.5F, 0.5F, r, g, bl, 255, light, nx, ny, nz);
        vert(vc, mat, nrm, c[0], c[1], c[2], 0.5F, 0.5F, r, g, bl, 255, light, nx, ny, nz);
    }

    private static void vert(VertexConsumer vc, Matrix4f mat, Matrix3f nrm, float x, float y, float z, float u, float v,
                             int r, int g, int b, int a, int light, float nx, float ny, float nz) {
        vc.vertex(mat, x, y, z)
                .color(r, g, b, a)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(nrm, nx, ny, nz)
                .endVertex();
    }
}

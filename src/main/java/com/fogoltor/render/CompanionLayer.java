package com.fogoltor.render;

import com.fogoltor.core.Fogoltor;
import com.fogoltor.core.Quality;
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
 * Шар рендера гравця: банка Lit Energy (спина або плече), міні-персонаж на плечі та кристал-компаньйон.
 * Малюється лише на вашому персонажі (вид від третьої особи).
 * Система координат моделі: початок - рівень шиї, +y вниз, спина гравця - це +z, ліва сторона - +x.
 */
public final class CompanionLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation CAN_TEXTURE = new ResourceLocation("fogoltor", "textures/entity/lit_energy.png");
    static final ResourceLocation WHITE_TEXTURE = new ResourceLocation("fogoltor", "textures/entity/white.png");
    private static final ResourceLocation STEVE_TEXTURE = new ResourceLocation("textures/entity/player/wide/steve.png");
    private static final ResourceLocation TSUNDERE_TEXTURE = new ResourceLocation("fogoltor", "textures/entity/tsundere.png");
    private static final ResourceLocation TETO_TEXTURE = new ResourceLocation("fogoltor", "textures/entity/teto.png");
    private static final ResourceLocation FEMBOY_TEXTURE = new ResourceLocation("fogoltor", "textures/entity/femboy.png");
    private static final ResourceLocation COSSACK_TEXTURE = new ResourceLocation("fogoltor", "textures/entity/cossack.png");
    private static final int HAIR_COSSACK = 0x261E1C;

    private static final int HAIR_TSUNDERE = 0xF0A032;
    private static final int HAIR_TSUNDERE_TIP = 0xDE8A24;
    private static final int RIBBON_RED = 0xD42838;
    private static final int HAIR_TETO = 0xCD324B;
    private static final int HAIR_TETO_DARK = 0xB0243E;
    private static final int HAIR_FEMBOY = 0xF2ACD4;
    private static final int EAR_PINK = 0xFF8FB8;

    private static final int SEGMENTS = 28;
    private static final float CAN_RADIUS = 0.15F;
    private static final float CAN_HEIGHT = 0.62F;
    private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);
    private static final float[] SIN = new float[SEGMENTS + 1];
    private static final float[] COS = new float[SEGMENTS + 1];

    static {
        for (int i = 0; i <= SEGMENTS; i++) {
            float angle = i / (float) SEGMENTS * Mth.TWO_PI - Mth.PI;
            SIN[i] = Mth.sin(angle);
            COS[i] = Mth.cos(angle);
        }
    }

    private final PlayerModel<AbstractClientPlayer> steve;
    private final Dances.Frame danceFrame = new Dances.Frame();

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

        String canPos = module.canPosition();
        String character = module.character();
        boolean charLeft = module.characterOnLeft();
        // якщо банка і персонаж на одному плечі - персонаж пересідає на інше
        if ((canPos.equals("Left shoulder") && charLeft) || (canPos.equals("Right shoulder") && !charLeft)) {
            charLeft = !charLeft;
        }

        poseStack.pushPose();
        if (player.isCrouching()) {
            poseStack.translate(0.0F, 0.2F, 0.0F);
            poseStack.mulPose(Axis.XP.rotation(0.5F));
        }
        if (!canPos.equals("Off")) {
            renderCan(poseStack, buffer, light, canPos, module, limbSwing, limbSwingAmount);
        }
        if (!character.equals("Off")) {
            renderCharacter(poseStack, buffer, light, character, charLeft, module, netHeadYaw, headPitch, ageInTicks);
        }
        if (module.showCrystal()) {
            renderCrystal(poseStack, buffer, module, ageInTicks);
        }
        poseStack.popPose();
    }

    // ------------------------------------------------------------------ банка Lit Energy

    private void renderCan(PoseStack ps, MultiBufferSource buffer, int light, String position, CompanionsModule module,
                           float limbSwing, float limbSwingAmount) {
        float baseScale = module.canScale();
        float scale = baseScale;
        ps.pushPose();
        if (position.equals("Back")) {
            ps.translate(module.canOffsetX(), 0.33F + module.canOffsetY(), 0.125F + CAN_RADIUS * scale + 0.02F + module.canOffsetZ());
            ps.mulPose(Axis.ZP.rotationDegrees(Mth.cos(limbSwing * 0.6662F) * limbSwingAmount * 4.0F));
        } else {
            // на плечі банка менша і стоїть вертикально на верхній грані плеча
            float side = position.equals("Left shoulder") ? 1.0F : -1.0F;
            scale = baseScale * 0.6F;
            ps.translate(side * (0.40F + module.canOffsetX()), -CAN_HEIGHT * scale / 2.0F + 0.03F + module.canOffsetY(),
                    module.canOffsetZ());
        }
        ps.scale(scale, scale, scale);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(CAN_TEXTURE));
        PoseStack.Pose pose = ps.last();
        Matrix4f mat = pose.pose();
        Matrix3f nrm = pose.normal();
        float top = -CAN_HEIGHT / 2.0F;
        float bottom = CAN_HEIGHT / 2.0F;

        int step = Quality.low() ? 2 : 1;
        for (int i = 0; i < SEGMENTS; i += step) {
            int j = Math.min(SEGMENTS, i + step);
            float x0 = -CAN_RADIUS * SIN[i];
            float z0 = CAN_RADIUS * COS[i];
            float x1 = -CAN_RADIUS * SIN[j];
            float z1 = CAN_RADIUS * COS[j];
            float u0 = i / (float) SEGMENTS * 0.75F;
            float u1 = j / (float) SEGMENTS * 0.75F;
            float nx = -(SIN[i] + SIN[j]) * 0.5F;
            float nz = (COS[i] + COS[j]) * 0.5F;
            float len = Mth.sqrt(nx * nx + nz * nz);
            if (len > 1.0E-4F) {
                nx /= len;
                nz /= len;
            }

            vert(vc, mat, nrm, x0, top, z0, u0, 0.0F, 255, 255, 255, 255, light, nx, 0.0F, nz);
            vert(vc, mat, nrm, x0, bottom, z0, u0, 1.0F, 255, 255, 255, 255, light, nx, 0.0F, nz);
            vert(vc, mat, nrm, x1, bottom, z1, u1, 1.0F, 255, 255, 255, 255, light, nx, 0.0F, nz);
            vert(vc, mat, nrm, x1, top, z1, u1, 0.0F, 255, 255, 255, 255, light, nx, 0.0F, nz);

            // кришки: верхня (v 0..0.5) і нижня (v 0.5..1)
            float c0 = 0.875F + COS[i] * 0.125F;
            float d0 = SIN[i];
            float c1 = 0.875F + COS[j] * 0.125F;
            float d1 = SIN[j];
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

    // ------------------------------------------------------------------ персонажі на плечі

    /** Текстура персонажа за назвою (Steve за замовчуванням). */
    static ResourceLocation textureFor(String name) {
        return switch (name) {
            case "Tsundere" -> TSUNDERE_TEXTURE;
            case "Teto" -> TETO_TEXTURE;
            case "Femboy" -> FEMBOY_TEXTURE;
            case "Cossack" -> COSSACK_TEXTURE;
            default -> STEVE_TEXTURE;
        };
    }

    private void renderCharacter(PoseStack ps, MultiBufferSource buffer, int light, String name, boolean left,
                                 CompanionsModule module, float netHeadYaw, float headPitch, float ageInTicks) {
        float s = module.characterScale();
        float side = left ? 1.0F : -1.0F;
        float sway = Mth.sin(ageInTicks * 0.1F) * 0.12F;

        ps.pushPose();
        // сидить на верхній грані плеча, трохи вище, щоб не тонути в руці
        ps.translate(side * (0.40F + module.characterOffsetX()), -0.75F * s - 0.03F + module.characterOffsetY(),
                module.characterOffsetZ());
        ps.mulPose(Axis.YP.rotationDegrees(side * -20.0F));
        ps.scale(s, s, s);

        // базова поза (скидається щокадру, бо модель спільна для всіх персонажів)
        styleVisibility(steve, name);
        steve.head.yRot = netHeadYaw * DEG_TO_RAD * 0.4F;
        steve.head.xRot = headPitch * DEG_TO_RAD * 0.4F;
        steve.head.zRot = 0.0F;
        steve.body.xRot = 0.0F;
        steve.rightLeg.xRot = -1.4F;
        steve.leftLeg.xRot = -1.4F;
        steve.rightLeg.yRot = 0.2F;
        steve.leftLeg.yRot = -0.2F;
        steve.rightArm.xRot = sway;
        steve.leftArm.xRot = -sway;
        steve.rightArm.yRot = 0.0F;
        steve.leftArm.yRot = 0.0F;
        steve.rightArm.zRot = 0.0F;
        steve.leftArm.zRot = 0.0F;

        ResourceLocation texture = STEVE_TEXTURE;
        if (name.equals("Tsundere")) {
            texture = TSUNDERE_TEXTURE;
            // руки схрещені на грудях
            steve.rightArm.xRot = -0.95F;
            steve.leftArm.xRot = -0.95F;
            steve.rightArm.yRot = -0.52F;
            steve.leftArm.yRot = 0.52F;
            steve.head.zRot = 0.08F * side;
        } else if (name.equals("Teto")) {
            texture = TETO_TEXTURE;
            // махає рукою
            steve.rightArm.xRot = -2.6F + Mth.sin(ageInTicks * 0.35F) * 0.35F;
        } else if (name.equals("Femboy")) {
            texture = FEMBOY_TEXTURE;
            steve.head.zRot = -0.12F * side;
        } else if (name.equals("Cossack")) {
            texture = COSSACK_TEXTURE;
            // руки в боки
            steve.rightArm.zRot = 0.55F;
            steve.leftArm.zRot = -0.55F;
            steve.rightArm.xRot = 0.2F;
            steve.leftArm.xRot = 0.2F;
        }

        if (Dances.shoulderActive()) {
            Dances.apply(steve, Dances.shoulderName(), Dances.shoulderTime(), danceFrame);
            ps.translate(danceFrame.dx, danceFrame.dy, 0.0F);
            ps.mulPose(Axis.YP.rotation(danceFrame.yaw));
        }

        steve.hat.copyFrom(steve.head);
        steve.jacket.copyFrom(steve.body);
        steve.leftPants.copyFrom(steve.leftLeg);
        steve.rightPants.copyFrom(steve.rightLeg);
        steve.leftSleeve.copyFrom(steve.leftArm);
        steve.rightSleeve.copyFrom(steve.rightArm);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        steve.renderToBuffer(ps, vc, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        if (!name.equals("Steve")) {
            ps.pushPose();
            steve.head.translateAndRotate(ps);
            VertexConsumer solid = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEXTURE));
            renderHairExtras(ps.last(), solid, name, light);
            ps.popPose();
        }
        ps.popPose();
    }

    /** Для власних скінів вимикаємо зовнішній шар голови: волосся малюється блоками. */
    static void styleVisibility(PlayerModel<?> model, String name) {
        model.setAllVisible(true);
        model.hat.visible = name.equals("Steve");
    }

    private static int hairColor(String name) {
        return switch (name) {
            case "Tsundere" -> HAIR_TSUNDERE;
            case "Teto" -> HAIR_TETO;
            case "Femboy" -> HAIR_FEMBOY;
            default -> HAIR_COSSACK;
        };
    }

    /**
     * Зачіска з блоків (шапка, потилиця, виски, чубчик), хвостики, дрилі, котячі вушка та оселедець.
     * Координати в пікселях відносно голови (куб голови: x,z від -4 до 4, y від -8 до 0; 1 піксель = 1/16 блока).
     */
    static void renderHairExtras(PoseStack.Pose pose, VertexConsumer vc, String name, int light) {
        int hair = hairColor(name);
        box(vc, pose, 0.0F, -8.55F, 0.0F, 8.8F, 1.3F, 8.8F, hair, light);
        box(vc, pose, 0.0F, -3.9F, 4.2F, 8.8F, 8.6F, 1.4F, hair, light);
        box(vc, pose, 0.0F, -7.3F, -4.2F, 8.8F, 1.8F, 1.0F, hair, light);
        box(vc, pose, 4.2F, -5.7F, 0.6F, 1.0F, 4.6F, 7.0F, hair, light);
        box(vc, pose, -4.2F, -5.7F, 0.6F, 1.0F, 4.6F, 7.0F, hair, light);

        for (int i = 0; i < 2; i++) {
            float sx = i == 0 ? 1.0F : -1.0F;
            if (name.equals("Tsundere")) {
                box(vc, pose, sx * 5.0F, -7.2F, 1.5F, 2.6F, 2.0F, 2.6F, RIBBON_RED, light);
                box(vc, pose, sx * 5.4F, -3.2F, 1.8F, 2.2F, 7.0F, 2.2F, HAIR_TSUNDERE, light);
                box(vc, pose, sx * 5.4F, 1.8F, 1.8F, 2.0F, 4.0F, 2.0F, HAIR_TSUNDERE, light);
                box(vc, pose, sx * 5.4F, 4.8F, 1.8F, 1.5F, 2.2F, 1.5F, HAIR_TSUNDERE_TIP, light);
            } else if (name.equals("Teto")) {
                box(vc, pose, sx * 5.6F, -4.6F, 1.5F, 3.2F, 4.0F, 3.2F, HAIR_TETO, light);
                box(vc, pose, sx * 6.0F, -0.6F, 1.7F, 2.8F, 4.0F, 2.8F, HAIR_TETO_DARK, light);
                box(vc, pose, sx * 6.3F, 3.4F, 1.9F, 2.2F, 4.0F, 2.2F, HAIR_TETO, light);
                box(vc, pose, sx * 6.5F, 6.4F, 2.0F, 1.6F, 3.0F, 1.6F, HAIR_TETO_DARK, light);
            } else if (name.equals("Femboy")) {
                box(vc, pose, sx * 2.6F, -10.0F, -0.5F, 2.8F, 2.4F, 1.2F, HAIR_FEMBOY, light);
                box(vc, pose, sx * 2.6F, -11.6F, -0.5F, 1.6F, 1.4F, 1.0F, HAIR_FEMBOY, light);
                box(vc, pose, sx * 2.6F, -9.9F, -1.2F, 1.4F, 1.5F, 0.4F, EAR_PINK, light);
            }
        }
        if (name.equals("Cossack")) {
            renderCossackExtras(pose, vc, light);
        }
    }

    /** Оселедець козака: чуб на тімені та пасмо, що спадає вбік. */
    private static void renderCossackExtras(PoseStack.Pose pose, VertexConsumer vc, int light) {
        box(vc, pose, 0.0F, -9.8F, 0.5F, 2.4F, 1.8F, 2.4F, HAIR_COSSACK, light);
        box(vc, pose, 3.4F, -7.2F, -0.2F, 1.3F, 3.0F, 1.3F, HAIR_COSSACK, light);
        box(vc, pose, 3.8F, -4.6F, -0.2F, 1.1F, 3.0F, 1.1F, HAIR_COSSACK, light);
        box(vc, pose, 4.0F, -2.2F, -0.2F, 0.9F, 2.2F, 0.9F, HAIR_COSSACK, light);
    }

    /** Суцільний паралелепіпед із центром (cx, cy, cz) і розмірами (sx, sy, sz) у пікселях. */
    private static void box(VertexConsumer vc, PoseStack.Pose pose, float cx, float cy, float cz,
                            float sx, float sy, float sz, int rgb, int light) {
        Matrix4f mat = pose.pose();
        Matrix3f nrm = pose.normal();
        float x0 = (cx - sx / 2.0F) / 16.0F;
        float x1 = (cx + sx / 2.0F) / 16.0F;
        float y0 = (cy - sy / 2.0F) / 16.0F;
        float y1 = (cy + sy / 2.0F) / 16.0F;
        float z0 = (cz - sz / 2.0F) / 16.0F;
        float z1 = (cz + sz / 2.0F) / 16.0F;
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        quad(vc, mat, nrm, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, 1.0F, 0.0F, 0.0F, r, g, b, light);
        quad(vc, mat, nrm, x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0, -1.0F, 0.0F, 0.0F, r, g, b, light);
        quad(vc, mat, nrm, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0.0F, 1.0F, 0.0F, r, g, b, light);
        quad(vc, mat, nrm, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, 0.0F, -1.0F, 0.0F, r, g, b, light);
        quad(vc, mat, nrm, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0.0F, 0.0F, 1.0F, r, g, b, light);
        quad(vc, mat, nrm, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0.0F, 0.0F, -1.0F, r, g, b, light);
    }

    private static void quad(VertexConsumer vc, Matrix4f mat, Matrix3f nrm,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             float nx, float ny, float nz, int r, int g, int b, int light) {
        vert(vc, mat, nrm, ax, ay, az, 0.5F, 0.5F, r, g, b, 255, light, nx, ny, nz);
        vert(vc, mat, nrm, bx, by, bz, 0.5F, 0.5F, r, g, b, 255, light, nx, ny, nz);
        vert(vc, mat, nrm, cx, cy, cz, 0.5F, 0.5F, r, g, b, 255, light, nx, ny, nz);
        vert(vc, mat, nrm, dx, dy, dz, 0.5F, 0.5F, r, g, b, 255, light, nx, ny, nz);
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
        for (int k = 0; k < (Quality.low() ? 0 : 3); k++) {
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

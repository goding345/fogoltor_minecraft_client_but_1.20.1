package com.fogoltor.render;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Процедурні танці для моделі гравця. Кути задаються у системі ModelPart:
 * від'ємний xRot ноги/руки - вперед, додатний zRot правої руки - в сторону;
 * dy < 0 - підйом (стрибок), dy > 0 - присідання.
 */
public final class Dances {
    public static final String[] NAMES = {"Hopak", "Disco", "Robot", "Twirl", "Shuffle", "Wave", "Swing"};

    /** Зміщення та обертання всього тіла (в блоках до масштабування). */
    public static final class Frame {
        public float dx;
        public float dy;
        public float yaw;
    }

    private static String shoulderName = "Hopak";
    private static long shoulderStart;
    private static long shoulderEnd;

    private Dances() {
    }

    // ------------------------------------------------------------------ танець на плечі

    public static void startShoulder(String dance, float seconds) {
        shoulderName = dance;
        shoulderStart = System.currentTimeMillis();
        shoulderEnd = shoulderStart + (long) (seconds * 1000.0F);
    }

    public static boolean shoulderActive() {
        return System.currentTimeMillis() < shoulderEnd;
    }

    public static String shoulderName() {
        return shoulderName;
    }

    public static float shoulderTime() {
        return (System.currentTimeMillis() - shoulderStart) / 1000.0F;
    }

    /** Повертає конкретний танець; для "Random" - випадковий. */
    public static String pick(String setting) {
        if (setting.equals("Random")) {
            return NAMES[ThreadLocalRandom.current().nextInt(NAMES.length)];
        }
        return setting;
    }

    // ------------------------------------------------------------------ анімація

    public static void apply(PlayerModel<?> m, String dance, float t, Frame f) {
        reset(m, f);
        switch (dance) {
            case "Disco" -> disco(m, t, f);
            case "Robot" -> robot(m, t, f);
            case "Twirl" -> twirl(m, t, f);
            case "Shuffle" -> shuffle(m, t, f);
            case "Wave" -> wave(m, t, f);
            case "Swing" -> swing(m, t, f);
            default -> hopak(m, t, f);
        }
    }

    private static void reset(PlayerModel<?> m, Frame f) {
        m.head.xRot = 0.0F;
        m.head.yRot = 0.0F;
        m.head.zRot = 0.0F;
        m.body.xRot = 0.0F;
        m.body.yRot = 0.0F;
        m.body.zRot = 0.0F;
        m.rightArm.xRot = 0.0F;
        m.rightArm.yRot = 0.0F;
        m.rightArm.zRot = 0.0F;
        m.leftArm.xRot = 0.0F;
        m.leftArm.yRot = 0.0F;
        m.leftArm.zRot = 0.0F;
        m.rightLeg.xRot = 0.0F;
        m.rightLeg.yRot = 0.0F;
        m.rightLeg.zRot = 0.0F;
        m.leftLeg.xRot = 0.0F;
        m.leftLeg.yRot = 0.0F;
        m.leftLeg.zRot = 0.0F;
        f.dx = 0.0F;
        f.dy = 0.0F;
        f.yaw = 0.0F;
    }

    /**
     * Гопак: 4 такти стрибків із руками в боки, 4 такти присядки з викидом ніг уперед
     * і схрещеними на грудях руками, 4 такти обертів у стрибку з розведеними руками.
     */
    private static void hopak(PlayerModel<?> m, float t, Frame f) {
        float b = t * 2.4F;
        float cycle = b % 12.0F;
        float s = Mth.sin(Mth.PI * b);
        float kickRight = Math.max(0.0F, s);
        float kickLeft = Math.max(0.0F, -s);

        if (cycle < 4.0F) {
            m.rightArm.zRot = 0.55F;
            m.leftArm.zRot = -0.55F;
            m.rightArm.xRot = 0.25F;
            m.leftArm.xRot = 0.25F;
            m.rightLeg.xRot = -1.35F * kickRight;
            m.leftLeg.xRot = -1.35F * kickLeft;
            f.dy = -0.10F * Math.abs(s);
            m.body.zRot = 0.05F * s;
            m.head.zRot = -0.06F * s;
        } else if (cycle < 8.0F) {
            f.dy = 0.28F;
            m.rightArm.xRot = -0.95F;
            m.leftArm.xRot = -0.95F;
            m.rightArm.yRot = -0.52F;
            m.leftArm.yRot = 0.52F;
            m.rightLeg.xRot = -0.9F - 0.7F * kickRight;
            m.leftLeg.xRot = -0.9F - 0.7F * kickLeft;
            m.rightLeg.zRot = 0.15F;
            m.leftLeg.zRot = -0.15F;
            m.body.xRot = -0.1F;
        } else {
            f.yaw = (cycle - 8.0F) * Mth.PI;
            f.dy = -0.20F * Math.abs(s);
            m.rightArm.zRot = 1.9F;
            m.leftArm.zRot = -1.9F;
            m.rightLeg.xRot = -0.7F * kickRight;
            m.leftLeg.xRot = -0.7F * kickLeft;
            m.rightLeg.zRot = 0.2F;
            m.leftLeg.zRot = -0.2F;
        }
    }

    /** Диско: рука вказує вгору по діагоналі, друга на стегні, зміна кожні 2 такти. */
    private static void disco(PlayerModel<?> m, float t, Frame f) {
        float b = t * 2.0F;
        boolean flip = ((int) Math.floor(b / 2.0F)) % 2 == 0;
        float pulse = Mth.sin(Mth.PI * b);
        float raised = 2.5F + 0.2F * pulse;
        if (flip) {
            m.rightArm.zRot = raised;
            m.rightArm.xRot = -0.25F;
            m.leftArm.zRot = -0.55F;
        } else {
            m.leftArm.zRot = -raised;
            m.leftArm.xRot = -0.25F;
            m.rightArm.zRot = 0.55F;
        }
        m.body.yRot = 0.25F * pulse;
        m.head.zRot = 0.1F * pulse;
        m.rightLeg.xRot = 0.35F * pulse;
        m.leftLeg.xRot = -0.35F * pulse;
        f.dy = -0.03F * Math.abs(pulse);
    }

    /** Робот: різкі кутові пози без плавних переходів. */
    private static void robot(PlayerModel<?> m, float t, Frame f) {
        int step = ((int) Math.floor(t * 3.0F)) % 4;
        switch (step) {
            case 0 -> {
                m.rightArm.xRot = -1.57F;
                m.head.yRot = 0.7F;
                m.body.yRot = 0.4F;
            }
            case 1 -> {
                m.rightArm.zRot = 1.57F;
                m.leftArm.zRot = -1.57F;
                m.head.yRot = -0.7F;
                m.body.yRot = -0.4F;
            }
            case 2 -> {
                m.leftArm.xRot = -1.57F;
                m.rightLeg.xRot = -0.4F;
                m.head.yRot = 0.7F;
                m.body.yRot = 0.4F;
            }
            default -> {
                m.rightArm.xRot = -1.57F;
                m.leftArm.xRot = -1.57F;
                m.leftLeg.xRot = -0.4F;
            }
        }
    }

    /** Піруети з розведеними руками. */
    private static void twirl(PlayerModel<?> m, float t, Frame f) {
        f.yaw = t * Mth.TWO_PI * 1.3F;
        m.rightArm.zRot = 1.5F;
        m.leftArm.zRot = -1.5F;
        m.rightLeg.xRot = -0.3F;
        m.leftLeg.xRot = 0.3F;
        m.head.zRot = 0.1F * Mth.sin(t * Mth.TWO_PI * 2.0F);
        f.dy = -0.08F * Math.abs(Mth.sin(t * Mth.PI * 2.6F));
    }

    /** Швидкий крок із відтяжкою назад. */
    private static void shuffle(PlayerModel<?> m, float t, Frame f) {
        float s = Mth.sin(t * Mth.TWO_PI * 3.0F);
        m.rightLeg.xRot = 0.9F * s;
        m.leftLeg.xRot = -0.9F * s;
        m.rightArm.xRot = -0.9F * s;
        m.leftArm.xRot = 0.9F * s;
        m.body.yRot = 0.2F * s;
        f.dy = -0.05F * Math.abs(s);
        f.dx = 0.06F * s;
    }

    /** Хвиля руками над головою. */
    private static void wave(PlayerModel<?> m, float t, Frame f) {
        float ph = t * Mth.TWO_PI;
        m.rightArm.zRot = 2.3F + 0.4F * Mth.sin(ph);
        m.leftArm.zRot = -2.3F - 0.4F * Mth.sin(ph + 2.2F);
        m.body.zRot = 0.12F * Mth.sin(ph);
        m.body.yRot = 0.3F * Mth.sin(ph * 0.5F);
        m.rightLeg.xRot = 0.2F * Mth.sin(ph * 2.0F);
        m.leftLeg.xRot = -0.2F * Mth.sin(ph * 2.0F);
        f.dy = -0.04F * (1.0F + Mth.sin(ph * 2.0F)) * 0.5F;
    }

    /** Обидві руки хитаються в один бік, стегна рухаються назустріч. */
    private static void swing(PlayerModel<?> m, float t, Frame f) {
        float ph = t * Mth.TWO_PI * 1.2F;
        float s = Mth.sin(ph);
        m.rightArm.xRot = -0.5F;
        m.leftArm.xRot = -0.5F;
        m.rightArm.zRot = 0.4F + 0.9F * s;
        m.leftArm.zRot = 0.9F * s - 0.4F;
        m.body.yRot = -0.5F * s;
        m.rightLeg.xRot = 0.15F;
        m.leftLeg.xRot = -0.15F;
        f.dx = -0.12F * s;
        f.dy = -0.03F * Math.abs(s);
    }
}

package com.fogoltor.core;

/**
 * Адаптивна якість власних візуальних ефектів клієнта: коли FPS нижче цілі, модулі
 * зменшують кількість частинок, деталізацію моделей та декоративні елементи.
 * Рівні: 0 - висока, 1 - середня, 2 - низька. Перехід вниз швидкий, повернення - повільне.
 */
public final class Quality {
    private static boolean adaptive;
    private static int target = 60;
    private static int level;
    private static int worseStreak;
    private static int betterStreak;

    private Quality() {
    }

    public static void configure(boolean enabled, int targetFps) {
        target = targetFps;
        if (!enabled) {
            level = 0;
            worseStreak = 0;
            betterStreak = 0;
        }
        adaptive = enabled;
    }

    /** Викликається раз на секунду з поточним FPS. */
    public static void onFps(int fps) {
        if (!adaptive || fps <= 0) {
            return;
        }
        int desired = fps < target * 0.75F ? 2 : (fps < target * 0.95F ? 1 : 0);
        if (desired > level) {
            betterStreak = 0;
            if (++worseStreak >= 2) {
                level = Math.min(2, level + 1);
                worseStreak = 0;
            }
        } else if (desired < level && fps >= target * 1.05F) {
            worseStreak = 0;
            if (++betterStreak >= 5) {
                level--;
                betterStreak = 0;
            }
        } else {
            worseStreak = 0;
            betterStreak = 0;
        }
    }

    public static int level() {
        return level;
    }

    public static boolean medium() {
        return level >= 1;
    }

    public static boolean low() {
        return level >= 2;
    }

    /** Множник кількості ефектів: 1.0 / 0.6 / 0.3. */
    public static float scale() {
        return level == 0 ? 1.0F : (level == 1 ? 0.6F : 0.3F);
    }
}

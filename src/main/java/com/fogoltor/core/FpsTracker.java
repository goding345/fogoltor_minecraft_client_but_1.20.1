package com.fogoltor.core;

/** Власний лічильник FPS: рахує кадри HUD за секунду. */
public final class FpsTracker {
    private static int frames;
    private static int fps;
    private static long windowStart = System.currentTimeMillis();

    private FpsTracker() {
    }

    public static void frame() {
        frames++;
        long now = System.currentTimeMillis();
        if (now - windowStart >= 1000L) {
            fps = frames;
            frames = 0;
            windowStart = now;
        }
    }

    public static int get() {
        return fps;
    }
}

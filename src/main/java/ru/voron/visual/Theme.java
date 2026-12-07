package ru.voron.visual;

public class Theme {
    public static final int PURPLE = 0xFFB388FF;
    public static final int BLUE = 0xFF5C7CFF;

    /** Анимированный градиент фиолетовый-синий. offset сдвигает фазу. */
    public static int accent(double offset) {
        double t = 0.5 + 0.5 * Math.sin((System.currentTimeMillis() / 1500.0 + offset) * Math.PI * 2);
        return lerp(PURPLE, BLUE, (float) t);
    }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (int) (((a >>> 24) & 255) + ((((b >>> 24) & 255) - ((a >>> 24) & 255)) * t));
        int ar = (int) (((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * t));
        int ag = (int) (((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * t));
        int ab = (int) ((a & 255) + (((b & 255) - (a & 255)) * t));
        return (aa << 24) | (ar << 16) | (ag << 8) | ab;
    }

    public static int withAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0xFFFFFF);
    }
}

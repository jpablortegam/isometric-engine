package com.example.engine.util;

public final class MathUtils {

    private MathUtils() {
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static double lerp(double start, double end, double amount) {
        return start + (end - start) * amount;
    }
}

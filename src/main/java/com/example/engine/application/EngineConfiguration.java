package com.example.engine.application;

public record EngineConfiguration(
    String title,
    int width,
    int height,
    int targetFps,
    int columns,
    int rows,
    int maxHeight
) {

    public static EngineConfiguration defaults() {
        return new EngineConfiguration(
            "Isometric FX - Ultra Optimized Edition",
            1080,
            760,
            60,
            10,
            10,
            6
        );
    }
}

package com.example.engine.renderer.pixelbuffer;

import java.nio.IntBuffer;

public final class PixelSurface {

    private final int width;
    private final int height;
    private final IntBuffer pixels;

    public PixelSurface(int width, int height) {
        this.width = width;
        this.height = height;
        this.pixels = IntBuffer.allocate(width * height);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public IntBuffer pixels() {
        return pixels;
    }
}

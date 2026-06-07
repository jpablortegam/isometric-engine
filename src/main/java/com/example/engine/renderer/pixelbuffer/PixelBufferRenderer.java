package com.example.engine.renderer.pixelbuffer;

import com.example.engine.renderer.RendererBackend;

public final class PixelBufferRenderer implements RendererBackend {

    @Override
    public String name() {
        return "JavaFX PixelBuffer";
    }

    @Override
    public boolean available() {
        return true;
    }

    public void clear(PixelSurface surface, int argb) {
        surface.pixels().clear();
        for (int i = 0; i < surface.width() * surface.height(); i++) {
            surface.pixels().put(argb);
        }
        surface.pixels().flip();
    }
}

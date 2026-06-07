package com.example.engine.renderer.layer;

import com.example.engine.renderer.RenderContext;

public interface RenderLayer {

    void render(RenderContext context);

    default boolean visible() {
        return true;
    }
}

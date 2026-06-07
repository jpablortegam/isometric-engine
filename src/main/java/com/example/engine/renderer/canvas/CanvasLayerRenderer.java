package com.example.engine.renderer.canvas;

import com.example.engine.renderer.RenderContext;
import com.example.engine.renderer.layer.RenderLayer;

public final class CanvasLayerRenderer {

    public void render(RenderLayer layer, RenderContext context) {
        if (layer.visible()) {
            layer.render(context);
        }
    }
}

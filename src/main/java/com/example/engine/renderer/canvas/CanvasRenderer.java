package com.example.engine.renderer.canvas;

import com.example.engine.renderer.RenderContext;
import com.example.engine.renderer.RenderPipeline;
import com.example.engine.renderer.RendererBackend;
import javafx.scene.canvas.Canvas;

public final class CanvasRenderer implements RendererBackend {

    private final Canvas canvas;
    private final RenderPipeline pipeline;

    public CanvasRenderer(Canvas canvas, RenderPipeline pipeline) {
        this.canvas = canvas;
        this.pipeline = pipeline;
    }

    public void render(RenderContext context) {
        pipeline.render(context);
    }

    @Override
    public String name() {
        return "JavaFX Canvas";
    }

    @Override
    public boolean available() {
        return true;
    }

    public Canvas canvas() {
        return canvas;
    }
}

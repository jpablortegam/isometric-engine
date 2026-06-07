package com.example.engine.renderer;

import com.example.engine.core.Disposable;
import com.example.engine.renderer.layer.BackgroundLayer;
import com.example.engine.renderer.layer.HudLayer;
import com.example.engine.renderer.layer.OverlayLayer;
import com.example.engine.renderer.layer.RenderLayer;
import com.example.engine.renderer.layer.TerrainLayer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class RenderPipeline implements Disposable {

    private final List<RenderLayer> layers = new ArrayList<>();

    public RenderPipeline() {
        layers.add(new BackgroundLayer());
        layers.add(new TerrainLayer());
        layers.add(new OverlayLayer());
        layers.add(new HudLayer());
    }

    public void render(RenderContext context) {
        long start = System.nanoTime();
        for (RenderLayer layer : layers) {
            if (layer.visible()) {
                layer.render(context);
            }
        }
        context.renderProfiler().recordRender(System.nanoTime() - start);
        context.dirtyRegions().clear();
    }

    public List<RenderLayer> layers() {
        return Collections.unmodifiableList(layers);
    }

    @Override
    public void dispose() {
        layers.clear();
    }
}

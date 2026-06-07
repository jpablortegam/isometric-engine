package com.example.engine.renderer.layer;

import com.example.engine.renderer.RenderContext;

public final class BackgroundLayer implements RenderLayer {

    @Override
    public void render(RenderContext context) {
        context.graphics().setFill(context.palette().backgroundGradient());
        context.graphics().fillRect(0.0, 0.0, context.width(), context.height());
        context.starField().render(context.graphics(), context.palette(), context.width(), context.height());
    }
}

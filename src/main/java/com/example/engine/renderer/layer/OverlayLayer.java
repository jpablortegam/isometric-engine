package com.example.engine.renderer.layer;

import com.example.engine.renderer.RenderContext;

public final class OverlayLayer implements RenderLayer {

    private final double[] xPoints = new double[4];
    private final double[] yPoints = new double[4];

    @Override
    public void render(RenderContext context) {
        if (!context.selection().hasHover()) {
            return;
        }

        int hoverX = context.selection().hoverX();
        int hoverY = context.selection().hoverY();
        int radius = context.brush().radius();
        int radiusSquared = radius * radius;

        context.graphics().setStroke(context.palette().brushStroke());

        for (int x = Math.max(0, hoverX - radius); x <= Math.min(context.tileMap().columns() - 1, hoverX + radius); x++) {
            for (int y = Math.max(0, hoverY - radius); y <= Math.min(context.tileMap().rows() - 1, hoverY + radius); y++) {
                int dx = x - hoverX;
                int dy = y - hoverY;
                if (dx * dx + dy * dy > radiusSquared) {
                    continue;
                }

                int base = context.tileMap().index(x, y) * 4;
                copy4(context.geometry().topX(), base, xPoints);
                copy4(context.geometry().topY(), base, yPoints);
                context.graphics().setLineWidth((x == hoverX && y == hoverY) ? 2.5 : 1.2);
                context.graphics().strokePolygon(xPoints, yPoints, 4);
            }
        }
    }

    private void copy4(double[] source, int offset, double[] target) {
        target[0] = source[offset];
        target[1] = source[offset + 1];
        target[2] = source[offset + 2];
        target[3] = source[offset + 3];
    }
}

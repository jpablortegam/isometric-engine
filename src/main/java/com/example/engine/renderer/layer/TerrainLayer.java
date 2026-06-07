package com.example.engine.renderer.layer;

import com.example.engine.renderer.RenderContext;
import com.example.engine.util.MathUtils;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public final class TerrainLayer implements RenderLayer {

    private final double[] topX = new double[4];
    private final double[] topY = new double[4];
    private final double[] sideX = new double[4];
    private final double[] sideY = new double[4];
    private double viewW;
    private double viewH;

    @Override
    public void render(RenderContext context) {
        viewW = context.width();
        viewH = context.height();
        double[] cTopX = context.geometry().topX();
        double[] cTopY = context.geometry().topY();
        double[] cSideH = context.geometry().sideHeightRef();
        for (int tileIndex : context.depthManager().sortedTileIndices()) {
            int base = tileIndex * 4;
            double a = cTopX[base], b = cTopX[base + 1], c = cTopX[base + 2], d = cTopX[base + 3];
            double minX = Math.min(Math.min(a, b), Math.min(c, d));
            if (minX > viewW) continue;
            double maxX = Math.max(Math.max(a, b), Math.max(c, d));
            if (maxX < 0) continue;
            double ea = cTopY[base], eb = cTopY[base + 1], ec = cTopY[base + 2], ed = cTopY[base + 3];
            double minY = Math.min(Math.min(ea, eb), Math.min(ec, ed));
            if (minY > viewH) continue;
            double maxY = Math.max(Math.max(ea, eb), Math.max(ec, ed)) + cSideH[tileIndex];
            if (maxY < 0) continue;
            renderTile(context, tileIndex);
        }
    }

    private void renderTile(RenderContext context, int tileIndex) {
        GraphicsContext graphics = context.graphics();
        int gx = context.tileMap().tileX(tileIndex);
        int gy = context.tileMap().tileY(tileIndex);
        int paletteIndex = MathUtils.clamp(
            context.tileMap().heightAtIndex(tileIndex),
            0,
            context.palette().paletteCount() - 1
        );
        int base = tileIndex * 4;

        boolean hovered = context.selection().isHovered(gx, gy);
        boolean selected = context.selection().isSelected(gx, gy);
        double pulseAlpha = selectedPulse(context, selected);
        double popAlpha = MathUtils.clamp(context.tileMap().popAnimationAtIndex(tileIndex), 0.0, 1.0);

        for (int face = 0; face < 4; face++) {
            if (context.geometry().topX()[base + ((face + 1) & 3)] >= context.geometry().topX()[base + face]) {
                continue;
            }
            int sideBase = (tileIndex * 4 + face) * 4;
            copy4(context.geometry().sideX(), sideBase, sideX);
            copy4(context.geometry().sideY(), sideBase, sideY);
            graphics.setFill(context.palette().sideGradient(paletteIndex, face + 1));
            graphics.fillPolygon(sideX, sideY, 4);
            graphics.setStroke(context.palette().strokeNormal());
            graphics.setLineWidth(1.0);
            graphics.strokePolygon(sideX, sideY, 4);
        }

        copy4(context.geometry().topX(), base, topX);
        copy4(context.geometry().topY(), base, topY);

        Color topColor;
        if (popAlpha > 0.0 || pulseAlpha > 0.0 || hovered) {
            double mix = popAlpha > 0.0 ? popAlpha * 0.66 : (pulseAlpha > 0.0 ? pulseAlpha : 0.28);
            topColor = context.palette().blendedTopColor(paletteIndex, mix, pulseAlpha > 0.0);
        } else {
            topColor = context.palette().topColor(paletteIndex);
        }

        graphics.setFill(topColor);
        graphics.fillPolygon(topX, topY, 4);

        if (hovered || selected) {
            graphics.setLineWidth(selected ? 2.2 : 2.0);
            graphics.setStroke(Color.WHITE);
        } else {
            graphics.setLineWidth(1.0);
            graphics.setStroke(context.palette().strokeNormal());
        }
        graphics.strokePolygon(topX, topY, 4);
    }

    private double selectedPulse(RenderContext context, boolean selected) {
        if (!selected) {
            return 0.0;
        }
        long elapsed = context.nowMillis() - context.selection().selectedAtMillis();
        double t = Math.min(1.0, elapsed / 420.0);
        return MathUtils.clamp(Math.abs(Math.sin(t * Math.PI * 3.0)) * (1.0 - t) * 0.42, 0.0, 1.0);
    }

    private void copy4(double[] source, int offset, double[] target) {
        target[0] = source[offset];
        target[1] = source[offset + 1];
        target[2] = source[offset + 2];
        target[3] = source[offset + 3];
    }
}

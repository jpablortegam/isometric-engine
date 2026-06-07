package com.example.engine.renderer.layer;

import com.example.engine.renderer.RenderContext;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public final class HudLayer implements RenderLayer {

    private int lastFps = -1;
    private double lastFrameMs = -1.0;
    private double lastRenderMs = -1.0;
    private double lastZoom = -1.0;
    private double lastAngleDeg = -1.0;
    private int lastHoverX = Integer.MIN_VALUE;
    private int lastHoverY = Integer.MIN_VALUE;
    private int lastHoverH = -1;
    private int lastSelX = Integer.MIN_VALUE;
    private int lastSelY = Integer.MIN_VALUE;
    private int lastSelH = -1;
    private int lastBrushRad = -1;
    private boolean lastAutoRot = false;
    private long lastMemMb = -1L;

    private String cachedFps = "";
    private String cachedFrame = "";
    private String cachedRender = "";
    private String cachedZoom = "";
    private String cachedAngle = "";
    private String cachedHover = "-";
    private String cachedSelected = "-";
    private String cachedBrush = "";
    private String cachedAutoRot = "";
    private String cachedMem = "";

    @Override
    public void render(RenderContext context) {
        GraphicsContext graphics = context.graphics();
        final double x = 14.0;
        final double y = 14.0;
        final double width = 350.0;
        final double height = 390.0;
        final double corner = 16.0;

        graphics.setFill(Color.rgb(6, 10, 20, 0.92));
        graphics.fillRoundRect(x, y, width, height, corner, corner);

        graphics.setStroke(Color.rgb(40, 100, 255, 0.25));
        graphics.setLineWidth(1.2);
        graphics.strokeRoundRect(x, y, width, height, corner, corner);

        graphics.setFill(Color.web("#46C896"));
        graphics.fillRoundRect(x, y, width, 4.0, 4.0, 4.0);

        double col = x + 14.0;
        double cursorY = y + 22.0;

        graphics.setFont(context.palette().hudBold());
        graphics.setFill(Color.web("#78FFB9"));
        graphics.fillText("ISOMETRICA", col, cursorY);
        graphics.setFont(context.palette().hudNormal());
        graphics.setFill(Color.rgb(60, 140, 100, 0.7));
        graphics.fillText("v3 - engine pipeline", col + 112.0, cursorY);
        cursorY += 14.0;

        graphics.setStroke(Color.rgb(40, 100, 200, 0.35));
        graphics.setLineWidth(1.0);
        graphics.strokeLine(col, cursorY, x + width - 14.0, cursorY);
        cursorY += 12.0;

        sectionLabel("NAVEGACION", col, cursorY, graphics, context);
        cursorY += 16.0;
        hudRow("rot", "[Q / E]", "rotar camara", false, col, cursorY, graphics, context);
        cursorY += 15.0;
        hudRow("pan", "[W A S D]", "mover camara", false, col, cursorY, graphics, context);
        cursorY += 15.0;
        hudRow("drag", "[Mid-Drag]", "arrastrar mapa", false, col, cursorY, graphics, context);
        cursorY += 15.0;
        hudRow("zoom", "[Wheel]", "zoom al cursor", false, col, cursorY, graphics, context);
        cursorY += 15.0;
        boolean autoRot = context.camera().autoRotate();
        if (autoRot != lastAutoRot) {
            lastAutoRot = autoRot;
            cachedAutoRot = "auto-rotar: " + (autoRot ? "ON" : "OFF");
        }
        hudRow("auto", "[Space]", cachedAutoRot, autoRot, col, cursorY, graphics, context);
        cursorY += 16.0;

        graphics.strokeLine(col, cursorY, x + width - 14.0, cursorY);
        cursorY += 12.0;

        sectionLabel("EDICION", col, cursorY, graphics, context);
        cursorY += 16.0;
        hudRow("paint", "[Click / Drag]", "Izq(+)  Der(-)", false, col, cursorY, graphics, context);
        cursorY += 15.0;
        int brushRad = context.brush().radius();
        if (brushRad != lastBrushRad) {
            lastBrushRad = brushRad;
            cachedBrush = "brush radius: " + brushRad;
        }
        hudRow("brush", "[[ / ]]", cachedBrush, false, col, cursorY, graphics, context);
        cursorY += 15.0;
        hudRow("undo", "[Ctrl+Z / Y]", "undo / redo", false, col, cursorY, graphics, context);
        cursorY += 15.0;
        hudRow("tools", "[G] [F] [T]", "random / flat / smooth", false, col, cursorY, graphics, context);
        cursorY += 15.0;
        hudRow("reset", "[ESC]", "reset escena", false, col, cursorY, graphics, context);
        cursorY += 16.0;

        graphics.strokeLine(col, cursorY, x + width - 14.0, cursorY);
        cursorY += 12.0;

        double angleDeg = ((Math.toDegrees(context.camera().angle()) % 360.0) + 360.0) % 360.0;
        double zoom = context.camera().zoom();
        if (Math.abs(zoom - lastZoom) > 0.001) {
            lastZoom = zoom;
            cachedZoom = String.format("%.2f x", zoom);
        }
        if (Math.abs(angleDeg - lastAngleDeg) > 0.01) {
            lastAngleDeg = angleDeg;
            cachedAngle = String.format("%05.1f deg", angleDeg);
        }

        if (context.selection().hasHover()) {
            int hx = context.selection().hoverX();
            int hy = context.selection().hoverY();
            int hh = context.tileMap().heightAt(hx, hy);
            if (hx != lastHoverX || hy != lastHoverY || hh != lastHoverH) {
                lastHoverX = hx;
                lastHoverY = hy;
                lastHoverH = hh;
                cachedHover = String.format("(%d, %d)  h=%d", hx, hy, hh);
            }
        } else {
            if (lastHoverX != Integer.MIN_VALUE) {
                lastHoverX = Integer.MIN_VALUE;
                cachedHover = "-";
            }
        }

        if (context.selection().selectedX() >= 0) {
            int sx = context.selection().selectedX();
            int sy = context.selection().selectedY();
            int sh = context.tileMap().heightAt(sx, sy);
            if (sx != lastSelX || sy != lastSelY || sh != lastSelH) {
                lastSelX = sx;
                lastSelY = sy;
                lastSelH = sh;
                cachedSelected = String.format("(%d, %d)  h=%d", sx, sy, sh);
            }
        } else {
            if (lastSelX != Integer.MIN_VALUE) {
                lastSelX = Integer.MIN_VALUE;
                cachedSelected = "-";
            }
        }

        int fps = context.fpsCounter().fps();
        if (fps != lastFps) {
            lastFps = fps;
            cachedFps = String.valueOf(fps);
        }
        double frameMs = context.renderProfiler().frameMillis();
        if (Math.abs(frameMs - lastFrameMs) > 0.001) {
            lastFrameMs = frameMs;
            cachedFrame = String.format("%.2f ms", frameMs);
        }
        double renderMs = context.renderProfiler().renderMillis();
        if (Math.abs(renderMs - lastRenderMs) > 0.001) {
            lastRenderMs = renderMs;
            cachedRender = String.format("%.2f ms", renderMs);
        }
        long memMb = context.memoryProfiler().usedMegabytes();
        if (memMb != lastMemMb) {
            lastMemMb = memMb;
            cachedMem = memMb + " MB";
        }

        infoRow("zoom", cachedZoom, col, cursorY, graphics, context);
        cursorY += 15.0;
        infoRow("angulo", cachedAngle, col, cursorY, graphics, context);
        cursorY += 15.0;
        infoRow("hover", cachedHover, col, cursorY, graphics, context);
        cursorY += 15.0;
        infoRow("selec", cachedSelected, col, cursorY, graphics, context);
        cursorY += 15.0;
        infoRow("fps", cachedFps, col, cursorY, graphics, context);
        cursorY += 15.0;
        infoRow("frame", cachedFrame, col, cursorY, graphics, context);
        cursorY += 15.0;
        infoRow("render", cachedRender, col, cursorY, graphics, context);
        cursorY += 15.0;
        infoRow("mem", cachedMem, col, cursorY, graphics, context);
    }

    private void sectionLabel(String label, double x, double y, GraphicsContext graphics, RenderContext context) {
        graphics.setFont(context.palette().hudNormal());
        graphics.setFill(Color.rgb(60, 130, 200, 0.55));
        graphics.fillText(label, x, y);
    }

    private void hudRow(String icon, String key, String desc, boolean highlight, double x, double y, GraphicsContext graphics, RenderContext context) {
        graphics.setFont(context.palette().hudNormal());
        graphics.setFill(Color.rgb(70, 200, 140, 0.55));
        graphics.fillText(icon, x, y);
        graphics.setFill(Color.web("#C8E4FF"));
        graphics.setFont(context.palette().hudBold());
        graphics.fillText(key, x + 42.0, y);
        graphics.setFont(context.palette().hudNormal());
        graphics.setFill(highlight ? Color.web("#46FF91") : Color.rgb(140, 200, 175, 0.75));
        graphics.fillText(desc, x + 130.0, y);
    }

    private void infoRow(String label, String value, double x, double y, GraphicsContext graphics, RenderContext context) {
        graphics.setFont(context.palette().hudNormal());
        graphics.setFill(Color.rgb(80, 160, 160, 0.6));
        graphics.fillText(label, x, y);
        graphics.setFont(context.palette().hudBold());
        graphics.setFill(Color.web("#64E4FF"));
        graphics.fillText(value, x + 72.0, y);
    }
}

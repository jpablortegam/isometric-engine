package com.example.engine.profiler;

public final class RenderProfiler {

    private long frameStartNanos;
    private long lastFrameNanos;
    private long lastRenderNanos;

    public void beginFrame(long nowNanos) {
        frameStartNanos = nowNanos;
    }

    public void endFrame(long nowNanos) {
        lastFrameNanos = nowNanos - frameStartNanos;
    }

    public void recordRender(long renderNanos) {
        lastRenderNanos = renderNanos;
    }

    public double frameMillis() {
        return lastFrameNanos / 1_000_000.0;
    }

    public double renderMillis() {
        return lastRenderNanos / 1_000_000.0;
    }
}

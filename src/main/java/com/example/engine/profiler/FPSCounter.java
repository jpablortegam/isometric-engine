package com.example.engine.profiler;

public final class FPSCounter {

    private int frames;
    private long lastSampleNanos;
    private int fps;

    public void frame(long nowNanos) {
        if (lastSampleNanos == 0L) {
            lastSampleNanos = nowNanos;
        }
        frames++;
        if (nowNanos - lastSampleNanos >= 1_000_000_000L) {
            fps = frames;
            frames = 0;
            lastSampleNanos = nowNanos;
        }
    }

    public int fps() {
        return fps;
    }
}

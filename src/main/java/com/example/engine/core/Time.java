package com.example.engine.core;

public final class Time {

    private long lastTickNanos;
    private double deltaSeconds = 1.0 / 60.0;

    public void tick(long nowNanos) {
        if (lastTickNanos == 0L) {
            lastTickNanos = nowNanos;
            return;
        }
        deltaSeconds = Math.min(0.1, (nowNanos - lastTickNanos) / 1_000_000_000.0);
        lastTickNanos = nowNanos;
    }

    public double deltaSeconds() {
        return deltaSeconds;
    }
}

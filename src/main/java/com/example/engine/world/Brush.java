package com.example.engine.world;

public final class Brush {

    private int radius;

    public int radius() {
        return radius;
    }

    public void increase() {
        radius = Math.min(4, radius + 1);
    }

    public void decrease() {
        radius = Math.max(0, radius - 1);
    }
}

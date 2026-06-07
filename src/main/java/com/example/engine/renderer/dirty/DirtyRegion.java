package com.example.engine.renderer.dirty;

public record DirtyRegion(
    double x,
    double y,
    double width,
    double height
) {

    public boolean intersects(DirtyRegion other) {
        return x < other.x + other.width
            && x + width > other.x
            && y < other.y + other.height
            && y + height > other.y;
    }
}

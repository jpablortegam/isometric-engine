package com.example.engine.camera;

import com.example.engine.util.MathUtils;

public final class Camera {

    private double x = 540.0;
    private double y = 220.0;
    private double zoom = 1.0;
    private double angle;
    private double targetAngle;
    private double cos = 1.0;
    private double sin;
    private boolean autoRotate;

    public void update(double deltaSeconds) {
        if (autoRotate) {
            targetAngle += 0.008 * deltaSeconds * 60.0;
        }

        double diff = targetAngle - angle;
        diff -= Math.floor(diff / (2.0 * Math.PI) + 0.5) * 2.0 * Math.PI;
        angle += diff * 0.12;
        cos = Math.cos(angle);
        sin = Math.sin(angle);
    }

    public void rotate(double radians) {
        targetAngle += radians;
    }

    public void translate(double deltaX, double deltaY) {
        x += deltaX;
        y += deltaY;
    }

    public void zoomAt(double factor, double pivotX, double pivotY) {
        double oldZoom = zoom;
        zoom = MathUtils.clamp(zoom * factor, 0.35, 3.0);
        double ratio = zoom / oldZoom;
        x = pivotX - (pivotX - x) * ratio;
        y = pivotY - (pivotY - y) * ratio;
    }

    public void reset() {
        x = 540.0;
        y = 220.0;
        zoom = 1.0;
        angle = 0.0;
        targetAngle = 0.0;
        cos = 1.0;
        sin = 0.0;
        autoRotate = false;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double zoom() {
        return zoom;
    }

    public double angle() {
        return angle;
    }

    public double targetAngle() {
        return targetAngle;
    }

    public double cos() {
        return cos;
    }

    public double sin() {
        return sin;
    }

    public boolean autoRotate() {
        return autoRotate;
    }

    public void toggleAutoRotate() {
        autoRotate = !autoRotate;
    }
}

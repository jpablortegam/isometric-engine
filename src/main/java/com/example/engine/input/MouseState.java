package com.example.engine.input;

public final class MouseState {

    private double x;
    private double y;
    private double lastX;
    private double lastY;
    private int dragButton = -1;

    public void move(double x, double y) {
        lastX = this.x;
        lastY = this.y;
        this.x = x;
        this.y = y;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double deltaX() {
        return x - lastX;
    }

    public double deltaY() {
        return y - lastY;
    }

    public int dragButton() {
        return dragButton;
    }

    public void setDragButton(int dragButton) {
        this.dragButton = dragButton;
    }
}

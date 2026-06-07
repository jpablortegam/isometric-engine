package com.example.engine.world;

public final class SelectionState {

    private int hoverX = -1;
    private int hoverY = -1;
    private int selectedX = -1;
    private int selectedY = -1;
    private long selectedAtMillis;

    public void hover(int x, int y) {
        hoverX = x;
        hoverY = y;
    }

    public void clearHover() {
        hoverX = -1;
        hoverY = -1;
    }

    public void clear() {
        hoverX = -1;
        hoverY = -1;
        selectedX = -1;
        selectedY = -1;
        selectedAtMillis = 0L;
    }

    public void select(int x, int y, long nowMillis) {
        selectedX = x;
        selectedY = y;
        selectedAtMillis = nowMillis;
    }

    public boolean hasHover() {
        return hoverX >= 0 && hoverY >= 0;
    }

    public boolean isHovered(int x, int y) {
        return hoverX == x && hoverY == y;
    }

    public boolean isSelected(int x, int y) {
        return selectedX == x && selectedY == y;
    }

    public int hoverX() {
        return hoverX;
    }

    public int hoverY() {
        return hoverY;
    }

    public int selectedX() {
        return selectedX;
    }

    public int selectedY() {
        return selectedY;
    }

    public long selectedAtMillis() {
        return selectedAtMillis;
    }
}

package com.example.engine.world;

import java.util.Arrays;

public final class HeightMap {

    private final int width;
    private final int height;
    private final int[] values;

    public HeightMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.values = new int[width * height];
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int size() {
        return values.length;
    }

    public int get(int x, int y) {
        return values[index(x, y)];
    }

    public int getByIndex(int index) {
        return values[index];
    }

    public void set(int x, int y, int value) {
        values[index(x, y)] = value;
    }

    public void setByIndex(int index, int value) {
        values[index] = value;
    }

    public int[] snapshot() {
        return Arrays.copyOf(values, values.length);
    }

    public void restore(int[] snapshot) {
        System.arraycopy(snapshot, 0, values, 0, values.length);
    }

    public int index(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            throw new IndexOutOfBoundsException("HeightMap coordinate out of bounds");
        }
        return x * height + y;
    }
}

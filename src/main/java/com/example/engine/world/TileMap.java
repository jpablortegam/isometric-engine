package com.example.engine.world;

import com.example.engine.renderer.dirty.DirtyRegionTracker;
import com.example.engine.util.MathUtils;
import java.util.Random;

public final class TileMap {

    public static final double TILE_WIDTH = 64.0;
    public static final double TILE_HEIGHT = 32.0;
    public static final double TILE_Z = 22.0;

    private final int columns;
    private final int rows;
    private final int maxHeight;
    private final HeightMap heights;
    private final double[] smoothHeights;
    private final double[] popAnimation;
    private final long[] popStartMillis;

    public TileMap(int columns, int rows, int maxHeight) {
        this.columns = columns;
        this.rows = rows;
        this.maxHeight = maxHeight;
        this.heights = new HeightMap(columns, rows);
        this.smoothHeights = new double[columns * rows];
        this.popAnimation = new double[columns * rows];
        this.popStartMillis = new long[columns * rows];
    }

    public void update(double deltaSeconds, long nowMillis) {
        for (int i = 0; i < tileCount(); i++) {
            double delta = heights.getByIndex(i) - smoothHeights[i];
            double speed = (heights.getByIndex(i) == 0 && smoothHeights[i] < 1.0) ? 0.35 : 0.18;
            smoothHeights[i] += delta * speed * deltaSeconds * 60.0;

            if (popAnimation[i] > 0.001) {
                long elapsed = nowMillis - popStartMillis[i];
                popAnimation[i] = Math.max(0.0, 1.0 - elapsed / 400.0);
            }
        }
    }

    public boolean modify(int centerX, int centerY, int delta, int brushRadius, long nowMillis) {
        boolean changed = false;
        int radiusSquared = brushRadius * brushRadius;
        int minX = Math.max(0, centerX - brushRadius);
        int maxX = Math.min(columns - 1, centerX + brushRadius);
        int minY = Math.max(0, centerY - brushRadius);
        int maxY = Math.min(rows - 1, centerY + brushRadius);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                int dx = x - centerX;
                int dy = y - centerY;
                if (dx * dx + dy * dy > radiusSquared) {
                    continue;
                }

                int index = index(x, y);
                int oldHeight = heights.getByIndex(index);
                int newHeight = MathUtils.clamp(oldHeight + delta, 0, maxHeight);
                if (oldHeight != newHeight) {
                    heights.setByIndex(index, newHeight);
                    popAnimation[index] = 1.0;
                    popStartMillis[index] = nowMillis;
                    changed = true;
                }
            }
        }
        return changed;
    }

    public void setHeightByIndex(int index, int height) {
        heights.setByIndex(index, MathUtils.clamp(height, 0, maxHeight));
    }

    public void flatten() {
        for (int i = 0; i < tileCount(); i++) {
            heights.setByIndex(i, 0);
        }
    }

    public void randomize(Random random) {
        for (int i = 0; i < tileCount(); i++) {
            heights.setByIndex(i, random.nextInt(maxHeight + 1));
        }
    }

    public void smooth() {
        int[] temp = heights.snapshot();
        for (int x = 0; x < columns; x++) {
            for (int y = 0; y < rows; y++) {
                int sum = 0;
                int count = 0;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        int nx = x + dx;
                        int ny = y + dy;
                        if (nx >= 0 && ny >= 0 && nx < columns && ny < rows) {
                            sum += heightAt(nx, ny);
                            count++;
                        }
                    }
                }
                temp[index(x, y)] = MathUtils.clamp((int) Math.round(sum / (double) count), 0, maxHeight);
            }
        }
        heights.restore(temp);
    }

    public void restore(int[] snapshot, boolean snapAnimation) {
        heights.restore(snapshot);
        if (snapAnimation) {
            for (int i = 0; i < tileCount(); i++) {
                smoothHeights[i] = heights.getByIndex(i);
                popAnimation[i] = 0.0;
            }
        }
    }

    public void syncAnimationToHeights() {
        for (int i = 0; i < tileCount(); i++) {
            smoothHeights[i] = heights.getByIndex(i);
            popAnimation[i] = 0.0;
        }
    }

    public void markFullDirty(DirtyRegionTracker dirtyRegions) {
        dirtyRegions.markFull();
    }

    public int columns() {
        return columns;
    }

    public int rows() {
        return rows;
    }

    public int maxHeight() {
        return maxHeight;
    }

    public int tileCount() {
        return columns * rows;
    }

    public int index(int x, int y) {
        return heights.index(x, y);
    }

    public int tileX(int index) {
        return index / rows;
    }

    public int tileY(int index) {
        return index % rows;
    }

    public int heightAt(int x, int y) {
        return heights.get(x, y);
    }

    public int heightAtIndex(int index) {
        return heights.getByIndex(index);
    }

    public double smoothHeightAtIndex(int index) {
        return smoothHeights[index];
    }

    public double popAnimationAtIndex(int index) {
        return popAnimation[index];
    }

    public int[] snapshot() {
        return heights.snapshot();
    }

}

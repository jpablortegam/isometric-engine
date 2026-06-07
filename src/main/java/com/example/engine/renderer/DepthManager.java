package com.example.engine.renderer;

import com.example.engine.camera.Camera;
import com.example.engine.world.TileMap;

public final class DepthManager {

    private final int[] sortedTileIndices;
    private final double[] tileDepths;
    private double lastAngle = Double.NaN;
    private boolean dirty = true;

    public DepthManager(int tileCount) {
        sortedTileIndices = new int[tileCount];
        tileDepths = new double[tileCount];
        for (int i = 0; i < tileCount; i++) {
            sortedTileIndices[i] = i;
        }
    }

    public void markDirty() {
        dirty = true;
    }

    public void update(TileMap tileMap, Camera camera) {
        if (!dirty && Math.abs(camera.angle() - lastAngle) < 0.0001) {
            return;
        }

        int n = tileMap.tileCount();
        for (int i = 0; i < n; i++) {
            int gx = tileMap.tileX(i);
            int gy = tileMap.tileY(i);
            double dx = (gx + 0.5) - tileMap.columns() / 2.0;
            double dy = (gy + 0.5) - tileMap.rows() / 2.0;
            tileDepths[i] = dx * camera.cos() - dy * camera.sin() + dx * camera.sin() + dy * camera.cos();
        }

        for (int gap = n / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i++) {
                int temp = sortedTileIndices[i];
                double tempDepth = tileDepths[temp];
                int j = i;
                while (j >= gap && tileDepths[sortedTileIndices[j - gap]] > tempDepth) {
                    sortedTileIndices[j] = sortedTileIndices[j - gap];
                    j -= gap;
                }
                sortedTileIndices[j] = temp;
            }
        }

        lastAngle = camera.angle();
        dirty = false;
    }

    public int[] sortedTileIndices() {
        return sortedTileIndices;
    }
}

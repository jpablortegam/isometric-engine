package com.example.engine.renderer.cache;

import com.example.engine.camera.Camera;
import com.example.engine.spatial.Bounds;
import com.example.engine.spatial.SpatialHashGrid;
import com.example.engine.world.TileMap;

public final class GeometryCache {

    private final double[] topX;
    private final double[] topY;
    private final double[] sideX;
    private final double[] sideY;
    private final double[] sideHeight;
    private final SpatialHashGrid<Integer> spatialIndex = new SpatialHashGrid<>(96.0);

    public GeometryCache(int tileCount) {
        topX = new double[tileCount * 4];
        topY = new double[tileCount * 4];
        sideX = new double[tileCount * 16];
        sideY = new double[tileCount * 16];
        sideHeight = new double[tileCount];
    }

    public void rebuild(TileMap tileMap, Camera camera) {
        spatialIndex.clear();

        double tw = TileMap.TILE_WIDTH * camera.zoom();
        double th = TileMap.TILE_HEIGHT * camera.zoom();
        double tz = TileMap.TILE_Z * camera.zoom();
        double cx = tileMap.columns() / 2.0;
        double cy = tileMap.rows() / 2.0;

        for (int i = 0; i < tileMap.tileCount(); i++) {
            int gx = tileMap.tileX(i);
            int gy = tileMap.tileY(i);
            double gh = tileMap.smoothHeightAtIndex(i);
            double sh = (gh + 1.0) * tz;
            int base = i * 4;

            project(gx, gy, gh, cx, cy, tw, th, tz, camera, topX, topY, base);
            project(gx + 1, gy, gh, cx, cy, tw, th, tz, camera, topX, topY, base + 1);
            project(gx + 1, gy + 1, gh, cx, cy, tw, th, tz, camera, topX, topY, base + 2);
            project(gx, gy + 1, gh, cx, cy, tw, th, tz, camera, topX, topY, base + 3);

            sideHeight[i] = sh;
            for (int f = 0; f < 4; f++) {
                int next = base + ((f + 1) & 3);
                int sideBase = (i * 4 + f) * 4;
                sideX[sideBase] = topX[base + f];
                sideY[sideBase] = topY[base + f];
                sideX[sideBase + 1] = topX[next];
                sideY[sideBase + 1] = topY[next];
                sideX[sideBase + 2] = topX[next];
                sideY[sideBase + 2] = topY[next] + sh;
                sideX[sideBase + 3] = topX[base + f];
                sideY[sideBase + 3] = topY[base + f] + sh;
            }

            spatialIndex.insert(boundsFor(i), i);
        }
    }

    public double[] topX() {
        return topX;
    }

    public double[] topY() {
        return topY;
    }

    public double[] sideX() {
        return sideX;
    }

    public double[] sideY() {
        return sideY;
    }

    public double sideHeight(int tileIndex) {
        return sideHeight[tileIndex];
    }

    public double[] sideHeightRef() {
        return sideHeight;
    }

    public SpatialHashGrid<Integer> spatialIndex() {
        return spatialIndex;
    }

    public Bounds boundsFor(int tileIndex) {
        int base = tileIndex * 4;
        double minX = topX[base];
        double maxX = topX[base];
        double minY = topY[base];
        double maxY = topY[base] + sideHeight[tileIndex];
        for (int i = 1; i < 4; i++) {
            minX = Math.min(minX, topX[base + i]);
            maxX = Math.max(maxX, topX[base + i]);
            minY = Math.min(minY, topY[base + i]);
            maxY = Math.max(maxY, topY[base + i] + sideHeight[tileIndex]);
        }
        return new Bounds(minX, minY, maxX, maxY);
    }

    private void project(
        double wx,
        double wy,
        double wz,
        double cx,
        double cy,
        double tw,
        double th,
        double tz,
        Camera camera,
        double[] outX,
        double[] outY,
        int index
    ) {
        double dx = wx - cx;
        double dy = wy - cy;
        double rx = dx * camera.cos() - dy * camera.sin() + cx;
        double ry = dx * camera.sin() + dy * camera.cos() + cy;
        outX[index] = camera.x() + (rx - ry) * (tw * 0.5);
        outY[index] = camera.y() + (rx + ry) * (th * 0.5) - wz * tz;
    }
}

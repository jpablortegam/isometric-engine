package com.example.engine.world;

import com.example.engine.camera.Camera;
import com.example.engine.util.MathUtils;
import java.util.Random;

public final class TerrainGenerator {

    private TerrainGenerator() {
    }

    public static TileMap radialIsland(int columns, int rows, int maxHeight) {
        TileMap tileMap = new TileMap(columns, rows, maxHeight);
        Random random = new Random(1337L);
        for (int i = 0; i < tileMap.tileCount(); i++) {
            int x = tileMap.tileX(i);
            int y = tileMap.tileY(i);
            double nx = (x - (columns - 1) / 2.0) / (columns / 2.0);
            double ny = (y - (rows - 1) / 2.0) / (rows / 2.0);
            double distance = Math.sqrt(nx * nx + ny * ny);
            double noise = random.nextDouble() - 0.5;
            int height = MathUtils.clamp(
                (int) Math.round(Math.max(0.0, (1.0 - distance) * 4.0 + noise)),
                0,
                maxHeight
            );
            tileMap.setHeightByIndex(i, height);
        }
        tileMap.syncAnimationToHeights();
        return tileMap;
    }

    public static void reset(TileMap tileMap, Camera camera) {
        TileMap generated = radialIsland(tileMap.columns(), tileMap.rows(), tileMap.maxHeight());
        tileMap.restore(generated.snapshot(), true);
        camera.reset();
    }

}

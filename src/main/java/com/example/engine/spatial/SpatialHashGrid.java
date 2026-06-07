package com.example.engine.spatial;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SpatialHashGrid<T> {

    private final double cellSize;
    private final Map<Long, List<Entry<T>>> cells = new HashMap<>();

    public SpatialHashGrid(double cellSize) {
        this.cellSize = cellSize;
    }

    public void clear() {
        cells.clear();
    }

    public void insert(Bounds bounds, T value) {
        int minCellX = cell(bounds.minX());
        int maxCellX = cell(bounds.maxX());
        int minCellY = cell(bounds.minY());
        int maxCellY = cell(bounds.maxY());
        Entry<T> entry = new Entry<>(bounds, value);
        for (int cx = minCellX; cx <= maxCellX; cx++) {
            for (int cy = minCellY; cy <= maxCellY; cy++) {
                cells.computeIfAbsent(key(cx, cy), ignored -> new ArrayList<>()).add(entry);
            }
        }
    }

    public List<T> query(double x, double y) {
        List<Entry<T>> entries = cells.get(key(cell(x), cell(y)));
        if (entries == null) {
            return List.of();
        }
        List<T> result = new ArrayList<>(entries.size());
        for (Entry<T> entry : entries) {
            if (entry.bounds.contains(x, y)) {
                result.add(entry.value);
            }
        }
        return result;
    }

    private int cell(double value) {
        return (int) Math.floor(value / cellSize);
    }

    private long key(int x, int y) {
        return (((long) x) << 32) ^ (y & 0xffffffffL);
    }

    private record Entry<T>(Bounds bounds, T value) {
    }
}

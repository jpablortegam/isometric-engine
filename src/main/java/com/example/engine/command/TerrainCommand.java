package com.example.engine.command;

import com.example.engine.renderer.dirty.DirtyRegionTracker;
import com.example.engine.world.TileMap;

public final class TerrainCommand implements Command {

    private final TileMap tileMap;
    private final DirtyRegionTracker dirtyRegions;
    private final int[] before;
    private final int[] after;

    public TerrainCommand(TileMap tileMap, DirtyRegionTracker dirtyRegions, int[] before, int[] after) {
        this.tileMap = tileMap;
        this.dirtyRegions = dirtyRegions;
        this.before = before;
        this.after = after;
    }

    @Override
    public void execute() {
        tileMap.restore(after, true);
        dirtyRegions.markFull();
    }

    @Override
    public void undo() {
        tileMap.restore(before, true);
        dirtyRegions.markFull();
    }
}

package com.example.engine.renderer.dirty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DirtyRegionTracker {

    private final List<DirtyRegion> regions = new ArrayList<>();
    private boolean fullRedraw = true;

    public void mark(DirtyRegion region) {
        if (!fullRedraw) {
            regions.add(region);
        }
    }

    public void markFull() {
        fullRedraw = true;
        regions.clear();
    }

    public boolean fullRedraw() {
        return fullRedraw;
    }

    public boolean hasDirtyRegions() {
        return fullRedraw || !regions.isEmpty();
    }

    public List<DirtyRegion> regions() {
        return Collections.unmodifiableList(regions);
    }

    public void clear() {
        fullRedraw = false;
        regions.clear();
    }
}

package com.example.engine.renderer;

import com.example.engine.camera.Camera;
import com.example.engine.command.CommandManager;
import com.example.engine.profiler.FPSCounter;
import com.example.engine.profiler.MemoryProfiler;
import com.example.engine.profiler.RenderProfiler;
import com.example.engine.renderer.cache.GeometryCache;
import com.example.engine.renderer.cache.RenderPalette;
import com.example.engine.renderer.dirty.DirtyRegionTracker;
import com.example.engine.world.Brush;
import com.example.engine.world.SelectionState;
import com.example.engine.world.TileMap;
import javafx.scene.canvas.GraphicsContext;

public record RenderContext(
    GraphicsContext graphics,
    double width,
    double height,
    long nowMillis,
    Camera camera,
    TileMap tileMap,
    SelectionState selection,
    Brush brush,
    DepthManager depthManager,
    GeometryCache geometry,
    RenderPalette palette,
    DirtyRegionTracker dirtyRegions,
    StarField starField,
    FPSCounter fpsCounter,
    MemoryProfiler memoryProfiler,
    RenderProfiler renderProfiler,
    CommandManager commandManager
) {
}

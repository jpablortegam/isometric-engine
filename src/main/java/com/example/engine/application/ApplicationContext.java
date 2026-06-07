package com.example.engine.application;

import com.example.engine.camera.Camera;
import com.example.engine.camera.CameraController;
import com.example.engine.command.CommandManager;
import com.example.engine.command.TerrainCommand;
import com.example.engine.core.Disposable;
import com.example.engine.core.GameLoop;
import com.example.engine.input.InputHandler;
import com.example.engine.input.InputManager;
import com.example.engine.profiler.FPSCounter;
import com.example.engine.profiler.MemoryProfiler;
import com.example.engine.profiler.RenderProfiler;
import com.example.engine.renderer.DepthManager;
import com.example.engine.renderer.RenderContext;
import com.example.engine.renderer.RenderPipeline;
import com.example.engine.renderer.StarField;
import com.example.engine.renderer.cache.GeometryCache;
import com.example.engine.renderer.cache.RenderPalette;
import com.example.engine.renderer.canvas.CanvasRenderer;
import com.example.engine.renderer.dirty.DirtyRegionTracker;
import com.example.engine.world.Brush;
import com.example.engine.world.SelectionState;
import com.example.engine.world.TerrainGenerator;
import com.example.engine.world.TileMap;
import java.util.List;
import java.util.Random;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;

public final class ApplicationContext implements Disposable, InputHandler {

    private final EngineConfiguration configuration;
    private final RenderPipeline renderPipeline = new RenderPipeline();
    private final InputManager inputManager = new InputManager();
    private final Camera camera = new Camera();
    private final CameraController cameraController = new CameraController(camera, inputManager);
    private final TileMap tileMap;
    private final SelectionState selection = new SelectionState();
    private final Brush brush = new Brush();
    private final CommandManager commandManager = new CommandManager();
    private final DirtyRegionTracker dirtyRegions = new DirtyRegionTracker();
    private final DepthManager depthManager;
    private final GeometryCache geometry;
    private final RenderPalette palette = new RenderPalette();
    private final StarField starField = new StarField();
    private final FPSCounter fpsCounter = new FPSCounter();
    private final MemoryProfiler memoryProfiler = new MemoryProfiler();
    private final RenderProfiler renderProfiler = new RenderProfiler();
    private final GameLoop gameLoop;

    private CanvasRenderer canvasRenderer;
    private int dragButton = -1;
    private int lastPaintIndex = -1;
    private final double[] hitX = new double[4];
    private final double[] hitY = new double[4];

    private ApplicationContext(EngineConfiguration configuration) {
        this.configuration = configuration;
        this.tileMap = TerrainGenerator.radialIsland(
            configuration.columns(),
            configuration.rows(),
            configuration.maxHeight()
        );
        this.depthManager = new DepthManager(tileMap.tileCount());
        this.geometry = new GeometryCache(tileMap.tileCount());
        this.gameLoop = new GameLoop(this::updateAndRender);
    }

    public static ApplicationContext create(EngineConfiguration configuration) {
        return new ApplicationContext(configuration);
    }

    public void attach(Canvas canvas, Scene scene) {
        canvasRenderer = new CanvasRenderer(canvas, renderPipeline);
        inputManager.attach(canvas, scene, this);
        dirtyRegions.markFull();
    }

    public void start() {
        gameLoop.start();
    }

    private void updateAndRender(double deltaSeconds, long nowNanos) {
        if (canvasRenderer == null) {
            return;
        }

        renderProfiler.beginFrame(nowNanos);
        long nowMillis = System.currentTimeMillis();
        cameraController.update(deltaSeconds);
        camera.update(deltaSeconds);
        tileMap.update(deltaSeconds, nowMillis);
        starField.update(deltaSeconds);
        depthManager.update(tileMap, camera);
        geometry.rebuild(tileMap, camera);

        RenderContext renderContext = new RenderContext(
            canvasRenderer.canvas().getGraphicsContext2D(),
            canvasRenderer.canvas().getWidth(),
            canvasRenderer.canvas().getHeight(),
            nowMillis,
            camera,
            tileMap,
            selection,
            brush,
            depthManager,
            geometry,
            palette,
            dirtyRegions,
            starField,
            fpsCounter,
            memoryProfiler,
            renderProfiler,
            commandManager
        );
        canvasRenderer.render(renderContext);
        fpsCounter.frame(nowNanos);
        renderProfiler.endFrame(System.nanoTime());
    }

    @Override
    public void onMouseMoved(MouseEvent event) {
        updateHover(event.getX(), event.getY());
    }

    @Override
    public void onMousePressed(MouseEvent event) {
        dragButton = event.getButton() == MouseButton.PRIMARY
            ? 1
            : (event.getButton() == MouseButton.SECONDARY ? 2 : 3);
        lastPaintIndex = -1;

        updateHover(event.getX(), event.getY());
        if (event.getClickCount() == 2 && selection.hasHover()) {
            selection.select(selection.hoverX(), selection.hoverY(), System.currentTimeMillis());
            dirtyRegions.markFull();
        } else if (dragButton == 1 || dragButton == 2) {
            handleContinuousPaint();
        }
    }

    @Override
    public void onMouseDragged(MouseEvent event) {
        if (dragButton == 1 || dragButton == 2) {
            updateHover(event.getX(), event.getY());
            handleContinuousPaint();
        } else if (dragButton == 3) {
            camera.translate(inputManager.mouse().deltaX(), inputManager.mouse().deltaY());
            updateHover(event.getX(), event.getY());
            dirtyRegions.markFull();
        }
    }

    @Override
    public void onMouseReleased(MouseEvent event) {
        dragButton = -1;
        lastPaintIndex = -1;
        inputManager.mouse().setDragButton(-1);
    }

    @Override
    public void onScroll(ScrollEvent event) {
        if (event.getDeltaY() == 0.0) {
            return;
        }
        double factor = Math.max(0.8, Math.min(1.25, Math.exp(event.getDeltaY() * 0.002)));
        camera.zoomAt(factor, event.getX(), event.getY());
        dirtyRegions.markFull();
    }

    @Override
    public void onKeyPressed(KeyEvent event) {
        KeyCode key = event.getCode();
        if (event.isControlDown() && key == KeyCode.Z) {
            commandManager.undo();
            depthManager.markDirty();
            return;
        }
        if (event.isControlDown() && key == KeyCode.Y) {
            commandManager.redo();
            depthManager.markDirty();
            return;
        }

        switch (key) {
            case SPACE -> camera.toggleAutoRotate();
            case R, ESCAPE -> resetScene();
            case OPEN_BRACKET -> brush.decrease();
            case CLOSE_BRACKET -> brush.increase();
            case G -> mutateTerrain(() -> tileMap.randomize(new Random()));
            case F -> mutateTerrain(tileMap::flatten);
            case T -> mutateTerrain(tileMap::smooth);
            case DELETE, BACK_SPACE -> {
                if (selection.hasHover()) {
                    int height = tileMap.heightAt(selection.hoverX(), selection.hoverY());
                    modifyTerrain(selection.hoverX(), selection.hoverY(), -height);
                }
            }
            case ADD, PLUS, EQUALS -> zoomAtCenter(1.1);
            case SUBTRACT, MINUS -> zoomAtCenter(1.0 / 1.1);
            default -> {
            }
        }
        dirtyRegions.markFull();
    }

    @Override
    public void onKeyReleased(KeyEvent event) {
        dirtyRegions.markFull();
    }

    private void handleContinuousPaint() {
        if (!selection.hasHover()) {
            return;
        }
        int index = tileMap.index(selection.hoverX(), selection.hoverY());
        if (index == lastPaintIndex) {
            return;
        }
        modifyTerrain(selection.hoverX(), selection.hoverY(), dragButton == 2 ? -1 : 1);
        lastPaintIndex = index;
    }

    private void modifyTerrain(int x, int y, int delta) {
        int[] before = tileMap.snapshot();
        boolean changed = tileMap.modify(x, y, delta, brush.radius(), System.currentTimeMillis());
        if (!changed) {
            return;
        }
        selection.select(x, y, System.currentTimeMillis());
        int[] after = tileMap.snapshot();
        commandManager.record(new TerrainCommand(tileMap, dirtyRegions, before, after));
        depthManager.markDirty();
        dirtyRegions.markFull();
    }

    private void mutateTerrain(Runnable mutation) {
        int[] before = tileMap.snapshot();
        mutation.run();
        tileMap.syncAnimationToHeights();
        int[] after = tileMap.snapshot();
        commandManager.record(new TerrainCommand(tileMap, dirtyRegions, before, after));
        depthManager.markDirty();
        dirtyRegions.markFull();
    }

    private void resetScene() {
        commandManager.clear();
        TerrainGenerator.reset(tileMap, camera);
        selection.clear();
        depthManager.markDirty();
        dirtyRegions.markFull();
    }

    private void zoomAtCenter(double factor) {
        if (canvasRenderer == null) {
            return;
        }
        camera.zoomAt(
            factor,
            canvasRenderer.canvas().getWidth() / 2.0,
            canvasRenderer.canvas().getHeight() / 2.0
        );
    }

    private void updateHover(double mouseX, double mouseY) {
        selection.clearHover();
        List<Integer> candidates = geometry.spatialIndex().query(mouseX, mouseY);
        if (candidates.isEmpty()) {
            dirtyRegions.markFull();
            return;
        }

        boolean[] candidateSet = new boolean[tileMap.tileCount()];
        for (int index : candidates) {
            candidateSet[index] = true;
        }

        int[] sorted = depthManager.sortedTileIndices();
        for (int i = sorted.length - 1; i >= 0; i--) {
            int tileIndex = sorted[i];
            if (!candidateSet[tileIndex] || !hitTile(mouseX, mouseY, tileIndex)) {
                continue;
            }
            selection.hover(tileMap.tileX(tileIndex), tileMap.tileY(tileIndex));
            dirtyRegions.markFull();
            return;
        }
        dirtyRegions.markFull();
    }

    private boolean hitTile(double mouseX, double mouseY, int tileIndex) {
        int base = tileIndex * 4;
        if (pointInQuad(mouseX, mouseY, geometry.topX(), base, geometry.topY(), base)) {
            return true;
        }

        double sideHeight = geometry.sideHeight(tileIndex);
        for (int face = 0; face < 4; face++) {
            int sideBase = (tileIndex * 4 + face) * 4;
            double x0 = geometry.sideX()[sideBase];
            double x1 = geometry.sideX()[sideBase + 1];
            if (x1 >= x0) {
                continue;
            }
            hitX[0] = x0;
            hitY[0] = geometry.sideY()[sideBase];
            hitX[1] = x1;
            hitY[1] = geometry.sideY()[sideBase + 1];
            hitX[2] = x1;
            hitY[2] = geometry.sideY()[sideBase + 1] + sideHeight;
            hitX[3] = x0;
            hitY[3] = geometry.sideY()[sideBase] + sideHeight;
            if (pointInQuad(mouseX, mouseY, hitX, 0, hitY, 0)) {
                return true;
            }
        }
        return false;
    }

    private boolean pointInQuad(double px, double py, double[] vx, int vxBase, double[] vy, int vyBase) {
        boolean inside = false;
        for (int i = 0, j = 3; i < 4; j = i++) {
            if (((vy[vyBase + i] > py) != (vy[vyBase + j] > py))
                && (px < ((vx[vxBase + j] - vx[vxBase + i]) * (py - vy[vyBase + i]))
                    / (vy[vyBase + j] - vy[vyBase + i]) + vx[vxBase + i])) {
                inside = !inside;
            }
        }
        return inside;
    }

    public EngineConfiguration configuration() {
        return configuration;
    }

    public TileMap tileMap() {
        return tileMap;
    }

    @Override
    public void dispose() {
        gameLoop.dispose();
        renderPipeline.dispose();
    }
}

package com.example.engine.renderer;

import com.example.engine.renderer.cache.RenderPalette;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;

public final class StarField {

    private static final int STAR_COUNT = 180;

    private final float[] x = new float[STAR_COUNT];
    private final float[] y = new float[STAR_COUNT];
    private final float[] alpha = new float[STAR_COUNT];
    private final float[] radius = new float[STAR_COUNT];
    private final float[] phase = new float[STAR_COUNT];
    private float time;

    public StarField() {
        Random random = new Random(1234L);
        for (int i = 0; i < STAR_COUNT; i++) {
            x[i] = random.nextFloat();
            y[i] = random.nextFloat() * 0.55f;
            alpha[i] = 0.25f + random.nextFloat() * 0.75f;
            radius[i] = 0.4f + random.nextFloat() * 1.6f;
            phase[i] = i * 0.6180339f;
        }
    }

    public void update(double deltaSeconds) {
        time += 0.038f * deltaSeconds * 60.0f;
    }

    public void render(GraphicsContext graphics, RenderPalette palette, double width, double height) {
        for (int i = 0; i < STAR_COUNT; i++) {
            float twinkle = 0.5f + 0.5f * (float) Math.sin(time + phase[i]);
            float a = Math.min(1.0f, alpha[i] * (0.35f + 0.65f * twinkle));
            double r = radius[i];
            graphics.setFill(palette.starColor(a));
            graphics.fillRect(x[i] * width - r, y[i] * height - r, r * 2.0, r * 2.0);
        }
    }
}

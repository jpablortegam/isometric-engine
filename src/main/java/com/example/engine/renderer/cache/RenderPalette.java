package com.example.engine.renderer.cache;

import com.example.engine.util.MathUtils;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public final class RenderPalette {

    private static final int BLEND_LEVELS = 64;

    private static final String[][] HEX_PALETTE = {
        {"#5BA85A", "#3D7A3C", "#4A8A49", "#2E5C2D", "#376935"},
        {"#C8A96B", "#9A7A47", "#AD8C55", "#755A2E", "#876B3A"},
        {"#8C9DB5", "#5E7080", "#728A9A", "#445565", "#546070"},
        {"#A0673A", "#7A4A25", "#8D5830", "#5B3018", "#6B3D20"},
        {"#E8F0F8", "#B0C4D8", "#C5D5E5", "#8A9EB8", "#9AADCA"},
        {"#FFD700", "#C8A800", "#DDBB00", "#957900", "#AA8D00"},
        {"#7DF9FF", "#50C8D0", "#60D8E0", "#2E9099", "#3DA8B0"}
    };

    private final Color[][] palette = new Color[HEX_PALETTE.length][5];
    private final Color[][] blendedWhite = new Color[HEX_PALETTE.length][BLEND_LEVELS];
    private final Color[][] blendedPulse = new Color[HEX_PALETTE.length][BLEND_LEVELS];
    private final LinearGradient[][] sideGradients = new LinearGradient[HEX_PALETTE.length][5];
    private final Color[] starColors = new Color[64];

    private final Color pulseColor = Color.web("#FFC864");
    private final Color strokeNormal = Color.web("#141414");
    private final Color brushStroke = Color.web("#5AF0FF");
    private final Color backgroundTop = Color.web("#0E1C30");
    private final Color backgroundBottom = Color.web("#050A14");
    private final LinearGradient backgroundGradient;
    private final Font hudBold = Font.font("Consolas", FontWeight.BOLD, 12);
    private final Font hudNormal = Font.font("Consolas", FontWeight.NORMAL, 12);

    public RenderPalette() {
        for (int h = 0; h < HEX_PALETTE.length; h++) {
            for (int f = 0; f < 5; f++) {
                palette[h][f] = Color.web(HEX_PALETTE[h][f]);
                Color dark = Color.color(
                    palette[h][f].getRed() * 0.58,
                    palette[h][f].getGreen() * 0.58,
                    palette[h][f].getBlue() * 0.58
                );
                sideGradients[h][f] = new LinearGradient(
                    0,
                    0,
                    0,
                    1,
                    true,
                    CycleMethod.NO_CYCLE,
                    new Stop(0, palette[h][f]),
                    new Stop(1, dark)
                );
            }
            for (int b = 0; b < BLEND_LEVELS; b++) {
                double amount = b / (double) (BLEND_LEVELS - 1);
                Color base = palette[h][0];
                blendedWhite[h][b] = Color.color(
                    base.getRed() + (1.0 - base.getRed()) * amount,
                    base.getGreen() + (1.0 - base.getGreen()) * amount,
                    base.getBlue() + (1.0 - base.getBlue()) * amount
                );
                blendedPulse[h][b] = Color.color(
                    base.getRed() + (pulseColor.getRed() - base.getRed()) * amount,
                    base.getGreen() + (pulseColor.getGreen() - base.getGreen()) * amount,
                    base.getBlue() + (pulseColor.getBlue() - base.getBlue()) * amount
                );
            }
        }

        backgroundGradient = new LinearGradient(
            0,
            0,
            0,
            1,
            true,
            CycleMethod.NO_CYCLE,
            new Stop(0, backgroundTop),
            new Stop(1, backgroundBottom)
        );

        for (int i = 0; i < starColors.length; i++) {
            double a = i / (double) (starColors.length - 1);
            starColors[i] = Color.color(
                backgroundTop.getRed() + (1.0 - backgroundTop.getRed()) * a,
                backgroundTop.getGreen() + (1.0 - backgroundTop.getGreen()) * a,
                backgroundTop.getBlue() + (1.0 - backgroundTop.getBlue()) * a
            );
        }
    }

    public int paletteCount() {
        return palette.length;
    }

    public Color topColor(int height) {
        return palette[height][0];
    }

    public LinearGradient sideGradient(int height, int face) {
        return sideGradients[height][face];
    }

    public Color blendedTopColor(int height, double amount, boolean pulse) {
        int index = (int) Math.round(MathUtils.clamp(amount, 0.0, 1.0) * (BLEND_LEVELS - 1));
        return pulse ? blendedPulse[height][index] : blendedWhite[height][index];
    }

    public Color starColor(double alpha) {
        int index = (int) Math.round(Math.max(0.0, Math.min(1.0, alpha)) * (starColors.length - 1));
        return starColors[index];
    }

    public Color pulseColor() {
        return pulseColor;
    }

    public Color strokeNormal() {
        return strokeNormal;
    }

    public Color brushStroke() {
        return brushStroke;
    }

    public LinearGradient backgroundGradient() {
        return backgroundGradient;
    }

    public Font hudBold() {
        return hudBold;
    }

    public Font hudNormal() {
        return hudNormal;
    }
}

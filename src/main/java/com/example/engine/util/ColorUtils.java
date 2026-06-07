package com.example.engine.util;

import javafx.scene.paint.Color;

public final class ColorUtils {

    private ColorUtils() {
    }

    public static Color fromHex(String hex) {
        return Color.web(hex);
    }
}

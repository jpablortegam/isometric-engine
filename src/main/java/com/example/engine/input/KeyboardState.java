package com.example.engine.input;

import java.util.HashSet;
import java.util.Set;
import javafx.scene.input.KeyCode;

public final class KeyboardState {

    private final Set<KeyCode> pressed = new HashSet<>();

    public void press(KeyCode keyCode) {
        pressed.add(keyCode);
    }

    public void release(KeyCode keyCode) {
        pressed.remove(keyCode);
    }

    public boolean pressed(KeyCode keyCode) {
        return pressed.contains(keyCode);
    }
}

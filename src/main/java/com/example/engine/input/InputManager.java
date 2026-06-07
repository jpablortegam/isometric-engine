package com.example.engine.input;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;

public final class InputManager {

    private final KeyboardState keyboard = new KeyboardState();
    private final MouseState mouse = new MouseState();

    public void attach(Canvas canvas, Scene scene, InputHandler handler) {
        canvas.setFocusTraversable(true);
        canvas.setOnMouseMoved(event -> {
            mouse.move(event.getX(), event.getY());
            handler.onMouseMoved(event);
        });
        canvas.setOnMousePressed(event -> {
            canvas.requestFocus();
            mouse.move(event.getX(), event.getY());
            handler.onMousePressed(event);
        });
        canvas.setOnMouseDragged(event -> {
            mouse.move(event.getX(), event.getY());
            handler.onMouseDragged(event);
        });
        canvas.setOnMouseReleased(event -> {
            mouse.move(event.getX(), event.getY());
            handler.onMouseReleased(event);
        });
        canvas.setOnScroll(handler::onScroll);
        scene.setOnKeyPressed(event -> {
            keyboard.press(event.getCode());
            handler.onKeyPressed(event);
        });
        scene.setOnKeyReleased(event -> {
            keyboard.release(event.getCode());
            handler.onKeyReleased(event);
        });
    }

    public KeyboardState keyboard() {
        return keyboard;
    }

    public MouseState mouse() {
        return mouse;
    }
}

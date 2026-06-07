package com.example.engine.input;

import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;

public interface InputHandler {

    void onMouseMoved(MouseEvent event);

    void onMousePressed(MouseEvent event);

    void onMouseDragged(MouseEvent event);

    void onMouseReleased(MouseEvent event);

    void onScroll(ScrollEvent event);

    void onKeyPressed(KeyEvent event);

    void onKeyReleased(KeyEvent event);
}

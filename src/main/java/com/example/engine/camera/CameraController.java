package com.example.engine.camera;

import com.example.engine.input.InputManager;
import javafx.scene.input.KeyCode;

public final class CameraController {

    private final Camera camera;
    private final InputManager input;

    public CameraController(Camera camera, InputManager input) {
        this.camera = camera;
        this.input = input;
    }

    public void update(double deltaSeconds) {
        if (input.keyboard().pressed(KeyCode.Q)) {
            camera.rotate(-0.05 * deltaSeconds * 60.0);
        }
        if (input.keyboard().pressed(KeyCode.E)) {
            camera.rotate(0.05 * deltaSeconds * 60.0);
        }

        double moveAmount = (16.0 / camera.zoom()) * deltaSeconds * 60.0;
        if (input.keyboard().pressed(KeyCode.LEFT) || input.keyboard().pressed(KeyCode.A)) {
            camera.translate(moveAmount, 0.0);
        }
        if (input.keyboard().pressed(KeyCode.RIGHT) || input.keyboard().pressed(KeyCode.D)) {
            camera.translate(-moveAmount, 0.0);
        }
        if (input.keyboard().pressed(KeyCode.UP) || input.keyboard().pressed(KeyCode.W)) {
            camera.translate(0.0, moveAmount);
        }
        if (input.keyboard().pressed(KeyCode.DOWN) || input.keyboard().pressed(KeyCode.S)) {
            camera.translate(0.0, -moveAmount);
        }
    }
}

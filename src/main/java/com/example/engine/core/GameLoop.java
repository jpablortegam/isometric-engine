package com.example.engine.core;

import javafx.animation.AnimationTimer;

public final class GameLoop implements Lifecycle {

    @FunctionalInterface
    public interface FrameHandler {
        void handle(double deltaSeconds, long nowNanos);
    }

    private final Time time = new Time();
    private final AnimationTimer timer;
    private boolean running;

    public GameLoop(FrameHandler frameHandler) {
        this.timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                time.tick(now);
                frameHandler.handle(time.deltaSeconds(), now);
            }
        };
    }

    @Override
    public void start() {
        if (!running) {
            timer.start();
            running = true;
        }
    }

    @Override
    public void stop() {
        if (running) {
            timer.stop();
            running = false;
        }
    }

    public Time time() {
        return time;
    }

    @Override
    public void dispose() {
        stop();
    }
}

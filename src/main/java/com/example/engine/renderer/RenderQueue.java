package com.example.engine.renderer;

import java.util.ArrayDeque;
import java.util.Queue;

public final class RenderQueue {

    private final Queue<RenderCommand> commands = new ArrayDeque<>();

    public void enqueue(RenderCommand command) {
        commands.add(command);
    }

    public void flush(RenderContext context) {
        while (!commands.isEmpty()) {
            commands.poll().execute(context);
        }
    }

    public boolean isEmpty() {
        return commands.isEmpty();
    }
}

package com.example.engine.renderer;

@FunctionalInterface
public interface RenderCommand {

    void execute(RenderContext context);
}

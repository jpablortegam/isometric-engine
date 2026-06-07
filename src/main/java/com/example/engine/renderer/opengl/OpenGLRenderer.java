package com.example.engine.renderer.opengl;

import com.example.engine.renderer.RendererBackend;

public final class OpenGLRenderer implements RendererBackend {

    @Override
    public String name() {
        return "OpenGL";
    }

    @Override
    public boolean available() {
        return false;
    }
}

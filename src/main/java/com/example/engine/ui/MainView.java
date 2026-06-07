package com.example.engine.ui;

import com.example.engine.application.ApplicationContext;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;

public final class MainView {

    private final ApplicationContext context;
    private final StackPane root = new StackPane();
    private final Canvas canvas;

    public MainView(ApplicationContext context) {
        this.context = context;
        this.canvas = new Canvas(context.configuration().width(), context.configuration().height());
        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());
        root.getChildren().add(canvas);
    }

    public void bindToScene(Scene scene) {
        context.attach(canvas, scene);
        canvas.requestFocus();
    }

    public Parent root() {
        return root;
    }
}

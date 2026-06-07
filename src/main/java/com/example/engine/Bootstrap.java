package com.example.engine;

import com.example.engine.application.ApplicationContext;
import com.example.engine.application.EngineConfiguration;
import com.example.engine.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class Bootstrap extends Application {

    private ApplicationContext context;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        context = ApplicationContext.create(EngineConfiguration.defaults());
        MainView mainView = new MainView(context);
        Scene scene = new Scene(
            mainView.root(),
            context.configuration().width(),
            context.configuration().height()
        );

        stage.setTitle(context.configuration().title());
        stage.setScene(scene);
        stage.show();

        mainView.bindToScene(scene);
        context.start();
    }

    @Override
    public void stop() {
        if (context != null) {
            context.dispose();
        }
    }
}

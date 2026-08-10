package com.eduvis.blocks;

import com.eduvis.blocks.ui.controller.MainViewController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private static final double INITIAL_WIDTH = 1200;
    private static final double INITIAL_HEIGHT = 760;

    @Override
    public void start(Stage primaryStage) {
        MainViewController mainController = new MainViewController();

        Scene scene = new Scene(mainController.getRoot(), INITIAL_WIDTH, INITIAL_HEIGHT);
        scene.getStylesheets().add(
                getClass().getResource("/com/eduvis/blocks/styles.css").toExternalForm());

        primaryStage.setTitle("Python Logic Visualizer");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

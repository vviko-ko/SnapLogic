package com.eduvis.blocks.ui.controller;

import com.eduvis.blocks.util.BlockFactory;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainViewController {

    private final BorderPane root = new BorderPane();
    private final WorkspaceController workspaceController;

    public MainViewController() {

        VBox canvasRoot = new VBox(6);
        canvasRoot.setPadding(new Insets(16));
        canvasRoot.setMinHeight(400);

        ScrollPane scrollPane = new ScrollPane(canvasRoot);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("canvas-scroll");

        Pane overlayLayer = new Pane();
        overlayLayer.setMouseTransparent(true);

        overlayLayer.setPickOnBounds(false);

        StackPane canvasArea = new StackPane(scrollPane, overlayLayer);
        canvasArea.getStyleClass().add("canvas-area");

        VBox consoleArea = new VBox(6);
        consoleArea.getStyleClass().add("console-area");
        consoleArea.setPadding(new Insets(10));
        consoleArea.setPrefHeight(180);

        HBox header = new HBox(10);
        Label consoleHeading = new Label("Console");
        consoleHeading.getStyleClass().add("console-heading");
        Button runButton = new Button("\u25B6 Run");
        runButton.getStyleClass().add("run-button");
        header.getChildren().addAll(consoleHeading, runButton);

        TextArea console = new TextArea();
        console.getStyleClass().add("console-output");
        console.setEditable(false);
        console.setWrapText(true);
        console.setPrefRowCount(6);

        consoleArea.getChildren().addAll(header, console);

        this.workspaceController = new WorkspaceController(canvasRoot, overlayLayer, console);
        runButton.setOnAction(e -> workspaceController.runProgram());

        VBox palette = new VBox(10);
        palette.getStyleClass().add("palette-sidebar");
        palette.setPadding(new Insets(12));
        palette.setPrefWidth(220);

        Label paletteHeading = new Label("Blocks");
        paletteHeading.getStyleClass().add("palette-heading");
        palette.getChildren().add(paletteHeading);

        BlockFactory.createPaletteItems().forEach(item -> {
            workspaceController.registerPaletteItem(item);
            palette.getChildren().add(item);
        });

        root.setLeft(palette);
        root.setCenter(canvasArea);
        root.setBottom(consoleArea);
    }

    public BorderPane getRoot() {
        return root;
    }
}

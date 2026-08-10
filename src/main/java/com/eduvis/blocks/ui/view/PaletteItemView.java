package com.eduvis.blocks.ui.view;

import com.eduvis.blocks.model.BlockModel;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.util.function.Supplier;

public class PaletteItemView extends StackPane {

    private final Supplier<BlockModel> modelFactory;
    private final String styleClass;

    public PaletteItemView(String displayLabel, String styleClass, Supplier<BlockModel> modelFactory) {
        this.modelFactory = modelFactory;
        this.styleClass = styleClass;

        Label label = new Label(displayLabel);
        label.getStyleClass().add("palette-item-label");

        setAlignment(Pos.CENTER_LEFT);
        getChildren().add(label);
        getStyleClass().addAll("palette-item", styleClass);
        setPrefHeight(44);
        setPrefWidth(190);
    }

    public BlockModel createModelInstance() {
        return modelFactory.get();
    }

    public String getBlockStyleClass() {
        return styleClass;
    }
}

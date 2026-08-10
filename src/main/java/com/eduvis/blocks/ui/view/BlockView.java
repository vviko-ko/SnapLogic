package com.eduvis.blocks.ui.view;

import com.eduvis.blocks.model.BlockModel;
import com.eduvis.blocks.model.IfElseBlock;
import com.eduvis.blocks.model.LoopBlock;
import com.eduvis.blocks.model.PrintBlock;
import com.eduvis.blocks.model.VariableBlock;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class BlockView extends VBox {

    private final BlockModel model;

    private VBox nestedBody;

    private VBox nestedElseBody;

    public BlockView(BlockModel model) {
        this.model = model;
        setSpacing(4);
        setPadding(new Insets(8));
        getStyleClass().add("block-view");

        if (model instanceof VariableBlock variableBlock) {
            buildVariableUi(variableBlock);
        } else if (model instanceof PrintBlock printBlock) {
            buildPrintUi(printBlock);
        } else if (model instanceof IfElseBlock ifElseBlock) {
            buildIfElseUi(ifElseBlock);
        } else if (model instanceof LoopBlock loopBlock) {
            buildLoopUi(loopBlock);
        }
    }

    public BlockModel getModel() {
        return model;
    }

    public VBox getNestedBody() {
        return nestedBody;
    }

    public VBox getNestedElseBody() {
        return nestedElseBody;
    }

    private void buildVariableUi(VariableBlock block) {
        getStyleClass().add("block-variable");
        HBox row = new HBox(6);
        row.setAlignment(Pos.CENTER_LEFT);

        TextField nameField = new TextField(block.getVariableName());
        nameField.setPrefWidth(70);
        nameField.textProperty().addListener((obs, oldV, newV) -> block.setVariableName(newV));

        Label equals = new Label("=");

        TextField valueField = new TextField(block.getValueExpression());
        valueField.setPrefWidth(110);
        valueField.textProperty().addListener((obs, oldV, newV) -> block.setValueExpression(newV));

        row.getChildren().addAll(new Label("Variable"), nameField, equals, valueField);
        getChildren().add(row);
    }

    private void buildPrintUi(PrintBlock block) {
        getStyleClass().add("block-print");
        HBox row = new HBox(6);
        row.setAlignment(Pos.CENTER_LEFT);

        TextField exprField = new TextField(block.getExpression());
        exprField.setPrefWidth(160);
        exprField.textProperty().addListener((obs, oldV, newV) -> block.setExpression(newV));

        row.getChildren().addAll(new Label("Print"), exprField);
        getChildren().add(row);
    }

    private void buildIfElseUi(IfElseBlock block) {
        getStyleClass().add("block-conditional");
        HBox headerRow = new HBox(6);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        TextField conditionField = new TextField(block.getConditionExpression());
        conditionField.setPrefWidth(140);
        conditionField.textProperty().addListener((obs, oldV, newV) -> block.setConditionExpression(newV));

        headerRow.getChildren().addAll(new Label("If"), conditionField);

        Label thenLabel = new Label("Then:");
        thenLabel.getStyleClass().add("nested-label");
        nestedBody = new VBox(4);
        nestedBody.getStyleClass().add("nested-drop-zone");
        nestedBody.setPadding(new Insets(6));
        nestedBody.setPrefHeight(40);

        Label elseLabel = new Label("Else:");
        elseLabel.getStyleClass().add("nested-label");
        nestedElseBody = new VBox(4);
        nestedElseBody.getStyleClass().add("nested-drop-zone");
        nestedElseBody.setPadding(new Insets(6));
        nestedElseBody.setPrefHeight(40);

        getChildren().addAll(headerRow, thenLabel, nestedBody, elseLabel, nestedElseBody);
    }

    private void buildLoopUi(LoopBlock block) {
        getStyleClass().add("block-loop");
        HBox headerRow = new HBox(6);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        TextField varField = new TextField(block.getLoopVariable());
        varField.setPrefWidth(40);
        varField.textProperty().addListener((obs, oldV, newV) -> block.setLoopVariable(newV));

        TextField startField = new TextField(String.valueOf(block.getRangeStart()));
        startField.setPrefWidth(45);
        startField.textProperty().addListener((obs, oldV, newV) ->
                block.setRangeStart(parseIntSafely(newV, block.getRangeStart())));

        TextField endField = new TextField(String.valueOf(block.getRangeEnd()));
        endField.setPrefWidth(45);
        endField.textProperty().addListener((obs, oldV, newV) ->
                block.setRangeEnd(parseIntSafely(newV, block.getRangeEnd())));

        headerRow.getChildren().addAll(
                new Label("For"), varField, new Label("in range("), startField,
                new Label(","), endField, new Label(")"));

        Label bodyLabel = new Label("Do:");
        bodyLabel.getStyleClass().add("nested-label");
        nestedBody = new VBox(4);
        nestedBody.getStyleClass().add("nested-drop-zone");
        nestedBody.setPadding(new Insets(6));
        nestedBody.setPrefHeight(40);

        getChildren().addAll(headerRow, bodyLabel, nestedBody);
    }

    private int parseIntSafely(String text, int fallback) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}

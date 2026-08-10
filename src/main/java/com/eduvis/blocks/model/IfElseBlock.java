package com.eduvis.blocks.model;

import java.util.ArrayList;
import java.util.List;

public class IfElseBlock extends BlockModel {

    private String conditionExpression;
    private final List<BlockModel> thenBody = new ArrayList<>();
    private final List<BlockModel> elseBody = new ArrayList<>();

    public IfElseBlock(String conditionExpression) {
        this.conditionExpression = conditionExpression;
    }

    public String getConditionExpression() {
        return conditionExpression;
    }

    public void setConditionExpression(String conditionExpression) {
        this.conditionExpression = conditionExpression;
    }

    public List<BlockModel> getThenBody() {
        return thenBody;
    }

    public List<BlockModel> getElseBody() {
        return elseBody;
    }

    @Override
    public String describe() {
        return "if " + conditionExpression + ":";
    }
}

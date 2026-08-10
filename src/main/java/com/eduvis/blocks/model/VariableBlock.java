package com.eduvis.blocks.model;

public class VariableBlock extends BlockModel {

    private String variableName;
    private String valueExpression;

    public VariableBlock(String variableName, String valueExpression) {
        this.variableName = variableName;
        this.valueExpression = valueExpression;
    }

    public String getVariableName() {
        return variableName;
    }

    public void setVariableName(String variableName) {
        this.variableName = variableName;
    }

    public String getValueExpression() {
        return valueExpression;
    }

    public void setValueExpression(String valueExpression) {
        this.valueExpression = valueExpression;
    }

    @Override
    public String describe() {
        return variableName + " = " + valueExpression;
    }
}

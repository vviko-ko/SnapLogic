package com.eduvis.blocks.model;

public class PrintBlock extends BlockModel {

    private String expression;

    public PrintBlock(String expression) {
        this.expression = expression;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    @Override
    public String describe() {
        return "print(" + expression + ")";
    }
}

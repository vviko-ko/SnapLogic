package com.eduvis.blocks.model;

import java.util.ArrayList;
import java.util.List;

public class LoopBlock extends BlockModel {

    private String loopVariable;
    private int rangeStart;
    private int rangeEnd;
    private final List<BlockModel> body = new ArrayList<>();

    public LoopBlock(String loopVariable, int rangeStart, int rangeEnd) {
        this.loopVariable = loopVariable;
        this.rangeStart = rangeStart;
        this.rangeEnd = rangeEnd;
    }

    public String getLoopVariable() {
        return loopVariable;
    }

    public void setLoopVariable(String loopVariable) {
        this.loopVariable = loopVariable;
    }

    public int getRangeStart() {
        return rangeStart;
    }

    public void setRangeStart(int rangeStart) {
        this.rangeStart = rangeStart;
    }

    public int getRangeEnd() {
        return rangeEnd;
    }

    public void setRangeEnd(int rangeEnd) {
        this.rangeEnd = rangeEnd;
    }

    public List<BlockModel> getBody() {
        return body;
    }

    @Override
    public String describe() {
        return "for " + loopVariable + " in range(" + rangeStart + ", " + rangeEnd + "):";
    }
}

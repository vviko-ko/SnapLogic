package com.eduvis.blocks.engine;

import com.eduvis.blocks.model.BlockModel;
import com.eduvis.blocks.model.IfElseBlock;
import com.eduvis.blocks.model.LoopBlock;
import com.eduvis.blocks.model.PrintBlock;
import com.eduvis.blocks.model.VariableBlock;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class ExecutionEngine {

    private static final int MAX_TOTAL_LOOP_ITERATIONS = 10_000;

    private final Map<String, Object> environment = new HashMap<>();
    private final Consumer<String> outputSink;
    private int loopIterationsUsed = 0;

    public ExecutionEngine(Consumer<String> outputSink) {
        this.outputSink = outputSink;
    }

    public void run(List<BlockModel> program) {
        environment.clear();
        loopIterationsUsed = 0;
        try {
            executeSequence(program);
            outputSink.accept("--- Program finished ---");
        } catch (ExecutionException e) {
            outputSink.accept("Error: " + e.getMessage());
        }
    }

    private void executeSequence(List<BlockModel> blocks) {
        for (BlockModel block : blocks) {
            executeBlock(block);
        }
    }

    private void executeBlock(BlockModel block) {
        if (block instanceof VariableBlock variableBlock) {
            executeVariable(variableBlock);
        } else if (block instanceof PrintBlock printBlock) {
            executePrint(printBlock);
        } else if (block instanceof IfElseBlock ifElseBlock) {
            executeIfElse(ifElseBlock);
        } else if (block instanceof LoopBlock loopBlock) {
            executeLoop(loopBlock);
        } else {
            throw new ExecutionException("Unknown block type: " + block.getClass().getSimpleName());
        }
    }

    private void executeVariable(VariableBlock block) {
        Object value = new ExpressionEvaluator(block.getValueExpression(), environment).evaluate();
        environment.put(block.getVariableName(), value);
    }

    private void executePrint(PrintBlock block) {
        Object value = new ExpressionEvaluator(block.getExpression(), environment).evaluate();
        outputSink.accept(formatValue(value));
    }

    private void executeIfElse(IfElseBlock block) {
        Object conditionResult =
                new ExpressionEvaluator(block.getConditionExpression(), environment).evaluate();
        if (!(conditionResult instanceof Boolean)) {
            throw new ExecutionException(
                    "Condition '" + block.getConditionExpression() + "' did not evaluate to True/False.");
        }
        if ((Boolean) conditionResult) {
            executeSequence(block.getThenBody());
        } else {
            executeSequence(block.getElseBody());
        }
    }

    private void executeLoop(LoopBlock block) {
        for (int i = block.getRangeStart(); i < block.getRangeEnd(); i++) {
            loopIterationsUsed++;
            if (loopIterationsUsed > MAX_TOTAL_LOOP_ITERATIONS) {
                throw new ExecutionException(
                        "Loop exceeded the maximum of " + MAX_TOTAL_LOOP_ITERATIONS
                                + " iterations — check your range values.");
            }
            environment.put(block.getLoopVariable(), i);
            executeSequence(block.getBody());
        }
    }

    private String formatValue(Object value) {
        if (value instanceof Boolean b) {
            return b ? "True" : "False";
        }
        return String.valueOf(value);
    }
}

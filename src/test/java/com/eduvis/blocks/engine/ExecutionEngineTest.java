package com.eduvis.blocks.engine;

import com.eduvis.blocks.model.BlockModel;
import com.eduvis.blocks.model.IfElseBlock;
import com.eduvis.blocks.model.LoopBlock;
import com.eduvis.blocks.model.PrintBlock;
import com.eduvis.blocks.model.VariableBlock;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExecutionEngineTest {

    @Test
    void variableAssignmentAndPrintProducesExpectedOutput() {
        List<String> output = new ArrayList<>();
        ExecutionEngine engine = new ExecutionEngine(output::add);

        List<BlockModel> program = List.of(
                new VariableBlock("x", "5"),
                new PrintBlock("x")
        );

        engine.run(program);

        assertEquals("5", output.get(0));
        assertEquals("--- Program finished ---", output.get(1));
    }

    @Test
    void loopBlockPrintsEachIteration() {
        List<String> output = new ArrayList<>();
        ExecutionEngine engine = new ExecutionEngine(output::add);

        LoopBlock loop = new LoopBlock("i", 0, 3);
        loop.getBody().add(new PrintBlock("i"));

        engine.run(List.of(loop));

        assertEquals(List.of("0", "1", "2", "--- Program finished ---"), output);
    }

    @Test
    void ifElseBlockBranchesCorrectly() {
        List<String> output = new ArrayList<>();
        ExecutionEngine engine = new ExecutionEngine(output::add);

        IfElseBlock ifElse = new IfElseBlock("x > 10");
        ifElse.getThenBody().add(new PrintBlock("\"big\""));
        ifElse.getElseBody().add(new PrintBlock("\"small\""));

        List<BlockModel> program = List.of(new VariableBlock("x", "3"), ifElse);
        engine.run(program);

        assertEquals("small", output.get(0));
    }

    @Test
    void undefinedVariableProducesReadableError() {
        List<String> output = new ArrayList<>();
        ExecutionEngine engine = new ExecutionEngine(output::add);

        engine.run(List.of(new PrintBlock("y")));

        assertTrue(output.get(0).startsWith("Error:"));
    }

    @Test
    void runawayLoopIsStoppedByIterationCap() {
        List<String> output = new ArrayList<>();
        ExecutionEngine engine = new ExecutionEngine(output::add);

        LoopBlock loop = new LoopBlock("i", 0, 1_000_000);
        loop.getBody().add(new PrintBlock("i"));

        engine.run(List.of(loop));

        assertTrue(output.get(output.size() - 1).contains("Error:"));
    }
}

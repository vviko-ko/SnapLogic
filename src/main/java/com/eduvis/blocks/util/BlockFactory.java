package com.eduvis.blocks.util;

import com.eduvis.blocks.model.IfElseBlock;
import com.eduvis.blocks.model.LoopBlock;
import com.eduvis.blocks.model.PrintBlock;
import com.eduvis.blocks.model.VariableBlock;
import com.eduvis.blocks.ui.view.PaletteItemView;

import java.util.List;

public final class BlockFactory {

    private BlockFactory() {
    }

    public static List<PaletteItemView> createPaletteItems() {
        return List.of(
                new PaletteItemView("Variable", "palette-variable",
                        () -> new VariableBlock("x", "0")),
                new PaletteItemView("Print", "palette-print",
                        () -> new PrintBlock("x")),
                new PaletteItemView("If / Else", "palette-conditional",
                        () -> new IfElseBlock("x > 0")),
                new PaletteItemView("For Loop", "palette-loop",
                        () -> new LoopBlock("i", 0, 5))
        );
    }
}

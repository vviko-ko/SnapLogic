package com.eduvis.blocks.ui.dnd;

import com.eduvis.blocks.ui.view.BlockView;

public class DragContext {

    private BlockView draggedView;
    private boolean newFromPalette;
    private double mouseAnchorX;
    private double mouseAnchorY;
    private Integer candidateInsertionIndex;
    private javafx.scene.layout.Pane candidateContainer;

    public boolean isActive() {
        return draggedView != null;
    }

    public void begin(BlockView draggedView, boolean newFromPalette, double mouseX, double mouseY) {
        this.draggedView = draggedView;
        this.newFromPalette = newFromPalette;
        this.mouseAnchorX = mouseX;
        this.mouseAnchorY = mouseY;
        this.candidateInsertionIndex = null;
        this.candidateContainer = null;
    }

    public void reset() {
        this.draggedView = null;
        this.newFromPalette = false;
        this.candidateInsertionIndex = null;
        this.candidateContainer = null;
    }

    public BlockView getDraggedView() {
        return draggedView;
    }

    public boolean isNewFromPalette() {
        return newFromPalette;
    }

    public double getMouseAnchorX() {
        return mouseAnchorX;
    }

    public double getMouseAnchorY() {
        return mouseAnchorY;
    }

    public Integer getCandidateInsertionIndex() {
        return candidateInsertionIndex;
    }

    public void setCandidateInsertionIndex(Integer candidateInsertionIndex) {
        this.candidateInsertionIndex = candidateInsertionIndex;
    }

    public javafx.scene.layout.Pane getCandidateContainer() {
        return candidateContainer;
    }

    public void setCandidateContainer(javafx.scene.layout.Pane candidateContainer) {
        this.candidateContainer = candidateContainer;
    }
}

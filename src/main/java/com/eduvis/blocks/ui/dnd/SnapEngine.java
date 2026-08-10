package com.eduvis.blocks.ui.dnd;

import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

import java.util.List;

public final class SnapEngine {

    private SnapEngine() {
    }

    public static int computeInsertionIndex(Pane container, double localMouseY, Node excludeNode) {
        List<Node> children = container.getChildren();
        int insertionIndex = 0;

        for (Node child : children) {
            if (child == excludeNode) {
                continue;
            }
            Bounds bounds = child.getBoundsInParent();
            double childMidpointY = bounds.getMinY() + (bounds.getHeight() / 2.0);
            if (localMouseY > childMidpointY) {
                insertionIndex++;
            } else {
                break;
            }
        }
        return insertionIndex;
    }
}

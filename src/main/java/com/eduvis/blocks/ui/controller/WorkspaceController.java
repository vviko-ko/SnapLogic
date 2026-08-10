package com.eduvis.blocks.ui.controller;

import com.eduvis.blocks.engine.ExecutionEngine;
import com.eduvis.blocks.model.BlockModel;
import com.eduvis.blocks.model.IfElseBlock;
import com.eduvis.blocks.model.LoopBlock;
import com.eduvis.blocks.ui.dnd.DragContext;
import com.eduvis.blocks.ui.dnd.SnapEngine;
import com.eduvis.blocks.ui.view.BlockView;
import com.eduvis.blocks.ui.view.PaletteItemView;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.TextArea;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class WorkspaceController {

    private final VBox canvasRoot;
    private final Pane overlayLayer;
    private final TextArea console;
    private final DragContext dragContext = new DragContext();
    private final Node snapIndicator;

    public WorkspaceController(VBox canvasRoot, Pane overlayLayer, TextArea console) {
        this.canvasRoot = canvasRoot;
        this.overlayLayer = overlayLayer;
        this.console = console;
        this.snapIndicator = createSnapIndicator();
        overlayLayer.getChildren().add(snapIndicator);
        snapIndicator.setVisible(false);

        canvasRoot.getStyleClass().add("canvas-root");
        canvasRoot.setFillWidth(true);
    }

    public void registerPaletteItem(PaletteItemView paletteItem) {
        paletteItem.setOnMousePressed(event -> {
            BlockModel freshModel = paletteItem.createModelInstance();
            BlockView floatingView = new BlockView(freshModel);
            floatingView.getStyleClass().add(paletteItem.getBlockStyleClass());

            Point2D scenePoint = new Point2D(event.getSceneX(), event.getSceneY());
            Point2D overlayPoint = overlayLayer.sceneToLocal(scenePoint);
            floatingView.setLayoutX(overlayPoint.getX() - 20);
            floatingView.setLayoutY(overlayPoint.getY() - 10);
            overlayLayer.getChildren().add(floatingView);

            dragContext.begin(floatingView, true, event.getSceneX(), event.getSceneY());
            registerActiveDragHandlers();
            event.consume();
        });
    }

    private void registerReorderHandlers(BlockView blockView) {
        blockView.setOnMousePressed(event -> {

            Pane currentParent = (Pane) blockView.getParent();
            Point2D sceneOrigin = blockView.localToScene(0, 0);
            currentParent.getChildren().remove(blockView);

            Point2D overlayPoint = overlayLayer.sceneToLocal(sceneOrigin);
            blockView.setLayoutX(overlayPoint.getX());
            blockView.setLayoutY(overlayPoint.getY());
            overlayLayer.getChildren().add(blockView);

            dragContext.begin(blockView, false, event.getSceneX(), event.getSceneY());
            registerActiveDragHandlers();
            event.consume();
        });
    }

    private void registerActiveDragHandlers() {
        BlockView draggedView = dragContext.getDraggedView();

        draggedView.setOnMouseDragged(this::handleMouseDragged);
        draggedView.setOnMouseReleased(this::handleMouseReleased);
    }

    private void handleMouseDragged(MouseEvent event) {
        if (!dragContext.isActive()) {
            return;
        }
        BlockView draggedView = dragContext.getDraggedView();
        Point2D overlayPoint = overlayLayer.sceneToLocal(event.getSceneX(), event.getSceneY());
        draggedView.setLayoutX(overlayPoint.getX() - draggedView.getWidth() / 2.0);
        draggedView.setLayoutY(overlayPoint.getY() - 12);

        Pane targetContainer = findDropTargetContainer(event.getSceneX(), event.getSceneY());
        if (targetContainer == null) {
            snapIndicator.setVisible(false);
            dragContext.setCandidateContainer(null);
            dragContext.setCandidateInsertionIndex(null);
            return;
        }

        Point2D localToTarget = targetContainer.sceneToLocal(event.getSceneX(), event.getSceneY());
        int insertionIndex = SnapEngine.computeInsertionIndex(
                targetContainer, localToTarget.getY(), draggedView);

        dragContext.setCandidateContainer(targetContainer);
        dragContext.setCandidateInsertionIndex(insertionIndex);
        showSnapIndicator(targetContainer, insertionIndex);
    }

    private void handleMouseReleased(MouseEvent event) {
        if (!dragContext.isActive()) {
            return;
        }
        BlockView draggedView = dragContext.getDraggedView();
        draggedView.setOnMouseDragged(null);
        draggedView.setOnMouseReleased(null);

        overlayLayer.getChildren().remove(draggedView);
        snapIndicator.setVisible(false);

        Pane targetContainer = dragContext.getCandidateContainer();
        Integer insertionIndex = dragContext.getCandidateInsertionIndex();

        if (targetContainer != null && insertionIndex != null) {

            draggedView.setLayoutX(0);
            draggedView.setLayoutY(0);
            targetContainer.getChildren().add(
                    Math.min(insertionIndex, targetContainer.getChildren().size()), draggedView);
            registerReorderHandlers(draggedView);
        }

        dragContext.reset();
    }

    private Pane findDropTargetContainer(double sceneX, double sceneY) {
        Pane nestedMatch = findNestedContainerAt(canvasRoot, sceneX, sceneY);
        if (nestedMatch != null) {
            return nestedMatch;
        }
        if (containsScenePoint(canvasRoot, sceneX, sceneY)) {
            return canvasRoot;
        }
        return null;
    }

    private Pane findNestedContainerAt(Pane container, double sceneX, double sceneY) {
        for (Node child : container.getChildren()) {
            if (!(child instanceof BlockView blockView)) {
                continue;
            }
            List<VBox> nestedZones = new ArrayList<>();
            if (blockView.getNestedBody() != null) {
                nestedZones.add(blockView.getNestedBody());
            }
            if (blockView.getNestedElseBody() != null) {
                nestedZones.add(blockView.getNestedElseBody());
            }
            for (VBox nested : nestedZones) {
                Pane deeperMatch = findNestedContainerAt(nested, sceneX, sceneY);
                if (deeperMatch != null) {
                    return deeperMatch;
                }
                if (containsScenePoint(nested, sceneX, sceneY)) {
                    return nested;
                }
            }
        }
        return null;
    }

    private boolean containsScenePoint(Pane pane, double sceneX, double sceneY) {
        if (pane.getScene() == null) {
            return false;
        }
        Point2D local = pane.sceneToLocal(sceneX, sceneY);
        return local != null
                && local.getX() >= 0 && local.getX() <= pane.getWidth()
                && local.getY() >= -10 && local.getY() <= pane.getHeight() + 10;
    }

    private Node createSnapIndicator() {
        javafx.scene.shape.Rectangle line = new javafx.scene.shape.Rectangle(0, 3);
        line.getStyleClass().add("snap-indicator");
        line.setMouseTransparent(true);
        return line;
    }

    private void showSnapIndicator(Pane targetContainer, int insertionIndex) {
        List<Node> children = new ArrayList<>(targetContainer.getChildren());
        children.removeIf(n -> n == dragContext.getDraggedView());

        double indicatorLocalY;
        if (children.isEmpty()) {
            indicatorLocalY = 8;
        } else if (insertionIndex >= children.size()) {
            Node lastChild = children.get(children.size() - 1);
            indicatorLocalY = lastChild.getBoundsInParent().getMaxY() + 4;
        } else {
            Node atIndex = children.get(insertionIndex);
            indicatorLocalY = atIndex.getBoundsInParent().getMinY() - 4;
        }

        Point2D scenePoint = targetContainer.localToScene(4, indicatorLocalY);
        Point2D overlayPoint = overlayLayer.sceneToLocal(scenePoint);

        javafx.scene.shape.Rectangle rect = (javafx.scene.shape.Rectangle) snapIndicator;
        rect.setWidth(Math.max(targetContainer.getWidth() - 8, 40));
        rect.setLayoutX(overlayPoint.getX());
        rect.setLayoutY(overlayPoint.getY());
        snapIndicator.setVisible(true);
    }

    public void runProgram() {
        console.clear();
        List<BlockModel> program = extractModelsInOrder(canvasRoot);

        List<String> outputLines = new ArrayList<>();
        ExecutionEngine engine = new ExecutionEngine(outputLines::add);
        engine.run(program);

        playOutputSequentially(outputLines.iterator());
    }

    private void playOutputSequentially(Iterator<String> lines) {
        if (!lines.hasNext()) {
            return;
        }
        String next = lines.next();
        PauseTransition pause = new PauseTransition(Duration.millis(220));
        pause.setOnFinished(e -> {
            Platform.runLater(() -> console.appendText(next + System.lineSeparator()));
            playOutputSequentially(lines);
        });
        pause.play();
    }

    private List<BlockModel> extractModelsInOrder(Pane container) {
        List<BlockModel> result = new ArrayList<>();
        for (Node child : container.getChildren()) {
            if (!(child instanceof BlockView blockView)) {
                continue;
            }
            BlockModel model = blockView.getModel();
            if (model instanceof LoopBlock loopBlock && blockView.getNestedBody() != null) {
                loopBlock.getBody().clear();
                loopBlock.getBody().addAll(extractModelsInOrder(blockView.getNestedBody()));
            } else if (model instanceof IfElseBlock ifElseBlock) {
                ifElseBlock.getThenBody().clear();
                ifElseBlock.getElseBody().clear();
                if (blockView.getNestedBody() != null) {
                    ifElseBlock.getThenBody().addAll(extractModelsInOrder(blockView.getNestedBody()));
                }
                if (blockView.getNestedElseBody() != null) {
                    ifElseBlock.getElseBody().addAll(extractModelsInOrder(blockView.getNestedElseBody()));
                }
            }
            result.add(model);
        }
        return result;
    }
}

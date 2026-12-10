package tutorial.rac.shapeeditor.library.ui;

import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;
import tutorial.rac.shapeeditor.library.shapes.MyLine;

import java.util.List;

public final class DrawingCanvas extends Pane {
    private final DropShadow selectionHighlight = new DropShadow(16, Color.GOLD);
    private Shape selectedShape;
    private LinePointHandles linePointHandles;
    private ItemDrag itemDrag;

    public DrawingCanvas() {
        setOnMousePressed(this::beginItemDrag);
        setOnMouseDragged(this::dragItem);
        setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                itemDrag = null;
            }
        });
        setOnMouseClicked(this::handleClick);
        setOnContextMenuRequested(this::showContextMenu);
    }

    public void addItem(Node item) {
        getChildren().add(item);
    }

    public void replaceItems(List<? extends Node> items) {
        selectShape(null);
        itemDrag = null;
        getChildren().setAll(items);
    }

    public List<Node> getDrawingItems() {
        return getChildren().stream().filter(node -> node != linePointHandles).toList();
    }

    private void handleClick(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && event.isStillSincePress()) {
            selectShape(event.getTarget() instanceof Shape shape ? shape : null);
            if (event.getClickCount() == 2 && linePointHandles != null) {
                linePointHandles.addPoint(event.getSceneX(), event.getSceneY());
            }
        }
    }

    private void showContextMenu(ContextMenuEvent event) {
        if (event.getTarget() instanceof Shape shape) {
            selectShape(shape);
            new ShapeStyleMenu(shape).show(shape, event.getScreenX(), event.getScreenY());
            event.consume();
        } else if (event.getTarget() instanceof ImageView imageView) {
            new ImageSelectionMenu(imageView).show(imageView, event.getScreenX(), event.getScreenY());
            event.consume();
        }
    }

    private void beginItemDrag(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        itemDrag = null;
        if (event.getTarget() instanceof Node item && item.getParent() == this
                && (item instanceof Shape || item instanceof ImageView)) {
            Point2D mouse = sceneToLocal(event.getSceneX(), event.getSceneY());
            Point2D offset = new Point2D(item.getTranslateX(), item.getTranslateY()).subtract(mouse);
            itemDrag = new ItemDrag(item, offset);
        }
    }

    private void dragItem(MouseEvent event) {
        if (itemDrag == null || !event.isPrimaryButtonDown() || event.isStillSincePress()) {
            return;
        }
        Node item = itemDrag.item();
        selectShape(item instanceof Shape shape ? shape : null);
        Point2D position = sceneToLocal(event.getSceneX(), event.getSceneY()).add(itemDrag.offset());
        item.setTranslateX(position.getX());
        item.setTranslateY(position.getY());
        event.consume();
    }

    private void selectShape(Shape shape) {
        if (selectedShape == shape) {
            return;
        }
        if (selectedShape != null) {
            selectedShape.setEffect(null);
        }
        if (linePointHandles != null) {
            getChildren().remove(linePointHandles);
            linePointHandles = null;
        }
        selectedShape = shape;
        if (selectedShape != null) {
            selectedShape.setEffect(selectionHighlight);
        }
        if (shape instanceof MyLine line) {
            linePointHandles = new LinePointHandles(line);
            getChildren().add(linePointHandles);
        }
    }

    private record ItemDrag(Node item, Point2D offset) {}
}

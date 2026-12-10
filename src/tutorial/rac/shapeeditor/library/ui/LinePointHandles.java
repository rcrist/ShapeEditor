package tutorial.rac.shapeeditor.library.ui;

import javafx.beans.binding.Bindings;
import javafx.event.Event;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import tutorial.rac.shapeeditor.library.shapes.MyLine;

import java.util.List;

public final class LinePointHandles extends Group {
    private final MyLine line;
    private Point2D grabOffset;

    public LinePointHandles(MyLine line) {
        this.line = line;
        setManaged(false);
        setViewOrder(-1);
        createHandles();
    }

    public void addPoint(double sceneX, double sceneY) {
        Point2D click = line.sceneToLocal(sceneX, sceneY);
        var points = line.getPoints();
        Point2D nearestPoint = null;
        int insertionIndex = 0;
        double nearestDistance = Double.POSITIVE_INFINITY;

        for (int index = 0; index + 3 < points.size(); index += 2) {
            Point2D start = new Point2D(points.get(index), points.get(index + 1));
            Point2D end = new Point2D(points.get(index + 2), points.get(index + 3));
            Point2D segment = end.subtract(start);
            double lengthSquared = segment.dotProduct(segment);
            if (lengthSquared == 0) {
                continue;
            }
            double fraction = Math.clamp(click.subtract(start).dotProduct(segment) / lengthSquared, 0, 1);
            Point2D projected = start.add(segment.multiply(fraction));
            double distance = projected.distance(click);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestPoint = projected;
                insertionIndex = index + 2;
            }
        }

        if (nearestPoint != null) {
            int index = insertionIndex;
            var coordinates = List.of(nearestPoint.getX(), nearestPoint.getY());
            changePointCount(() -> points.addAll(index, coordinates));
        }
    }

    private void createHandles() {
        for (int index = 0; index < line.getPoints().size(); index += 2) {
            getChildren().add(createHandle(index));
        }
    }

    private Circle createHandle(int index) {
        var points = line.getPoints();
        var position = Bindings.createObjectBinding(
                () -> line.getLocalToParentTransform().transform(points.get(index), points.get(index + 1)),
                points, line.localToParentTransformProperty());

        Circle handle = new Circle(6, Color.WHITE);
        handle.centerXProperty().bind(position.map(Point2D::getX));
        handle.centerYProperty().bind(position.map(Point2D::getY));
        handle.setStroke(Color.DARKGOLDENROD);
        handle.setStrokeWidth(2);
        handle.setCursor(Cursor.HAND);

        handle.setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                grabOffset = line.sceneToLocal(event.getSceneX(), event.getSceneY())
                        .subtract(points.get(index), points.get(index + 1));
                handle.setFill(Color.GOLD);
                event.consume();
            }
        });
        handle.setOnMouseDragged(event -> {
            if (event.isPrimaryButtonDown() && grabOffset != null) {
                Point2D point = line.sceneToLocal(event.getSceneX(), event.getSceneY()).subtract(grabOffset);
                editPoints(() -> {
                    points.set(index, point.getX());
                    points.set(index + 1, point.getY());
                });
                event.consume();
            }
        });
        handle.setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                grabOffset = null;
                handle.setFill(Color.WHITE);
                event.consume();
            }
        });
        handle.setOnMouseClicked(Event::consume);
        handle.setOnContextMenuRequested(event -> {
            MenuItem deletePoint = new MenuItem("Delete Point");
            deletePoint.setDisable(points.size() <= 4);
            deletePoint.setOnAction(action -> changePointCount(() -> points.remove(index, index + 2)));
            new ContextMenu(deletePoint).show(handle, event.getScreenX(), event.getScreenY());
            event.consume();
        });
        return handle;
    }

    private void changePointCount(Runnable edit) {
        for (var node : getChildren()) {
            Circle handle = (Circle) node;
            handle.centerXProperty().unbind();
            handle.centerYProperty().unbind();
        }
        getChildren().clear();
        grabOffset = null;
        editPoints(edit);
        createHandles();
    }

    private void editPoints(Runnable edit) {
        Point2D previousOrigin = line.localToParent(0, 0);
        edit.run();

        // JavaFX recomputes the rotation pivot when the line's bounds change.
        // Compensate for that shift so the other vertices stay in place.
        Point2D pivotShift = line.localToParent(0, 0).subtract(previousOrigin);
        line.setTranslateX(line.getTranslateX() - pivotShift.getX());
        line.setTranslateY(line.getTranslateY() - pivotShift.getY());
    }
}
